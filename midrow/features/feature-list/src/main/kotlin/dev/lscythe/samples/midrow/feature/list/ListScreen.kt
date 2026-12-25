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

package dev.lscythe.samples.midrow.feature.list

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme
import dev.lscythe.samples.midrow.core.model.MediaType
import dev.lscythe.samples.midrow.core.model.Movie
import dev.lscythe.samples.midrow.core.model.TvShow
import dev.lscythe.samples.midrow.core.ui.MidrowMediaSides
import dev.lscythe.samples.midrow.core.ui.MidrowMediaSwitch
import dev.lscythe.samples.midrow.core.ui.MidrowPagedList
import dev.lscythe.samples.midrow.core.ui.MidrowScreenHeader
import dev.lscythe.samples.midrow.core.ui.asMediaItem
import dev.lscythe.samples.midrow.core.ui.common.MediaTab
import dev.lscythe.samples.midrow.core.ui.screenTopPadding
import dev.lscythe.samples.midrow.feature.list.util.asTitleResourceId

@Composable
internal fun ListRoute(
    onBackButtonClick: () -> Unit,
    onMovieClick: (Int) -> Unit,
    onTvShowClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val movies = uiState.movies.collectAsLazyPagingItems()
    val tvShows = uiState.tvShows.collectAsLazyPagingItems()
    ListScreen(
        modifier = modifier,
        uiState = uiState,
        movies = movies,
        tvShows = tvShows,
        onBackButtonClick = onBackButtonClick,
        onMovieClick = onMovieClick,
        onTvShowClick = onTvShowClick
    )
}

@Composable
private fun ListScreen(
    uiState: ListUiState,
    movies: LazyPagingItems<Movie>,
    tvShows: LazyPagingItems<TvShow>,
    onBackButtonClick: () -> Unit,
    onMovieClick: (Int) -> Unit,
    onTvShowClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var tab by rememberSaveable { mutableStateOf(uiState.initialTab) }
    Column(
        modifier = modifier
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
            )
            .fillMaxSize()
    ) {
        val mediaSwitch: @Composable (Modifier) -> Unit = {
            MidrowMediaSwitch(selected = tab, onSelect = { side -> tab = side }, modifier = it)
        }
        MidrowScreenHeader(
            modifier = Modifier.padding(top = screenTopPadding()),
            gap = 22.dp,
            titleResourceId = uiState.mediaType.asTitleResourceId(tab),
            style = MidrowTheme.typography.screenTitle,
            onBackClick = onBackButtonClick,
            mediaSwitch = mediaSwitch.takeIf { uiState.mediaType != MediaType.Common.Upcoming }
        )
        MidrowMediaSides(selected = tab, modifier = Modifier.weight(1f)) { side ->
            when (side) {
                MediaTab.Movies -> MidrowPagedList(
                    items = movies,
                    asMediaItem = Movie::asMediaItem,
                    onClick = onMovieClick
                )

                MediaTab.TvShows -> MidrowPagedList(
                    items = tvShows,
                    asMediaItem = TvShow::asMediaItem,
                    onClick = onTvShowClick
                )
            }
        }
    }
}
