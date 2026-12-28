/*
 * Copyright 2020 The Android Open Source Project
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

package dev.lscythe.samples.galepod.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.lscythe.samples.galepod.core.data.database.model.EpisodeToPodcast
import dev.lscythe.samples.galepod.core.data.repository.EpisodeStore
import dev.lscythe.samples.galepod.core.data.repository.PodcastStore
import dev.lscythe.samples.galepod.core.data.repository.PodcastsRepository
import dev.lscythe.samples.galepod.core.domain.FilterableCategoriesUseCase
import dev.lscythe.samples.galepod.core.domain.PodcastCategoryFilterUseCase
import dev.lscythe.samples.galepod.core.model.CategoryInfo
import dev.lscythe.samples.galepod.core.model.EpisodeInfo
import dev.lscythe.samples.galepod.core.model.FilterableCategoriesModel
import dev.lscythe.samples.galepod.core.model.LibraryInfo
import dev.lscythe.samples.galepod.core.model.PodcastCategoryFilterResult
import dev.lscythe.samples.galepod.core.model.PodcastInfo
import dev.lscythe.samples.galepod.core.model.PodcastToEpisodeInfo
import dev.lscythe.samples.galepod.core.model.asDaoModel
import dev.lscythe.samples.galepod.core.model.asExternalModel
import dev.lscythe.samples.galepod.core.model.asPodcastToEpisodeInfo
import dev.lscythe.samples.galepod.core.player.EpisodePlayer
import dev.lscythe.samples.galepod.core.player.EpisodePlayerState
import dev.lscythe.samples.galepod.core.player.model.PlayerEpisode
import dev.lscythe.samples.galepod.core.util.combine
import dev.lscythe.samples.galepod.player.EpisodeProgress
import dev.lscythe.samples.galepod.player.PlaybackStateStore
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine as coroutinesCombine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val podcastsRepository: PodcastsRepository,
    private val podcastStore: PodcastStore,
    private val episodeStore: EpisodeStore,
    private val podcastCategoryFilterUseCase: PodcastCategoryFilterUseCase,
    private val filterableCategoriesUseCase: FilterableCategoriesUseCase,
    private val episodePlayer: EpisodePlayer,
    private val playbackStateStore: PlaybackStateStore,
) : ViewModel() {

    private val selectedHomeCategory = MutableStateFlow(HomeCategory.Discover)
    private val homeCategories = MutableStateFlow(HomeCategory.entries)
    private val selectedCategory = MutableStateFlow<CategoryInfo?>(null)
    private val searchQuery = MutableStateFlow("")
    private val refreshing = MutableStateFlow(false)
    private val refreshFailed = MutableStateFlow(false)

    private val retryRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    // Not shared: a failure inside shareIn would crash the app instead of reaching retryWhen in state.
    private val subscribedPodcasts = podcastStore.followedPodcastsSortedByLastEpisode()

    private val filterableCategoriesFlow = selectedCategory
        .flatMapLatest { category -> filterableCategoriesUseCase(category) }

    private val categoryFilterResultFlow = filterableCategoriesFlow
        .map { it.selectedCategory }
        .distinctUntilChanged()
        .flatMapLatest { selected -> podcastCategoryFilterUseCase(selected) }

    private val searchResultsFlow = searchQuery
        .map { it.trim() }
        .debounce(200)
        .distinctUntilChanged()
        .flatMapLatest { query ->
            if (query.isBlank()) {
                flowOf(SearchResults())
            } else {
                coroutinesCombine(
                    podcastStore.searchPodcastByTitle(query, limit = 15),
                    episodeStore.searchEpisodes(query, limit = 30),
                ) { podcasts, episodes ->
                    SearchResults(
                        query = query,
                        podcasts = podcasts.map { it.asExternalModel() },
                        episodes = episodes.map { it.asPodcastToEpisodeInfo() },
                    )
                }
            }
        }

    private val baseState = combine(
        homeCategories,
        selectedHomeCategory,
        subscribedPodcasts,
        refreshing,
        filterableCategoriesFlow,
        categoryFilterResultFlow,
        subscribedPodcasts.flatMapLatest { podcasts ->
            episodeStore.episodesInPodcasts(
                podcastUris = podcasts.map { it.podcast.uri },
                limit = 20,
            )
        },
    ) {
            homeCategories,
            homeCategory,
            podcasts,
            isRefreshing,
            filterableCategories,
            podcastCategoryFilterResult,
            libraryEpisodes,
        ->
        val effectiveHomeCategory =
            if (podcasts.isEmpty()) HomeCategory.Discover else homeCategory
        HomeScreenUiState(
            isLoading = isRefreshing,
            isFirstLoad = isRefreshing && podcasts.isEmpty() && filterableCategories.isEmpty,
            homeCategories = homeCategories,
            selectedHomeCategory = effectiveHomeCategory,
            featuredPodcasts = podcasts.map { it.asExternalModel() },
            filterableCategoriesModel = filterableCategories,
            podcastCategoryFilterResult = podcastCategoryFilterResult,
            library = libraryEpisodes.asLibrary(),
        )
    }

    private val playerAndProgressFlow = coroutinesCombine(
        episodePlayer.playerState,
        playbackStateStore.episodeProgressFlow,
    ) { playerState, progressMap -> playerState to progressMap }

    val state: StateFlow<HomeScreenUiState> = coroutinesCombine(
        baseState,
        searchQuery,
        searchResultsFlow,
        refreshFailed,
        playerAndProgressFlow,
    ) { base, query, searchResults, hasRefreshFailed, (playerState, progressMap) ->
        base.copy(
            searchQuery = query,
            searchResults = searchResults,
            hasRefreshFailed = hasRefreshFailed,
            playerState = playerState,
            episodeProgress = progressMap,
        )
    }.retryWhen { _, _ ->
        emit(HomeScreenUiState(isLoading = false, hasFailed = true))
        retryRequests.first()
        true
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeScreenUiState(),
    )

    init {
        refresh(force = false)
    }

    fun refresh(force: Boolean = true) {
        retryRequests.tryEmit(Unit)
        viewModelScope.launch {
            refreshing.value = true
            refreshFailed.value = false
            runCatching {
                podcastsRepository.updatePodcasts(force)
            }.onFailure {
                refreshFailed.value = true
            }
            refreshing.value = false
        }
    }

    fun onHomeAction(action: HomeAction) {
        when (action) {
            is HomeAction.CategorySelected -> selectedCategory.value = action.category

            is HomeAction.HomeCategorySelected -> selectedHomeCategory.value = action.category

            is HomeAction.SearchQueryChanged -> searchQuery.value = action.query

            is HomeAction.PodcastUnfollowed -> unfollowPodcast(action.podcast)

            is HomeAction.QueueEpisode -> episodePlayer.addToQueue(action.episode)

            is HomeAction.PlayOrToggleEpisode -> playOrToggleEpisode(action.episode)

            is HomeAction.ToggleEpisodePlayed -> playbackStateStore.markEpisodePlayed(
                episodeUri = action.episode.uri,
                durationMs = action.episode.duration?.toMillis() ?: 0L,
                played = action.played,
            )

            is HomeAction.SetSkipSilence -> episodePlayer.setSkipSilence(action.enabled)

            is HomeAction.TogglePodcastFollowed -> togglePodcastFollowed(action.podcast)

            HomeAction.Refresh -> refresh(force = true)

            HomeAction.DismissRefreshError -> refreshFailed.value = false

            HomeAction.TogglePlayPause -> togglePlayPause()

            HomeAction.DismissMiniPlayer -> episodePlayer.dismiss()

            is HomeAction.RemoveFromQueue -> episodePlayer.removeFromQueue(action.episode)

            is HomeAction.PlayFromQueue -> episodePlayer.playFromQueue(action.index)

            HomeAction.ClearQueue -> episodePlayer.removeAllFromQueue()

            HomeAction.ClearPlayerError -> episodePlayer.clearError()
        }
    }

    private fun playOrToggleEpisode(episode: PlayerEpisode) {
        val currentState = episodePlayer.playerState.value
        if (currentState.currentEpisode?.uri == episode.uri && currentState.isPlaying) {
            episodePlayer.pause()
        } else {
            episodePlayer.play(episode)
        }
    }

    private fun togglePlayPause() {
        if (episodePlayer.playerState.value.isPlaying) {
            episodePlayer.pause()
        } else {
            episodePlayer.play()
        }
    }

    private fun unfollowPodcast(podcast: PodcastInfo) {
        viewModelScope.launch {
            podcastStore.unfollowPodcast(podcast.uri)
        }
    }

    private fun togglePodcastFollowed(podcast: PodcastInfo) {
        viewModelScope.launch {
            podcastStore.togglePodcastFollowed(podcast.uri)
        }
    }
}

private fun List<EpisodeToPodcast>.asLibrary(): LibraryInfo = LibraryInfo(
    episodes = this.map { it.asPodcastToEpisodeInfo() },
)

enum class HomeCategory {
    Library,
    Discover,
}

data class SearchResults(
    val query: String = "",
    val podcasts: List<PodcastInfo> = emptyList(),
    val episodes: List<PodcastToEpisodeInfo> = emptyList(),
)

sealed interface HomeAction {
    data class CategorySelected(val category: CategoryInfo) : HomeAction
    data class HomeCategorySelected(val category: HomeCategory) : HomeAction
    data class SearchQueryChanged(val query: String) : HomeAction
    data class PodcastUnfollowed(val podcast: PodcastInfo) : HomeAction
    data class TogglePodcastFollowed(val podcast: PodcastInfo) : HomeAction
    data class QueueEpisode(val episode: PlayerEpisode) : HomeAction
    data class PlayOrToggleEpisode(val episode: PlayerEpisode) : HomeAction
    data class ToggleEpisodePlayed(val episode: EpisodeInfo, val played: Boolean) : HomeAction
    data class SetSkipSilence(val enabled: Boolean) : HomeAction
    data object Refresh : HomeAction
    data object DismissRefreshError : HomeAction
    data object TogglePlayPause : HomeAction
    data object DismissMiniPlayer : HomeAction
    data class RemoveFromQueue(val episode: PlayerEpisode) : HomeAction
    data class PlayFromQueue(val index: Int) : HomeAction
    data object ClearQueue : HomeAction
    data object ClearPlayerError : HomeAction
}

data class HomeScreenUiState(
    val isLoading: Boolean = true,
    val isFirstLoad: Boolean = false,
    val hasFailed: Boolean = false,
    val hasRefreshFailed: Boolean = false,
    val searchQuery: String = "",
    val searchResults: SearchResults = SearchResults(),
    val featuredPodcasts: List<PodcastInfo> = emptyList(),
    val selectedHomeCategory: HomeCategory = HomeCategory.Discover,
    val homeCategories: List<HomeCategory> = emptyList(),
    val filterableCategoriesModel: FilterableCategoriesModel = FilterableCategoriesModel(),
    val podcastCategoryFilterResult: PodcastCategoryFilterResult = PodcastCategoryFilterResult(),
    val library: LibraryInfo = LibraryInfo(),
    val playerState: EpisodePlayerState = EpisodePlayerState(),
    val episodeProgress: Map<String, EpisodeProgress> = emptyMap(),
)
