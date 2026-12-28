/*
 * Copyright 2021 The Android Open Source Project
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

package dev.lscythe.samples.galepod.ui.player

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.lscythe.samples.galepod.core.data.repository.EpisodeStore
import dev.lscythe.samples.galepod.core.player.EpisodePlayer
import dev.lscythe.samples.galepod.core.player.EpisodePlayerState
import dev.lscythe.samples.galepod.core.player.model.PlayerEpisode
import dev.lscythe.samples.galepod.core.player.model.toPlayerEpisode
import dev.lscythe.samples.galepod.player.EpisodeProgress
import dev.lscythe.samples.galepod.player.PlaybackStateStore
import dev.lscythe.samples.galepod.ui.Screen
import java.time.Duration
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class PlayerUiState(
    val displayedEpisode: PlayerEpisode? = null,
    val displayedEpisodeProgress: EpisodeProgress? = null,
    val isViewingActiveEpisode: Boolean = true,
    val isLoadingRequestedEpisode: Boolean = false,
    val episodePlayerState: EpisodePlayerState = EpisodePlayerState(),
) {
    val displayedPosition: Duration
        get() = when {
            isViewingActiveEpisode -> episodePlayerState.timeElapsed
            displayedEpisodeProgress?.hasStarted == true -> Duration.ofMillis(displayedEpisodeProgress.positionMs)
            else -> Duration.ZERO
        }

    val displayedDuration: Duration?
        get() = episodePlayerState.duration.takeIf { isViewingActiveEpisode && it > Duration.ZERO } ?: displayedEpisode?.duration

    val displayedBuffer: Duration
        get() = if (isViewingActiveEpisode) episodePlayerState.bufferedPosition else Duration.ZERO

    val showsPause: Boolean
        get() = isViewingActiveEpisode && (episodePlayerState.isPlaying || episodePlayerState.isBuffering)

    val canSkipNext: Boolean
        get() = isViewingActiveEpisode && episodePlayerState.queue.isNotEmpty()

    val otherEpisodePlaying: PlayerEpisode?
        get() = episodePlayerState.currentEpisode.takeIf { !isViewingActiveEpisode }

    val hasNotes: Boolean
        get() = displayedEpisode?.summary?.isNotBlank() == true

    val speedPodcastName: String?
        get() = episodePlayerState.currentEpisode?.podcastName
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val episodeStore: EpisodeStore,
    private val episodePlayer: EpisodePlayer,
    private val playbackStateStore: PlaybackStateStore,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val requestedEpisodeUri = MutableStateFlow(
        savedStateHandle.get<String>(Screen.ARG_EPISODE_URI)?.let(Uri::decode),
    )

    private val viewedEpisodeFlow = requestedEpisodeUri.flatMapLatest { uri ->
        if (uri.isNullOrBlank()) {
            flowOf(null)
        } else {
            episodeStore.episodeAndPodcastWithUri(uri)
                .map<_, PlayerEpisode?> { it.toPlayerEpisode() }
                .catch { emit(null) }
        }
    }

    val uiState: StateFlow<PlayerUiState> = combine(
        requestedEpisodeUri,
        viewedEpisodeFlow,
        episodePlayer.playerState,
        playbackStateStore.episodeProgressFlow,
    ) { uri, viewedEpisode, playerState, progressMap ->
        val isViewingActive = uri.isNullOrBlank() || playerState.currentEpisode?.uri == uri
        val displayedEpisode = if (isViewingActive) playerState.currentEpisode else viewedEpisode
        val isLoadingRequested = !uri.isNullOrBlank() && !isViewingActive && viewedEpisode == null
        PlayerUiState(
            displayedEpisode = displayedEpisode,
            displayedEpisodeProgress = displayedEpisode?.let { progressMap[it.uri] },
            isViewingActiveEpisode = isViewingActive,
            isLoadingRequestedEpisode = isLoadingRequested,
            episodePlayerState = playerState,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = run {
            val uri = requestedEpisodeUri.value
            val playerState = episodePlayer.playerState.value
            val isViewingActive = uri.isNullOrBlank() || playerState.currentEpisode?.uri == uri
            val displayed = if (isViewingActive) playerState.currentEpisode else null
            PlayerUiState(
                displayedEpisode = displayed,
                displayedEpisodeProgress = displayed?.let { playbackStateStore.getEpisodeProgress(it.uri) },
                isViewingActiveEpisode = isViewingActive,
                isLoadingRequestedEpisode = !uri.isNullOrBlank() && !isViewingActive,
                episodePlayerState = playerState,
            )
        },
    )

    fun onPlay() {
        if (uiState.value.isViewingActiveEpisode) {
            episodePlayer.play()
        } else {
            uiState.value.displayedEpisode?.let { episodePlayer.play(it) }
        }
    }

    fun onPause() {
        if (uiState.value.isViewingActiveEpisode) {
            episodePlayer.pause()
        }
    }

    fun onStop() {
        if (uiState.value.isViewingActiveEpisode) {
            episodePlayer.stop()
        }
    }

    fun onPrevious() {
        if (uiState.value.isViewingActiveEpisode) {
            episodePlayer.previous()
        }
    }

    fun onNext() {
        if (uiState.value.isViewingActiveEpisode) {
            episodePlayer.next()
        }
    }

    fun onAdvanceBy(duration: Duration) {
        if (uiState.value.isViewingActiveEpisode) {
            episodePlayer.advanceBy(duration)
        }
    }

    fun onRewindBy(duration: Duration) {
        if (uiState.value.isViewingActiveEpisode) {
            episodePlayer.rewindBy(duration)
        }
    }

    fun onSeekingStarted() {
        if (uiState.value.isViewingActiveEpisode) {
            episodePlayer.onSeekingStarted()
        }
    }

    fun onSeekingFinished(duration: Duration) {
        if (uiState.value.isViewingActiveEpisode) {
            episodePlayer.onSeekingFinished(duration)
        } else {
            uiState.value.displayedEpisode?.let { episodePlayer.play(it, duration) }
        }
    }

    fun onAddToQueue() {
        uiState.value.displayedEpisode?.let {
            episodePlayer.addToQueue(it)
        }
    }

    fun onSwitchToActiveEpisode() {
        requestedEpisodeUri.value = null
    }

    fun onSetPlaybackSpeed(speed: Float) {
        episodePlayer.setPlaybackSpeed(speed)
    }

    fun onSetSkipSilence(enabled: Boolean) {
        episodePlayer.setSkipSilence(enabled)
    }

    fun onToggleDisplayedEpisodePlayed() {
        val episode = uiState.value.displayedEpisode ?: return
        val currentlyPlayed = playbackStateStore.getEpisodeProgress(episode.uri)?.isPlayed == true
        val durationMs = episode.duration?.toMillis()
            ?: uiState.value.episodePlayerState.duration.takeIf { it > Duration.ZERO }?.toMillis()
            ?: 0L
        playbackStateStore.markEpisodePlayed(episode.uri, durationMs, played = !currentlyPlayed)
    }

    fun onSetSleepTimer(duration: Duration?) {
        episodePlayer.setSleepTimer(duration)
    }

    fun onRemoveFromQueue(episode: PlayerEpisode) {
        episodePlayer.removeFromQueue(episode)
    }

    fun onPlayFromQueue(index: Int) {
        episodePlayer.playFromQueue(index)
    }

    fun onClearQueue() {
        episodePlayer.removeAllFromQueue()
    }

    fun onErrorShown() {
        episodePlayer.clearError()
    }
}
