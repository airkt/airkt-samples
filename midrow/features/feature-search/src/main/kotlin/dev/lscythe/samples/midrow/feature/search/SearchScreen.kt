/*
 * Copyright 2022 Afig Aliyev
 * Modified by AirKt for Midrow, 2026.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.lscythe.samples.midrow.feature.search

import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowSwipeRefresh
import dev.lscythe.samples.midrow.core.model.MediaType
import dev.lscythe.samples.midrow.core.model.Movie
import dev.lscythe.samples.midrow.core.model.TvShow
import dev.lscythe.samples.midrow.core.ui.MediaItem
import dev.lscythe.samples.midrow.core.ui.MidrowContentOrError
import dev.lscythe.samples.midrow.core.ui.MidrowMediaSides
import dev.lscythe.samples.midrow.core.ui.MidrowMediaSwitch
import dev.lscythe.samples.midrow.core.ui.MidrowMessageView
import dev.lscythe.samples.midrow.core.ui.MidrowPagedList
import dev.lscythe.samples.midrow.core.ui.MidrowPosterCard
import dev.lscythe.samples.midrow.core.ui.MidrowPosterCell
import dev.lscythe.samples.midrow.core.ui.MidrowPosterRail
import dev.lscythe.samples.midrow.core.ui.MidrowPosterRailSkeleton
import dev.lscythe.samples.midrow.core.ui.MidrowScreenHeader
import dev.lscythe.samples.midrow.core.ui.MidrowSearchField
import dev.lscythe.samples.midrow.core.ui.MidrowSection
import dev.lscythe.samples.midrow.core.ui.MidrowSectionHeaderSkeleton
import dev.lscythe.samples.midrow.core.ui.R
import dev.lscythe.samples.midrow.core.ui.WindowWidth
import dev.lscythe.samples.midrow.core.ui.asMediaItem
import dev.lscythe.samples.midrow.core.ui.common.MediaTab
import dev.lscythe.samples.midrow.core.ui.currentWindowWidth
import dev.lscythe.samples.midrow.core.ui.posterCardSize
import dev.lscythe.samples.midrow.core.ui.screenContentPadding
import dev.lscythe.samples.midrow.core.ui.screenTopPadding

@Composable
internal fun SearchRoute(
    tab: MediaTab,
    onTabSelect: (MediaTab) -> Unit,
    onSeeAllClick: (MediaType.Common, MediaTab) -> Unit,
    onMovieClick: (Int) -> Unit,
    onTvShowClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val foundMovies = uiState.searchMovies.collectAsLazyPagingItems()
    val foundTvShows = uiState.searchTvShows.collectAsLazyPagingItems()

    Column(
        modifier = modifier
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
            )
            .fillMaxSize()
    ) {
        SearchHeader(
            query = uiState.query,
            onQueryChange = { viewModel.onEvent(SearchEvent.ChangeQuery(it)) },
            tab = tab,
            onTabSelect = onTabSelect
        )
        Crossfade(
            modifier = Modifier.weight(1f),
            targetState = uiState.isSearching,
            label = "search"
        ) { isSearching ->
            if (isSearching) {
                SearchResults(
                    tab = tab,
                    movies = foundMovies,
                    tvShows = foundTvShows,
                    onMovieClick = onMovieClick,
                    onTvShowClick = onTvShowClick
                )
            } else {
                Suggestions(
                    uiState = uiState,
                    tab = tab,
                    onRefresh = { viewModel.onEvent(SearchEvent.Refresh) },
                    onRetry = { viewModel.onEvent(SearchEvent.Retry) },
                    onOfflineModeClick = { viewModel.onEvent(SearchEvent.ClearError) },
                    onSeeAllClick = onSeeAllClick,
                    onMovieClick = onMovieClick,
                    onTvShowClick = onTvShowClick
                )
            }
        }
    }
}

@Composable
private fun SearchHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    tab: MediaTab,
    onTabSelect: (MediaTab) -> Unit
) {
    val windowWidth = currentWindowWidth()
    val mediaSwitch: @Composable (Modifier) -> Unit = {
        MidrowMediaSwitch(selected = tab, onSelect = onTabSelect, modifier = it)
    }
    Column(
        modifier = Modifier.padding(top = screenTopPadding()),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        MidrowScreenHeader(
            titleResourceId = R.string.search,
            mediaSwitch = mediaSwitch.takeIf { windowWidth == WindowWidth.Medium }
        )
        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MidrowSearchField(
                modifier = Modifier.weight(1f),
                query = query,
                onQueryChange = onQueryChange
            )
            if (windowWidth == WindowWidth.Expanded) {
                mediaSwitch(Modifier.width(260.dp))
            }
        }
        if (windowWidth == WindowWidth.Compact) {
            mediaSwitch(Modifier.padding(horizontal = 20.dp))
        }
    }
}

@Composable
private fun SearchResults(
    tab: MediaTab,
    movies: LazyPagingItems<Movie>,
    tvShows: LazyPagingItems<TvShow>,
    onMovieClick: (Int) -> Unit,
    onTvShowClick: (Int) -> Unit
) {
    MidrowMediaSides(selected = tab) { side ->
        when (side) {
            MediaTab.Movies -> MidrowPagedList(
                items = movies,
                asMediaItem = Movie::asMediaItem,
                onClick = onMovieClick
            ) { NothingFound(R.string.no_movies_found, R.string.no_movies_found_hint) }

            MediaTab.TvShows -> MidrowPagedList(
                items = tvShows,
                asMediaItem = TvShow::asMediaItem,
                onClick = onTvShowClick
            ) { NothingFound(R.string.no_tv_shows_found, R.string.no_tv_shows_found_hint) }
        }
    }
}

@Composable
private fun NothingFound(@StringRes titleResourceId: Int, @StringRes hintResourceId: Int) {
    MidrowMessageView(
        modifier = Modifier.fillMaxSize(),
        sceneResourceId = R.drawable.scene_search_none,
        title = stringResource(id = titleResourceId),
        body = stringResource(id = hintResourceId)
    )
}

@Composable
private fun Suggestions(
    uiState: SearchUiState,
    tab: MediaTab,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onOfflineModeClick: () -> Unit,
    onSeeAllClick: (MediaType.Common, MediaTab) -> Unit,
    onMovieClick: (Int) -> Unit,
    onTvShowClick: (Int) -> Unit
) {
    MidrowSwipeRefresh(isRefreshing = uiState.isLoading, onRefresh = onRefresh) {
        MidrowContentOrError(
            error = uiState.error,
            onRetry = onRetry,
            onOfflineModeClick = onOfflineModeClick.takeIf { uiState.hasContent }
        ) {
            MidrowMediaSides(selected = tab) { side ->
                SuggestedSections(
                    sections = when (side) {
                        MediaTab.Movies -> uiState.movieSections()
                        MediaTab.TvShows -> uiState.tvShowSections()
                    },
                    onSeeAllClick = { onSeeAllClick(it, side) },
                    onClick = when (side) {
                        MediaTab.Movies -> onMovieClick
                        MediaTab.TvShows -> onTvShowClick
                    }
                )
            }
        }
    }
}

private class SearchSection(
    val mediaType: MediaType.Common,
    @StringRes val titleResourceId: Int,
    val items: List<MediaItem>,
    val isLoading: Boolean
)

private fun discoverAndTrending(
    discover: List<MediaItem>,
    isDiscoverLoading: Boolean,
    trending: List<MediaItem>,
    isTrendingLoading: Boolean
) = listOf(
    SearchSection(MediaType.Common.Discover, R.string.discover, discover, isDiscoverLoading),
    SearchSection(MediaType.Common.Trending, R.string.trending, trending, isTrendingLoading)
)

private fun SearchUiState.movieSections() = discoverAndTrending(
    discover = movies[MediaType.Movie.Discover].orEmpty().map(Movie::asMediaItem),
    isDiscoverLoading = loadStates[MediaType.Movie.Discover] != false,
    trending = movies[MediaType.Movie.Trending].orEmpty().map(Movie::asMediaItem),
    isTrendingLoading = loadStates[MediaType.Movie.Trending] != false
)

private fun SearchUiState.tvShowSections() = discoverAndTrending(
    discover = tvShows[MediaType.TvShow.Discover].orEmpty().map(TvShow::asMediaItem),
    isDiscoverLoading = loadStates[MediaType.TvShow.Discover] != false,
    trending = tvShows[MediaType.TvShow.Trending].orEmpty().map(TvShow::asMediaItem),
    isTrendingLoading = loadStates[MediaType.TvShow.Trending] != false
)

@Composable
private fun SuggestedSections(
    sections: List<SearchSection>,
    onSeeAllClick: (MediaType.Common) -> Unit,
    onClick: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = screenContentPadding(top = 20.dp)
    ) {
        sections.forEach { section ->
            item(key = section.mediaType.name) {
                if (section.items.isNotEmpty()) {
                    MidrowSection(
                        titleResourceId = section.titleResourceId,
                        onSeeAllClick = { onSeeAllClick(section.mediaType) }
                    ) { SectionItems(section = section, onClick = onClick) }
                } else if (section.isLoading) {
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        MidrowSectionHeaderSkeleton()
                        MidrowPosterRailSkeleton(posterSize = searchPosterSize())
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionItems(section: SearchSection, onClick: (Int) -> Unit) {
    val isGrid = section.mediaType == MediaType.Common.Trending &&
        currentWindowWidth() == WindowWidth.Medium
    if (isGrid) {
        PosterGrid(items = section.items.take(2 * GridColumns), onClick = onClick)
    } else {
        val posterSize = searchPosterSize()
        MidrowPosterRail(items = section.items) {
            MidrowPosterCard(item = it, onClick = { onClick(it.id) }, posterSize = posterSize)
        }
    }
}

@Composable
private fun searchPosterSize() = if (currentWindowWidth() == WindowWidth.Medium) {
    DpSize(width = 180.dp, height = 270.dp)
} else {
    posterCardSize()
}

@Composable
private fun PosterGrid(items: List<MediaItem>, onClick: (Int) -> Unit) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        items.chunked(GridColumns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                row.forEach {
                    MidrowPosterCell(
                        modifier = Modifier.weight(1f),
                        item = it,
                        onClick = { onClick(it.id) }
                    )
                }
            }
        }
    }
}

private const val GridColumns = 3
