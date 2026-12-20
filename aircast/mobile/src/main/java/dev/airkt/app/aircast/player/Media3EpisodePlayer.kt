/*
 * Copyright 2026 AirKt
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.airkt.app.aircast.player

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import dev.airkt.app.aircast.core.data.repository.EpisodeStore
import dev.airkt.app.aircast.core.player.DefaultPlaybackSpeed
import dev.airkt.app.aircast.core.player.EpisodePlayer
import dev.airkt.app.aircast.core.player.EpisodePlayerState
import dev.airkt.app.aircast.core.player.model.PlayerEpisode
import dev.airkt.app.aircast.core.player.model.toPlayerEpisode
import java.time.Duration
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Real [EpisodePlayer] implementation backed by Media3 [MediaController] connected to
 * [PlaybackService] (ExoPlayer + MediaSessionService).
 */
class Media3EpisodePlayer(
    context: Context,
    private val mainDispatcher: CoroutineDispatcher,
    private val episodeStore: EpisodeStore,
    private val playbackStateStore: PlaybackStateStore,
) : EpisodePlayer {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + mainDispatcher)

    private val _playerState = MutableStateFlow(
        EpisodePlayerState(
            playbackSpeed = Duration.ofMillis((playbackStateStore.loadDefaultSpeed() * 1000f).toLong())
                .coerceIn(MIN_SPEED_DURATION, MAX_SPEED_DURATION),
            skipSilenceEnabled = playbackStateStore.isSkipSilenceEnabled(),
        ),
    )
    override val playerState: StateFlow<EpisodePlayerState> = _playerState.asStateFlow()

    private val episodeLookup = mutableMapOf<String, PlayerEpisode>()
    private val pendingQueue = mutableListOf<PlayerEpisode>()
    private val pendingActions = ArrayDeque<(MediaController) -> Unit>()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var positionTickerJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var isUserSeeking = false
    private var _playerSpeed: Duration = Duration.ofMillis((playbackStateStore.loadDefaultSpeed() * 1000f).toLong())
        .coerceIn(MIN_SPEED_DURATION, MAX_SPEED_DURATION)

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            controller?.let { ctrl ->
                syncStateFromController(ctrl)
                if (isPlaying) {
                    startPositionTicker()
                } else {
                    stopPositionTicker()
                    if (ctrl.currentMediaItem != null &&
                        ctrl.playbackState != Player.STATE_ENDED &&
                        ctrl.playbackState != Player.STATE_IDLE
                    ) {
                        savePlaybackState(ctrl)
                    }
                }
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            controller?.let { ctrl ->
                syncStateFromController(ctrl)
                if (playbackState == Player.STATE_ENDED) {
                    stopPositionTicker()
                    val endedUri = ctrl.currentMediaItem?.mediaId ?: _playerState.value.currentEpisode?.uri
                    if (endedUri != null) {
                        val durMs = resolveDurationMs(ctrl, endedUri)
                        playbackStateStore.markEpisodePlayed(endedUri, durMs, played = true)
                    }
                    if (!ctrl.hasNextMediaItem()) {
                        playbackStateStore.clearPlayback()
                        playbackStateStore.clearQueue()
                    }
                }
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            controller?.let { ctrl ->
                if (mediaItem != null) {
                    hydrateEpisodeIfMissing(mediaItem.mediaId)
                    val mapped = episodeLookup[mediaItem.mediaId]
                    if (mapped != null) {
                        val resolvedSpeed = resolveSpeedForEpisode(mapped)
                        _playerSpeed = resolvedSpeed
                        ctrl.setPlaybackSpeed(speedFloat(resolvedSpeed))
                        _playerState.update { it.copy(playbackSpeed = resolvedSpeed) }
                    }
                    syncStateFromController(ctrl)
                    savePlaybackState(ctrl)
                    persistQueue(ctrl)
                } else {
                    syncStateFromController(ctrl)
                }
            }
        }

        override fun onTimelineChanged(timeline: androidx.media3.common.Timeline, reason: Int) {
            controller?.let { syncStateFromController(it) }
        }

        override fun onPositionDiscontinuity(
            oldPosition: Player.PositionInfo,
            newPosition: Player.PositionInfo,
            reason: Int,
        ) {
            controller?.let { syncStateFromController(it) }
        }

        override fun onPlayerError(error: PlaybackException) {
            stopPositionTicker()
            _playerState.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = error.localizedMessage ?: "Gagal memutar audio",
                )
            }
        }
    }

    init {
        connectToService()
    }

    private fun connectToService() {
        val sessionToken = SessionToken(
            appContext,
            ComponentName(appContext, PlaybackService::class.java),
        )
        val future = MediaController.Builder(appContext, sessionToken).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                runCatching { future.get() }
                    .onSuccess { mediaController ->
                        scope.launch {
                            controller = mediaController
                            mediaController.addListener(playerListener)
                            sendSkipSilenceCommand(mediaController, playbackStateStore.isSkipSilenceEnabled())
                            while (pendingActions.isNotEmpty()) {
                                pendingActions.removeFirst().invoke(mediaController)
                            }
                            if (mediaController.currentMediaItem != null) {
                                hydrateControllerEpisodes(mediaController)
                                syncStateFromController(mediaController)
                                if (mediaController.isPlaying) {
                                    startPositionTicker()
                                }
                            } else if (_playerState.value.currentEpisode == null) {
                                restoreLastPlayback(mediaController)
                            }
                        }
                    }
                    .onFailure { error ->
                        _playerState.update {
                            it.copy(
                                errorMessage = error.localizedMessage ?: "Gagal terhubung ke layanan audio",
                            )
                        }
                    }
            },
            MoreExecutors.directExecutor(),
        )
    }

    private fun withController(action: (MediaController) -> Unit) {
        scope.launch {
            val activeController = controller
            if (activeController != null) {
                action(activeController)
            } else {
                pendingActions.addLast(action)
            }
        }
    }

    override var currentEpisode: PlayerEpisode?
        get() = _playerState.value.currentEpisode
        set(value) {
            if (value == null) return
            if (_playerState.value.currentEpisode?.uri == value.uri) return
            loadEpisode(value, autoPlay = false)
        }

    private fun loadEpisode(
        episode: PlayerEpisode,
        autoPlay: Boolean,
        startPositionMs: Long = 0L,
    ) {
        val safeStartMs = startPositionMs.coerceAtLeast(0L)
        episodeLookup[episode.uri] = episode
        val resolvedSpeed = resolveSpeedForEpisode(episode)
        _playerSpeed = resolvedSpeed
        _playerState.update {
            it.copy(
                currentEpisode = episode,
                timeElapsed = Duration.ofMillis(safeStartMs),
                bufferedPosition = Duration.ofMillis(safeStartMs),
                duration = episode.duration ?: Duration.ZERO,
                playbackSpeed = resolvedSpeed,
                isPlaying = false,
                isBuffering = autoPlay,
                errorMessage = null,
            )
        }

        withController { ctrl ->
            val currentItem = episode.toMediaItem()
            if (currentItem == null) {
                ctrl.stop()
                ctrl.clearMediaItems()
                _playerState.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = "Audio URL tidak tersedia untuk episode ini",
                    )
                }
                return@withController
            }

            val upcomingItems = if (pendingQueue.isNotEmpty()) {
                val items = pendingQueue.mapNotNull { queued ->
                    episodeLookup[queued.uri] = queued
                    queued.toMediaItem()
                }
                pendingQueue.clear()
                items
            } else {
                extractUpcomingMediaItems(ctrl)
            }

            ctrl.setMediaItems(listOf(currentItem) + upcomingItems, 0, safeStartMs)
            ctrl.setPlaybackSpeed(speedFloat(resolvedSpeed))
            ctrl.prepare()
            ctrl.playWhenReady = autoPlay
            playbackStateStore.savePlayback(
                SavedPlayback(
                    episodeUri = episode.uri,
                    positionMs = safeStartMs,
                    playbackSpeed = speedFloat(resolvedSpeed),
                ),
            )
            persistQueue(ctrl)
            syncStateFromController(ctrl)
        }
    }

    override var playerSpeed: Duration
        get() = _playerSpeed
        set(value) {
            _playerSpeed = value.coerceIn(MIN_SPEED_DURATION, MAX_SPEED_DURATION)
            val floatSpeed = speedFloat(_playerSpeed)
            playbackStateStore.saveDefaultSpeed(floatSpeed)
            _playerState.value.currentEpisode?.let { episode ->
                val key = episode.podcastKey()
                if (key.isNotBlank()) {
                    playbackStateStore.savePodcastSpeed(key, floatSpeed)
                }
            }
            _playerState.update { it.copy(playbackSpeed = _playerSpeed) }
            withController { ctrl ->
                ctrl.setPlaybackSpeed(floatSpeed)
                savePlaybackState(ctrl)
            }
        }

    override fun setSkipSilence(enabled: Boolean) {
        playbackStateStore.setSkipSilenceEnabled(enabled)
        _playerState.update { it.copy(skipSilenceEnabled = enabled) }
        withController { ctrl ->
            sendSkipSilenceCommand(ctrl, enabled)
        }
    }

    override fun addToQueue(episode: PlayerEpisode) {
        episodeLookup[episode.uri] = episode
        if (_playerState.value.currentEpisode == null) {
            if (pendingQueue.none { it.uri == episode.uri }) {
                pendingQueue.add(episode)
                _playerState.update { it.copy(queue = pendingQueue.toList()) }
                playbackStateStore.saveQueue(pendingQueue.map { it.uri })
            }
            return
        }

        val mediaItem = episode.toMediaItem() ?: return
        withController { ctrl ->
            val exists = extractUpcomingMediaItems(ctrl).any { it.mediaId == episode.uri }
            if (!exists) {
                ctrl.addMediaItem(mediaItem)
                persistQueue(ctrl)
                syncStateFromController(ctrl)
            }
        }
    }

    override fun removeFromQueue(episode: PlayerEpisode) {
        pendingQueue.removeAll { it.uri == episode.uri }
        if (_playerState.value.currentEpisode == null) {
            _playerState.update { it.copy(queue = pendingQueue.toList()) }
            playbackStateStore.saveQueue(pendingQueue.map { it.uri })
        }
        withController { ctrl ->
            val start = (ctrl.currentMediaItemIndex + 1).coerceAtLeast(0)
            for (index in start until ctrl.mediaItemCount) {
                if (ctrl.getMediaItemAt(index).mediaId == episode.uri) {
                    ctrl.removeMediaItem(index)
                    break
                }
            }
            persistQueue(ctrl)
            syncStateFromController(ctrl)
        }
    }

    override fun playFromQueue(index: Int) {
        withController { ctrl ->
            val targetIndex = ctrl.currentMediaItemIndex + 1 + index
            if (targetIndex in 0 until ctrl.mediaItemCount) {
                ctrl.seekTo(targetIndex, 0L)
                ctrl.play()
                persistQueue(ctrl)
                syncStateFromController(ctrl)
            }
        }
    }

    override fun removeAllFromQueue() {
        pendingQueue.clear()
        playbackStateStore.clearQueue()
        withController { ctrl ->
            val currentIndex = ctrl.currentMediaItemIndex
            val removeStart = (currentIndex + 1).coerceAtLeast(0)
            if (ctrl.mediaItemCount > removeStart) {
                ctrl.removeMediaItems(removeStart, ctrl.mediaItemCount)
            }
            syncStateFromController(ctrl)
        }
        _playerState.update { it.copy(queue = emptyList()) }
    }

    override fun play() {
        clearError()
        val episode = _playerState.value.currentEpisode
        withController { ctrl ->
            if (ctrl.mediaItemCount == 0 && episode != null) {
                val item = episode.toMediaItem()
                if (item == null) {
                    _playerState.update {
                        it.copy(
                            isPlaying = false,
                            isBuffering = false,
                            errorMessage = "Audio URL tidak tersedia untuk episode ini",
                        )
                    }
                    return@withController
                }
                ctrl.setMediaItem(item)
                ctrl.setPlaybackSpeed(speedFloat(_playerSpeed))
                ctrl.prepare()
            } else if (ctrl.playbackState == Player.STATE_IDLE) {
                ctrl.prepare()
            } else if (ctrl.playbackState == Player.STATE_ENDED) {
                ctrl.seekTo(0L)
            }
            ctrl.play()
        }
    }

    override fun play(playerEpisode: PlayerEpisode) {
        if (_playerState.value.currentEpisode?.uri == playerEpisode.uri) {
            play()
        } else {
            val saved = playbackStateStore.getEpisodeProgress(playerEpisode.uri)
            val resumeMs = if (saved != null && !saved.isPlayed && saved.positionMs > 0L) {
                saved.positionMs
            } else {
                0L
            }
            loadEpisode(playerEpisode, autoPlay = true, startPositionMs = resumeMs)
        }
    }

    override fun play(playerEpisode: PlayerEpisode, startPosition: Duration) {
        val startMs = startPosition.toMillis().coerceAtLeast(0L)
        if (_playerState.value.currentEpisode?.uri == playerEpisode.uri) {
            onSeekingFinished(startPosition)
            play()
        } else {
            loadEpisode(playerEpisode, autoPlay = true, startPositionMs = startMs)
        }
    }

    override fun play(playerEpisodes: List<PlayerEpisode>) {
        if (playerEpisodes.isEmpty()) return
        val first = playerEpisodes.first()
        val rest = playerEpisodes.drop(1)
        episodeLookup[first.uri] = first
        rest.forEach { episodeLookup[it.uri] = it }
        val resolvedSpeed = resolveSpeedForEpisode(first)
        _playerSpeed = resolvedSpeed

        _playerState.update {
            it.copy(
                currentEpisode = first,
                queue = rest,
                timeElapsed = Duration.ZERO,
                bufferedPosition = Duration.ZERO,
                duration = first.duration ?: Duration.ZERO,
                playbackSpeed = resolvedSpeed,
                errorMessage = null,
            )
        }
        pendingQueue.clear()

        withController { ctrl ->
            val items = playerEpisodes.mapNotNull { it.toMediaItem() }
            if (items.isEmpty()) {
                _playerState.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = "Audio URL tidak tersedia untuk episode ini",
                    )
                }
                return@withController
            }
            ctrl.setMediaItems(items, 0, 0L)
            ctrl.setPlaybackSpeed(speedFloat(resolvedSpeed))
            ctrl.prepare()
            ctrl.play()
            playbackStateStore.savePlayback(
                SavedPlayback(
                    episodeUri = first.uri,
                    positionMs = 0L,
                    playbackSpeed = speedFloat(resolvedSpeed),
                ),
            )
            persistQueue(ctrl)
            syncStateFromController(ctrl)
        }
    }

    override fun pause() {
        withController { ctrl ->
            ctrl.pause()
            savePlaybackState(ctrl)
        }
    }

    override fun stop() {
        stopPositionTicker()
        withController { ctrl ->
            ctrl.stop()
            ctrl.seekTo(0L)
        }
        _playerState.update {
            it.copy(
                isPlaying = false,
                isBuffering = false,
                timeElapsed = Duration.ZERO,
            )
        }
    }

    override fun dismiss() {
        stopPositionTicker()
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        pendingQueue.clear()
        playbackStateStore.clearPlayback()
        playbackStateStore.clearQueue()
        withController { ctrl ->
            ctrl.stop()
            ctrl.clearMediaItems()
        }
        _playerState.value = EpisodePlayerState(
            playbackSpeed = _playerSpeed,
            skipSilenceEnabled = playbackStateStore.isSkipSilenceEnabled(),
        )
    }

    override fun next() {
        withController { ctrl ->
            if (ctrl.hasNextMediaItem()) {
                ctrl.seekToNextMediaItem()
                ctrl.play()
            }
        }
    }

    override fun previous() {
        withController { ctrl ->
            if (ctrl.currentPosition > PREVIOUS_RESTART_THRESHOLD_MS || !ctrl.hasPreviousMediaItem()) {
                ctrl.seekTo(0L)
            } else {
                ctrl.seekToPreviousMediaItem()
            }
            syncStateFromController(ctrl)
        }
    }

    override fun advanceBy(duration: Duration) {
        withController { ctrl ->
            val maxDuration = ctrl.duration.takeIf { it != C.TIME_UNSET && it > 0L } ?: Long.MAX_VALUE
            val target = (ctrl.currentPosition + duration.toMillis()).coerceAtMost(maxDuration)
            ctrl.seekTo(target)
            if (!isUserSeeking) {
                _playerState.update { it.copy(timeElapsed = Duration.ofMillis(target)) }
            }
        }
    }

    override fun rewindBy(duration: Duration) {
        withController { ctrl ->
            val target = (ctrl.currentPosition - duration.toMillis()).coerceAtLeast(0L)
            ctrl.seekTo(target)
            if (!isUserSeeking) {
                _playerState.update { it.copy(timeElapsed = Duration.ofMillis(target)) }
            }
        }
    }

    override fun onSeekingStarted() {
        isUserSeeking = true
    }

    override fun onSeekingFinished(duration: Duration) {
        isUserSeeking = false
        val targetMs = duration.toMillis().coerceAtLeast(0L)
        _playerState.update { it.copy(timeElapsed = Duration.ofMillis(targetMs)) }
        withController { ctrl ->
            val maxDuration = ctrl.duration.takeIf { it != C.TIME_UNSET && it > 0L }
            val coercedTarget = if (maxDuration != null) targetMs.coerceAtMost(maxDuration) else targetMs
            ctrl.seekTo(coercedTarget)
            val currentUri = ctrl.currentMediaItem?.mediaId ?: _playerState.value.currentEpisode?.uri
            if (currentUri != null) {
                val durMs = resolveDurationMs(ctrl, currentUri)
                playbackStateStore.savePlayback(
                    SavedPlayback(
                        episodeUri = currentUri,
                        positionMs = coercedTarget,
                        playbackSpeed = speedFloat(_playerSpeed),
                    ),
                )
                playbackStateStore.saveEpisodeProgress(currentUri, coercedTarget, durMs)
            }
        }
    }

    override fun increaseSpeed(speed: Duration) {
        playerSpeed = _playerSpeed + speed
    }

    override fun decreaseSpeed(speed: Duration) {
        playerSpeed = _playerSpeed - speed
    }

    override fun setPlaybackSpeed(speed: Float) {
        val clampedMs = (speed.coerceIn(0.5f, 3.0f) * 1000f).toLong()
        playerSpeed = Duration.ofMillis(clampedMs)
    }

    override fun setSleepTimer(duration: Duration?) {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        if (duration == null || duration <= Duration.ZERO) {
            _playerState.update { it.copy(sleepTimerRemaining = null) }
            return
        }

        _playerState.update { it.copy(sleepTimerRemaining = duration) }
        sleepTimerJob = scope.launch {
            var remaining: Duration = duration
            while (isActive && remaining > Duration.ZERO) {
                delay(1_000L)
                remaining = remaining.minusSeconds(1).coerceAtLeast(Duration.ZERO)
                _playerState.update { it.copy(sleepTimerRemaining = remaining) }
            }
            if (isActive) {
                pause()
                _playerState.update { it.copy(sleepTimerRemaining = null) }
            }
        }
    }

    override fun clearError() {
        _playerState.update { it.copy(errorMessage = null) }
    }

    private fun startPositionTicker() {
        if (positionTickerJob?.isActive == true) return
        positionTickerJob = scope.launch {
            var tickCount = 0
            while (isActive) {
                val ctrl = controller
                if (ctrl != null && !isUserSeeking) {
                    val posMs = ctrl.currentPosition.coerceAtLeast(0L)
                    val bufferedMs = ctrl.bufferedPosition.coerceAtLeast(0L)
                    val durMs = ctrl.duration
                    _playerState.update { state ->
                        state.copy(
                            timeElapsed = Duration.ofMillis(posMs),
                            bufferedPosition = Duration.ofMillis(bufferedMs),
                            duration = if (durMs != C.TIME_UNSET && durMs > 0L) {
                                Duration.ofMillis(durMs)
                            } else {
                                state.duration
                            },
                        )
                    }
                    tickCount++
                    if (tickCount >= SAVE_INTERVAL_TICKS) {
                        tickCount = 0
                        savePlaybackState(ctrl)
                    }
                }
                delay(POSITION_TICK_INTERVAL_MS)
            }
        }
    }

    private fun savePlaybackState(ctrl: MediaController) {
        val uri = ctrl.currentMediaItem?.mediaId ?: _playerState.value.currentEpisode?.uri ?: return
        val posMs = ctrl.currentPosition.coerceAtLeast(0L)
        val durMs = resolveDurationMs(ctrl, uri)
        playbackStateStore.savePlayback(
            SavedPlayback(
                episodeUri = uri,
                positionMs = posMs,
                playbackSpeed = speedFloat(_playerSpeed),
            ),
        )
        playbackStateStore.saveEpisodeProgress(uri, posMs, durMs)
    }

    private fun persistQueue(ctrl: MediaController) {
        val queueUris = extractUpcomingMediaItems(ctrl).map { it.mediaId }
        playbackStateStore.saveQueue(queueUris)
    }

    private fun sendSkipSilenceCommand(ctrl: MediaController, enabled: Boolean) {
        val args = Bundle().apply {
            putBoolean(PlaybackService.EXTRA_SKIP_SILENCE, enabled)
        }
        ctrl.sendCustomCommand(
            SessionCommand(PlaybackService.COMMAND_SET_SKIP_SILENCE, Bundle.EMPTY),
            args,
        )
    }

    private fun resolveDurationMs(ctrl: MediaController, episodeUri: String): Long {
        val raw = ctrl.duration
        if (raw != C.TIME_UNSET && raw > 0L) return raw
        return episodeLookup[episodeUri]?.duration?.toMillis()?.coerceAtLeast(0L) ?: 0L
    }

    private fun resolveSpeedForEpisode(episode: PlayerEpisode?): Duration {
        val podcastSpeed = episode?.podcastKey()
            ?.takeIf { it.isNotBlank() }
            ?.let { playbackStateStore.loadPodcastSpeed(it) }
        val resolved = podcastSpeed ?: playbackStateStore.loadDefaultSpeed()
        return Duration.ofMillis((resolved * 1000f).toLong())
            .coerceIn(MIN_SPEED_DURATION, MAX_SPEED_DURATION)
    }

    private fun PlayerEpisode.podcastKey(): String = podcastUri.ifBlank { podcastName }

    private fun restoreLastPlayback(ctrl: MediaController) {
        val saved = playbackStateStore.loadPlayback() ?: return
        scope.launch {
            val episode = loadEpisodeFromStore(saved.episodeUri)
            if (episode == null) {
                playbackStateStore.clearPlayback()
                return@launch
            }
            if (_playerState.value.currentEpisode != null || ctrl.currentMediaItem != null) {
                return@launch
            }
            val item = episode.toMediaItem()
            if (item == null) {
                playbackStateStore.clearPlayback()
                return@launch
            }
            episodeLookup[episode.uri] = episode
            val savedQueueUris = playbackStateStore.loadQueue()
                .filter { it != saved.episodeUri }
            val restoredQueueEpisodes = mutableListOf<PlayerEpisode>()
            val restoredQueueItems = mutableListOf<MediaItem>()
            savedQueueUris.forEach { queuedUri ->
                val queuedEp = loadEpisodeFromStore(queuedUri) ?: return@forEach
                val queuedItem = queuedEp.toMediaItem() ?: return@forEach
                episodeLookup[queuedEp.uri] = queuedEp
                restoredQueueEpisodes.add(queuedEp)
                restoredQueueItems.add(queuedItem)
            }
            val speedDuration = resolveSpeedForEpisode(episode)
            _playerSpeed = speedDuration
            val positionMs = saved.positionMs.coerceAtLeast(0L)
            _playerState.update {
                it.copy(
                    currentEpisode = episode,
                    queue = restoredQueueEpisodes,
                    timeElapsed = Duration.ofMillis(positionMs),
                    bufferedPosition = Duration.ofMillis(positionMs),
                    duration = episode.duration ?: Duration.ZERO,
                    playbackSpeed = speedDuration,
                    skipSilenceEnabled = playbackStateStore.isSkipSilenceEnabled(),
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = null,
                )
            }
            ctrl.setMediaItems(listOf(item) + restoredQueueItems, 0, positionMs)
            ctrl.setPlaybackSpeed(speedFloat(speedDuration))
            ctrl.prepare()
            ctrl.playWhenReady = false
            syncStateFromController(ctrl)
        }
    }

    private fun hydrateControllerEpisodes(ctrl: MediaController) {
        val mediaIds = (0 until ctrl.mediaItemCount).map { ctrl.getMediaItemAt(it).mediaId }
        mediaIds.filter { it.isNotBlank() && !episodeLookup.containsKey(it) }.forEach { id ->
            hydrateEpisodeIfMissing(id)
        }
    }

    private fun hydrateEpisodeIfMissing(mediaId: String) {
        if (mediaId.isBlank() || episodeLookup.containsKey(mediaId)) return
        scope.launch {
            val episode = loadEpisodeFromStore(mediaId) ?: return@launch
            episodeLookup[mediaId] = episode
            controller?.let { syncStateFromController(it) }
        }
    }

    private suspend fun loadEpisodeFromStore(episodeUri: String): PlayerEpisode? =
        runCatching {
            episodeStore.episodeAndPodcastWithUri(episodeUri).firstOrNull()?.toPlayerEpisode()
        }.getOrNull()

    private fun stopPositionTicker() {
        positionTickerJob?.cancel()
        positionTickerJob = null
    }

    private fun syncStateFromController(ctrl: MediaController) {
        val currentId = ctrl.currentMediaItem?.mediaId
        val mappedCurrent = currentId?.let { episodeLookup[it] } ?: _playerState.value.currentEpisode
        val upcomingQueue = extractUpcomingEpisodes(ctrl)
        val rawDuration = ctrl.duration
        val mappedDuration = mappedCurrent?.duration
        val resolvedDuration = when {
            rawDuration != C.TIME_UNSET && rawDuration > 0L -> Duration.ofMillis(rawDuration)
            mappedDuration != null && mappedDuration > Duration.ZERO -> mappedDuration
            else -> Duration.ZERO
        }
        val position = if (isUserSeeking) {
            _playerState.value.timeElapsed
        } else {
            Duration.ofMillis(ctrl.currentPosition.coerceAtLeast(0L))
        }

        _playerState.update { state ->
            state.copy(
                currentEpisode = mappedCurrent,
                queue = upcomingQueue,
                isPlaying = ctrl.isPlaying,
                isBuffering = ctrl.playbackState == Player.STATE_BUFFERING && ctrl.playWhenReady,
                timeElapsed = position,
                bufferedPosition = Duration.ofMillis(ctrl.bufferedPosition.coerceAtLeast(0L)),
                duration = resolvedDuration,
            )
        }
    }

    private fun extractUpcomingMediaItems(ctrl: MediaController): List<MediaItem> {
        val start = (ctrl.currentMediaItemIndex + 1).coerceAtLeast(0)
        if (start >= ctrl.mediaItemCount) return emptyList()
        return (start until ctrl.mediaItemCount).map { idx -> ctrl.getMediaItemAt(idx) }
    }

    private fun extractUpcomingEpisodes(ctrl: MediaController): List<PlayerEpisode> {
        return extractUpcomingMediaItems(ctrl).mapNotNull { item ->
            episodeLookup[item.mediaId]
        }
    }

    private fun PlayerEpisode.toMediaItem(): MediaItem? {
        val audioUrl = mediaUrls.firstOrNull { it.isNotBlank() } ?: return null
        val metadataBuilder = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(podcastName.ifBlank { author })
            .setAlbumTitle(podcastName)
            .setSubtitle(subTitle)
        if (podcastImageUrl.isNotBlank()) {
            metadataBuilder.setArtworkUri(Uri.parse(podcastImageUrl))
        }
        return MediaItem.Builder()
            .setMediaId(uri)
            .setUri(audioUrl)
            .setMediaMetadata(metadataBuilder.build())
            .build()
    }

    private fun speedFloat(duration: Duration): Float =
        (duration.toMillis() / 1000f).coerceIn(0.5f, 3.0f)

    private fun Duration.coerceIn(min: Duration, max: Duration): Duration = when {
        this < min -> min
        this > max -> max
        else -> this
    }

    private companion object {
        const val POSITION_TICK_INTERVAL_MS = 500L
        const val SAVE_INTERVAL_TICKS = 10
        const val PREVIOUS_RESTART_THRESHOLD_MS = 3_000L
        val MIN_SPEED_DURATION: Duration = Duration.ofMillis(500)
        val MAX_SPEED_DURATION: Duration = Duration.ofMillis(3000)
    }
}
