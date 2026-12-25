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

package dev.lscythe.samples.midrow.feature.home

import androidx.annotation.StringRes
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowSwipeRefresh
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme
import dev.lscythe.samples.midrow.core.model.MediaType
import dev.lscythe.samples.midrow.core.model.Movie
import dev.lscythe.samples.midrow.core.model.TvShow
import dev.lscythe.samples.midrow.core.ui.MediaItem
import dev.lscythe.samples.midrow.core.ui.MidrowContentOrError
import dev.lscythe.samples.midrow.core.ui.MidrowMediaSwitch
import dev.lscythe.samples.midrow.core.ui.MidrowPosterCard
import dev.lscythe.samples.midrow.core.ui.MidrowPosterRail
import dev.lscythe.samples.midrow.core.ui.MidrowPosterRailSkeleton
import dev.lscythe.samples.midrow.core.ui.MidrowRail
import dev.lscythe.samples.midrow.core.ui.MidrowRankedList
import dev.lscythe.samples.midrow.core.ui.MidrowRankedListSkeleton
import dev.lscythe.samples.midrow.core.ui.MidrowScreenHeader
import dev.lscythe.samples.midrow.core.ui.MidrowSection
import dev.lscythe.samples.midrow.core.ui.MidrowSectionHeaderSkeleton
import dev.lscythe.samples.midrow.core.ui.MidrowUpcomingCard
import dev.lscythe.samples.midrow.core.ui.MidrowUpcomingRailSkeleton
import dev.lscythe.samples.midrow.core.ui.MidrowWideCard
import dev.lscythe.samples.midrow.core.ui.R
import dev.lscythe.samples.midrow.core.ui.WindowWidth
import dev.lscythe.samples.midrow.core.ui.asMediaItem
import dev.lscythe.samples.midrow.core.ui.common.MediaTab
import dev.lscythe.samples.midrow.core.ui.currentWindowWidth
import dev.lscythe.samples.midrow.core.ui.screenContentPadding
import dev.lscythe.samples.midrow.core.ui.screenTopPadding

@Composable
internal fun HomeRoute(
    onSeeAllClick: (MediaType.Common, MediaTab) -> Unit,
    onMovieClick: (Int) -> Unit,
    onTvShowClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        uiState = uiState,
        onSeeAllClick = onSeeAllClick,
        onMovieClick = onMovieClick,
        onTvShowClick = onTvShowClick,
        onRefresh = { viewModel.onEvent(HomeEvent.Refresh) },
        onRetry = { viewModel.onEvent(HomeEvent.Retry) },
        onOfflineModeClick = { viewModel.onEvent(HomeEvent.ClearError) },
        modifier = modifier
    )
}

@Composable
private fun HomeScreen(
    uiState: HomeUiState,
    onSeeAllClick: (MediaType.Common, MediaTab) -> Unit,
    onMovieClick: (Int) -> Unit,
    onTvShowClick: (Int) -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onOfflineModeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tab by rememberSaveable { mutableStateOf(MediaTab.Movies) }
    MidrowSwipeRefresh(
        modifier = modifier.windowInsetsPadding(
            WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
        ),
        isRefreshing = uiState.isLoading,
        onRefresh = onRefresh
    ) {
        MidrowContentOrError(
            error = uiState.error,
            onRetry = onRetry,
            onOfflineModeClick = onOfflineModeClick.takeIf { uiState.hasContent },
            errorHeader = { HomeHeader(modifier = Modifier.padding(top = screenTopPadding())) }
        ) {
            HomeContent(
                tab = tab,
                onTabSelect = { tab = it },
                sections = when (tab) {
                    MediaTab.Movies -> uiState.movieSections()
                    MediaTab.TvShows -> uiState.tvShowSections()
                },
                onSeeAllClick = { onSeeAllClick(it, tab) },
                onClick = when (tab) {
                    MediaTab.Movies -> onMovieClick
                    MediaTab.TvShows -> onTvShowClick
                }
            )
        }
    }
}

private class HomeSection(
    val mediaType: MediaType.Common,
    @StringRes val titleResourceId: Int,
    val items: List<MediaItem>,
    val isLoading: Boolean
)

private fun HomeUiState.movieSections(): List<HomeSection> {
    fun section(
        type: MediaType.Movie,
        common: MediaType.Common,
        @StringRes titleResourceId: Int
    ) = HomeSection(
        mediaType = common,
        titleResourceId = titleResourceId,
        items = movies[type].orEmpty().map(Movie::asMediaItem),
        isLoading = loadStates[type] != false
    )
    return listOf(
        section(MediaType.Movie.Upcoming, MediaType.Common.Upcoming, R.string.upcoming_movies),
        section(MediaType.Movie.TopRated, MediaType.Common.TopRated, R.string.top_rated),
        section(MediaType.Movie.Popular, MediaType.Common.Popular, R.string.most_popular),
        section(MediaType.Movie.NowPlaying, MediaType.Common.NowPlaying, R.string.now_playing)
    )
}

