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

package dev.lscythe.samples.galepod.ui.podcast

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.lscythe.samples.galepod.core.data.repository.EpisodeStore
import dev.lscythe.samples.galepod.core.data.repository.PodcastStore
import dev.lscythe.samples.galepod.core.model.EpisodeInfo
import dev.lscythe.samples.galepod.core.model.PodcastInfo
import dev.lscythe.samples.galepod.core.model.asExternalModel
import dev.lscythe.samples.galepod.core.player.EpisodePlayer
import dev.lscythe.samples.galepod.core.player.EpisodePlayerState
import dev.lscythe.samples.galepod.core.player.model.PlayerEpisode
import dev.lscythe.samples.galepod.player.EpisodeProgress
import dev.lscythe.samples.galepod.player.PlaybackStateStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface PodcastUiState {
    data object Loading : PodcastUiState
    data class Ready(
        val podcast: PodcastInfo,
        val episodes: List<EpisodeInfo>,
        val isNotificationsEnabled: Boolean = false,
        val playerState: EpisodePlayerState = EpisodePlayerState(),
        val episodeProgress: Map<String, EpisodeProgress> = emptyMap(),
    ) : PodcastUiState
}

/**
 * ViewModel that handles the business logic and screen state of the Podcast details screen.
 */
@HiltViewModel(assistedFactory = PodcastDetailsViewModel.Factory::class)
class PodcastDetailsViewModel @AssistedInject constructor(
    episodeStore: EpisodeStore,
    private val episodePlayer: EpisodePlayer,
    private val podcastStore: PodcastStore,
    private val playbackStateStore: PlaybackStateStore,
    @Assisted private val podcastUri: String,
) : ViewModel() {

    private val decodedPodcastUri = Uri.decode(podcastUri)
    private val notificationsEnabled = MutableStateFlow(
        playbackStateStore.isPodcastNotificationsEnabled(decodedPodcastUri),
    )

    val state: StateFlow<PodcastUiState> =
        combine(
            podcastStore.podcastWithExtraInfo(decodedPodcastUri),
            episodeStore.episodesInPodcast(decodedPodcastUri),
            notificationsEnabled,
            episodePlayer.playerState,
            playbackStateStore.episodeProgressFlow,
        ) { podcast, episodeToPodcasts, isNotified, playerState, progressMap ->
            val episodes = episodeToPodcasts.map { it.episode.asExternalModel() }
            PodcastUiState.Ready(
                podcast = podcast.podcast.asExternalModel().copy(isSubscribed = podcast.isFollowed),
                episodes = episodes,
                isNotificationsEnabled = isNotified,
                playerState = playerState,
                episodeProgress = progressMap,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PodcastUiState.Loading,
        )

    fun toggleSubscribe(podcast: PodcastInfo) {
        viewModelScope.launch {
            podcastStore.togglePodcastFollowed(podcast.uri)
        }
    }

    fun toggleNotifications(): Boolean {
        val next = !notificationsEnabled.value
        notificationsEnabled.value = next
        playbackStateStore.setPodcastNotificationsEnabled(decodedPodcastUri, next)
        return next
    }

    fun onPlayOrToggleEpisode(episode: PlayerEpisode) {
        val currentState = episodePlayer.playerState.value
        if (currentState.currentEpisode?.uri == episode.uri && currentState.isPlaying) {
            episodePlayer.pause()
        } else {
            episodePlayer.play(episode)
        }
    }

    fun onTogglePlayPause() {
        if (episodePlayer.playerState.value.isPlaying) {
            episodePlayer.pause()
        } else {
            episodePlayer.play()
        }
    }

    fun onDismissMiniPlayer() {
        episodePlayer.dismiss()
    }

    fun onQueueEpisode(playerEpisode: PlayerEpisode) {
        episodePlayer.addToQueue(playerEpisode)
    }

    fun onToggleEpisodePlayed(episode: EpisodeInfo, played: Boolean) {
        playbackStateStore.markEpisodePlayed(
            episodeUri = episode.uri,
            durationMs = episode.duration?.toMillis() ?: 0L,
            played = played,
        )
    }

    fun onPlayerErrorShown() {
        episodePlayer.clearError()
    }

    @AssistedFactory
    interface Factory {
        fun create(podcastUri: String): PodcastDetailsViewModel
    }
}
