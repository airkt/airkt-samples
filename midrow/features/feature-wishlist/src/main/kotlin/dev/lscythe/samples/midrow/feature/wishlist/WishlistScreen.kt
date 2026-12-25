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

package dev.lscythe.samples.midrow.feature.wishlist

import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowButton
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowSwipeRefresh
import dev.lscythe.samples.midrow.core.designsystem.component.midrowPlaceholder
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme
import dev.lscythe.samples.midrow.core.model.MovieDetails
import dev.lscythe.samples.midrow.core.model.TvShowDetails
import dev.lscythe.samples.midrow.core.ui.MidrowContentOrError
import dev.lscythe.samples.midrow.core.ui.MidrowMediaSides
import dev.lscythe.samples.midrow.core.ui.MidrowMediaSwitch
import dev.lscythe.samples.midrow.core.ui.MidrowMessageView
import dev.lscythe.samples.midrow.core.ui.MidrowPosterCell
import dev.lscythe.samples.midrow.core.ui.MidrowScreenHeader
import dev.lscythe.samples.midrow.core.ui.R
import dev.lscythe.samples.midrow.core.ui.WindowWidth
import dev.lscythe.samples.midrow.core.ui.common.MediaTab
import dev.lscythe.samples.midrow.core.ui.currentWindowWidth
import dev.lscythe.samples.midrow.core.ui.gridPosterRatio
import dev.lscythe.samples.midrow.core.ui.mapper.NoMovieRuntimeValue
import dev.lscythe.samples.midrow.core.ui.mapper.asNames
import dev.lscythe.samples.midrow.core.ui.screenContentPadding
import dev.lscythe.samples.midrow.core.ui.screenTopPadding

@Composable
internal fun WishlistRoute(
    onMovieClick: (Int) -> Unit,
    onTvShowClick: (Int) -> Unit,
    onFindClick: (MediaTab) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WishlistViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(MediaTab.Movies) }

    Column(
        modifier = modifier
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
            )
            .fillMaxSize()
    ) {
        MidrowScreenHeader(
            modifier = Modifier.padding(top = screenTopPadding()),
            titleResourceId = R.string.wishlist,
            gap = 18.dp,
            mediaSwitch = {
                MidrowMediaSwitch(selected = tab, onSelect = { side -> tab = side }, modifier = it)
            }
        )
        MidrowContentOrError(
            modifier = Modifier.weight(1f),
            error = uiState.error,
            onRetry = { viewModel.onEvent(WishlistEvent.Retry) },
            onOfflineModeClick = { viewModel.onEvent(WishlistEvent.ClearError) }
                .takeIf { uiState.hasContent }
        ) {
            MidrowMediaSides(selected = tab) { side ->
                when (side) {
                    MediaTab.Movies -> SavedTitles(
                        titles = uiState.movies.map { it.asSavedTitle() },
                        summary = moviesSummary(uiState.movies),
                        isLoading = uiState.isMoviesLoading,
                        onRefresh = { viewModel.onEvent(WishlistEvent.RefreshMovies) },
                        onClick = onMovieClick
                    ) {
                        NothingSaved(
                            hintResourceId = R.string.wishlist_empty_movie_hint,
                            buttonResourceId = R.string.find_movie,
                            onFindClick = { onFindClick(side) }
                        )
                    }

                    MediaTab.TvShows -> SavedTitles(
                        titles = uiState.tvShows.map { it.asSavedTitle() },
                        summary = pluralStringResource(
                            id = R.plurals.wishlist_tv_shows,
                            count = uiState.tvShows.size,
                            uiState.tvShows.size
                        ),
                        isLoading = uiState.isTvShowsLoading,
                        onRefresh = { viewModel.onEvent(WishlistEvent.RefreshTvShows) },
                        onClick = onTvShowClick
                    ) {
                        NothingSaved(
                            hintResourceId = R.string.wishlist_empty_tv_show_hint,
                            buttonResourceId = R.string.find_tv_show,
                            onFindClick = { onFindClick(side) }
                        )
                    }
                }
            }
        }
    }
}

private class SavedTitle(
    val id: Int,
    val title: String,
    val rating: Double,
    val posterPath: String?,
    val detail: String
)