private fun HomeUiState.tvShowSections(): List<HomeSection> {
    fun section(
        type: MediaType.TvShow,
        common: MediaType.Common,
        @StringRes titleResourceId: Int
    ) = HomeSection(
        mediaType = common,
        titleResourceId = titleResourceId,
        items = tvShows[type].orEmpty().map(TvShow::asMediaItem),
        isLoading = loadStates[type] != false
    )
    return listOf(
        section(MediaType.TvShow.TopRated, MediaType.Common.TopRated, R.string.top_rated),
        section(MediaType.TvShow.Popular, MediaType.Common.Popular, R.string.most_popular),
        section(MediaType.TvShow.NowPlaying, MediaType.Common.NowPlaying, R.string.on_the_air)
    )
}

@Composable
private fun HomeContent(
    tab: MediaTab,
    onTabSelect: (MediaTab) -> Unit,
    sections: List<HomeSection>,
    onSeeAllClick: (MediaType.Common) -> Unit,
    onClick: (Int) -> Unit
) {
    val isExpanded = currentWindowWidth() == WindowWidth.Expanded
    val upcoming = sections.find { it.mediaType == MediaType.Common.Upcoming }
    val topRated = sections.first { it.mediaType == MediaType.Common.TopRated }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(SectionGap),
        contentPadding = screenContentPadding(top = screenTopPadding())
    ) {
        item(key = "header") {
            HomeHeader { MidrowMediaSwitch(selected = tab, onSelect = onTabSelect, modifier = it) }
        }
        item(key = "$tab/leading") {
            if (isExpanded && upcoming != null) {
                Row(
                    modifier = Modifier.animateItem(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Section(upcoming, onSeeAllClick, onClick, Modifier.weight(1f))
                    Section(topRated, onSeeAllClick, onClick, Modifier.width(400.dp))
                }
            } else {
                Column(
                    modifier = Modifier.animateItem(),
                    verticalArrangement = Arrangement.spacedBy(SectionGap)
                ) {
                    listOfNotNull(upcoming, topRated).forEach {
                        Section(it, onSeeAllClick, onClick)
                    }
                }
            }
        }
        sections.filter { it != upcoming && it != topRated }.forEach {
            item(key = "$tab/${it.mediaType}") {
                Section(it, onSeeAllClick, onClick, Modifier.animateItem())
            }
        }
    }
}

@Composable
private fun HomeHeader(
    modifier: Modifier = Modifier,
    mediaSwitch: @Composable ((Modifier) -> Unit)? = null
) {
    MidrowScreenHeader(
        modifier = modifier,
        titleResourceId = R.string.midrow,
        style = MidrowTheme.typography.brand,
        hasMark = true,
        gap = SectionGap,
        mediaSwitch = mediaSwitch
    )
}

@Composable
private fun Section(
    section: HomeSection,
    onSeeAllClick: (MediaType.Common) -> Unit,
    onClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (section.items.isNotEmpty()) {
        MidrowSection(
            modifier = modifier,
            titleResourceId = section.titleResourceId,
            onSeeAllClick = { onSeeAllClick(section.mediaType) }
        ) { SectionItems(section = section, onClick = onClick) }
    } else if (section.isLoading) {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(20.dp)) {
            MidrowSectionHeaderSkeleton()
            when (section.mediaType) {
                MediaType.Common.Upcoming -> MidrowUpcomingRailSkeleton()
                MediaType.Common.TopRated -> MidrowRankedListSkeleton(count = rankedCount())
                else -> MidrowPosterRailSkeleton()
            }
        }
    }
}

@Composable
private fun SectionItems(section: HomeSection, onClick: (Int) -> Unit) {
    when (section.mediaType) {
        MediaType.Common.TopRated -> MidrowRankedList(
            items = section.items.take(rankedCount()),
            onClick = onClick
        )

        MediaType.Common.Upcoming -> MidrowRail(items = section.items) {
            MidrowUpcomingCard(item = it, onClick = { onClick(it.id) })
        }

        MediaType.Common.NowPlaying -> MidrowRail(items = section.items) {
            MidrowWideCard(item = it, onClick = { onClick(it.id) })
        }

        else -> MidrowPosterRail(items = section.items) {
            MidrowPosterCard(item = it, onClick = { onClick(it.id) })
        }
    }
}

@Composable
private fun rankedCount() = if (currentWindowWidth() == WindowWidth.Expanded) 4 else 3

private val SectionGap = 26.dp
