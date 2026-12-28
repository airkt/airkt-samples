/*
 * Copyright 2024 The Android Open Source Project
 * Modified by AirKt for Galepod, 2026.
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

package dev.lscythe.samples.galepod.core.player

import dev.lscythe.samples.galepod.core.player.model.PlayerEpisode
import java.time.Duration
import kotlin.reflect.KProperty
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MockEpisodePlayer(private val mainDispatcher: CoroutineDispatcher) : EpisodePlayer {

    private val _playerState = MutableStateFlow(EpisodePlayerState())
    private val _currentEpisode = MutableStateFlow<PlayerEpisode?>(null)
    private val queue = MutableStateFlow<List<PlayerEpisode>>(emptyList())
    private val isPlaying = MutableStateFlow(false)
    private val timeElapsed = MutableStateFlow(Duration.ZERO)
    private val _playerSpeed = MutableStateFlow(DefaultPlaybackSpeed)
    private val skipSilenceEnabled = MutableStateFlow(false)
    private val sleepTimerRemaining = MutableStateFlow<Duration?>(null)
    private val coroutineScope = CoroutineScope(mainDispatcher)

    private var timerJob: Job? = null
    private var sleepTimerJob: Job? = null

    init {
        coroutineScope.launch {
            combine(
                combine(_currentEpisode, queue, isPlaying, timeElapsed, _playerSpeed) { ep, q, playing, elapsed, speed ->
                    EpisodePlayerState(
                        currentEpisode = ep,
                        queue = q,
                        isPlaying = playing,
                        timeElapsed = elapsed,
                        duration = ep?.duration ?: Duration.ZERO,
                        playbackSpeed = speed,
                    )
                },
                sleepTimerRemaining,
                skipSilenceEnabled,
            ) { state, sleepRemaining, skipSilence ->
                state.copy(
                    sleepTimerRemaining = sleepRemaining,
                    skipSilenceEnabled = skipSilence,
                )
            }.catch {
                throw it
            }.collect {
                _playerState.value = it
            }
        }
    }

    override var playerSpeed: Duration
        get() = _playerSpeed.value
        set(value) {
            _playerSpeed.value = value
        }

    override val playerState: StateFlow<EpisodePlayerState> = _playerState.asStateFlow()

    override var currentEpisode: PlayerEpisode? by _currentEpisode

    override fun addToQueue(episode: PlayerEpisode) {
        queue.update { current ->
            if (current.any { it.uri == episode.uri }) current else current + episode
        }
    }

    override fun removeFromQueue(episode: PlayerEpisode) {
        queue.update { current -> current.filterNot { it.uri == episode.uri } }
    }

    override fun playFromQueue(index: Int) {
        val currentQueue = queue.value
        if (index !in currentQueue.indices) return
        val target = currentQueue[index]
        pause()
        timeElapsed.value = Duration.ZERO
        currentEpisode = target
        queue.value = currentQueue.subList(index + 1, currentQueue.size)
        play()
    }

    override fun removeAllFromQueue() {
        queue.value = emptyList()
    }

    override fun play() {
        if (isPlaying.value) return
        val episode = _currentEpisode.value ?: return
        val episodeDuration = episode.duration ?: return

        isPlaying.value = true
        timerJob = coroutineScope.launch {
            while (isActive && timeElapsed.value < episodeDuration) {
                delay(playerSpeed.toMillis())
                timeElapsed.update { it + playerSpeed }
            }

            isPlaying.value = false
            timeElapsed.value = Duration.ZERO

            if (hasNext()) {
                next()
            }
        }
    }

    override fun play(playerEpisode: PlayerEpisode) {
        play(listOf(playerEpisode))
    }

    override fun play(playerEpisodes: List<PlayerEpisode>) {
        if (isPlaying.value) {
            pause()
        }

        val playingEpisode = _currentEpisode.value
        var previousList: List<PlayerEpisode> = emptyList()
        queue.update { currentQueue ->
            playerEpisodes.forEach { episode ->
                previousList = if (currentQueue.contains(episode)) {
                    currentQueue.toMutableList().apply { remove(episode) }
                } else {
                    currentQueue
                }
            }
            if (playingEpisode != null) {
                playerEpisodes + listOf(playingEpisode) + previousList
            } else {
                playerEpisodes + previousList
            }
        }

        next()
    }

    override fun pause() {
        isPlaying.value = false
        timerJob?.cancel()
        timerJob = null
    }

    override fun stop() {
        isPlaying.value = false
        timeElapsed.value = Duration.ZERO
        timerJob?.cancel()
        timerJob = null
    }

    override fun dismiss() {
        stop()
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        sleepTimerRemaining.value = null
        queue.value = emptyList()
        currentEpisode = null
    }

    override fun advanceBy(duration: Duration) {
        val currentEpisodeDuration = _currentEpisode.value?.duration ?: return
        timeElapsed.update {
            (it + duration).coerceAtMost(currentEpisodeDuration)
        }
    }

    override fun rewindBy(duration: Duration) {
        timeElapsed.update {
            (it - duration).coerceAtLeast(Duration.ZERO)
        }
    }

    override fun onSeekingStarted() {
        pause()
    }

    override fun onSeekingFinished(duration: Duration) {
        val currentEpisodeDuration = _currentEpisode.value?.duration ?: return
        timeElapsed.update { duration.coerceIn(Duration.ZERO, currentEpisodeDuration) }
        play()
    }

    override fun increaseSpeed(speed: Duration) {
        _playerSpeed.value += speed
    }

    override fun decreaseSpeed(speed: Duration) {
        _playerSpeed.value -= speed
    }

    override fun setSleepTimer(duration: Duration?) {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        if (duration == null || duration <= Duration.ZERO) {
            sleepTimerRemaining.value = null
            return
        }

        sleepTimerRemaining.value = duration
        sleepTimerJob = coroutineScope.launch {
            var remaining: Duration = duration
            while (isActive && remaining > Duration.ZERO) {
                delay(1_000L)
                remaining = remaining.minusSeconds(1).coerceAtLeast(Duration.ZERO)
                sleepTimerRemaining.value = remaining
            }
            if (isActive) {
                pause()
                sleepTimerRemaining.value = null
            }
        }
    }

    override fun setSkipSilence(enabled: Boolean) {
        skipSilenceEnabled.value = enabled
    }

    override fun next() {
        val currentQueue = queue.value
        if (currentQueue.isEmpty()) return

        timeElapsed.value = Duration.ZERO
        val nextEpisode = currentQueue[0]
        currentEpisode = nextEpisode
        queue.value = currentQueue - nextEpisode
        play()
    }

    override fun previous() {
        timeElapsed.value = Duration.ZERO
        isPlaying.value = false
        timerJob?.cancel()
        timerJob = null
    }

    private fun hasNext(): Boolean = queue.value.isNotEmpty()
}

private operator fun <T> MutableStateFlow<T>.setValue(thisObj: Any?, property: KProperty<*>, value: T) {
    this.value = value
}

private operator fun <T> MutableStateFlow<T>.getValue(thisObj: Any?, property: KProperty<*>): T = this.value