@Composable
private fun MovieDetails.asSavedTitle() = SavedTitle(
    id = id,
    title = title,
    rating = voteAverage,
    posterPath = posterPath,
    detail = if (runtime == NoMovieRuntimeValue) {
        ""
    } else {
        stringResource(id = R.string.runtime_minutes, runtime)
    }
)

@Composable
private fun TvShowDetails.asSavedTitle() = SavedTitle(
    id = id,
    title = name,
    rating = voteAverage,
    posterPath = posterPath,
    detail = genres.asNames().joinToString()
)

@Composable
private fun moviesSummary(movies: List<MovieDetails>): String {
    val count = pluralStringResource(id = R.plurals.wishlist_movies, movies.size, movies.size)
    val watchTime = watchTime(movies.map(MovieDetails::runtime)) ?: return count
    return stringResource(
        id = if (watchTime.isAtLeast) {
            R.string.wishlist_total_at_least
        } else {
            R.string.wishlist_total
        },
        count,
        watchTime.asText()
    )
}

@Composable
private fun WatchTime.asText() = when {
    hours == 0 -> stringResource(id = R.string.runtime_minutes, minutes)
    minutes == 0 -> stringResource(id = R.string.duration_hours, hours)
    else -> stringResource(id = R.string.duration_hours_minutes, hours, minutes)
}

private enum class Shown { Titles, Skeleton, Nothing }

@Composable
private fun SavedTitles(
    titles: List<SavedTitle>,
    summary: String,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onClick: (Int) -> Unit,
    emptyContent: @Composable () -> Unit
) {
    val posterRatio = gridPosterRatio()
    val isCompact = currentWindowWidth() == WindowWidth.Compact
    val summaryStyle = MidrowTheme.typography.summary.let {
        if (isCompact) it else it.copy(fontSize = 17.sp)
    }
    MidrowSwipeRefresh(isRefreshing = isLoading, onRefresh = onRefresh) {
        val shown = when {
            titles.isNotEmpty() -> Shown.Titles
            isLoading -> Shown.Skeleton
            else -> Shown.Nothing
        }
        Crossfade(targetState = shown, label = "wishlist") {
            when (it) {
                Shown.Titles -> PosterGrid {
                    item(key = "summary", span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = summary,
                            color = MidrowTheme.colors.quietText,
                            style = summaryStyle
                        )
                    }
                    items(items = titles, key = SavedTitle::id) { saved ->
                        MidrowPosterCell(
                            modifier = Modifier.animateItem(),
                            title = saved.title,
                            rating = saved.rating,
                            posterPath = saved.posterPath,
                            detail = saved.detail,
                            onClick = { onClick(saved.id) }
                        )
                    }
                }

                Shown.Skeleton -> PosterGrid {
                    items(SkeletonCount) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(posterRatio)
                                .midrowPlaceholder(
                                    color = MidrowTheme.colors.surface,
                                    shape = MidrowTheme.shapes.art
                                )
                        )
                    }
                }

                Shown.Nothing -> emptyContent()
            }
        }
    }
}

@Composable
private fun PosterGrid(content: LazyGridScope.() -> Unit) {
    val windowWidth = currentWindowWidth()
    LazyVerticalGrid(
        modifier = Modifier.fillMaxSize(),
        columns = GridCells.Fixed(
            when (windowWidth) {
                WindowWidth.Compact -> 2
                WindowWidth.Medium -> 3
                WindowWidth.Expanded -> 5
            }
        ),
        contentPadding = screenContentPadding(top = 18.dp, horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(
            when (windowWidth) {
                WindowWidth.Compact -> 14.dp
                WindowWidth.Medium -> 11.dp
                WindowWidth.Expanded -> 21.dp
            }
        ),
        verticalArrangement = Arrangement.spacedBy(
            if (windowWidth == WindowWidth.Compact) 20.dp else 24.dp
        ),
        content = content
    )
}

@Composable
private fun NothingSaved(
    @StringRes hintResourceId: Int,
    @StringRes buttonResourceId: Int,
    onFindClick: () -> Unit
) {
    MidrowMessageView(
        modifier = Modifier.fillMaxSize(),
        sceneResourceId = R.drawable.scene_wishlist_empty,
        title = stringResource(id = R.string.wishlist_empty),
        body = stringResource(id = hintResourceId)
    ) {
        MidrowButton(
            modifier = Modifier.fillMaxWidth(),
            textResourceId = buttonResourceId,
            onClick = onFindClick
        )
    }
}

private const val SkeletonCount = 6
