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

package dev.lscythe.samples.midrow.feature.search.navigation

import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.lscythe.samples.midrow.core.model.MediaType
import dev.lscythe.samples.midrow.core.navigation.MidrowNavigationDestination
import dev.lscythe.samples.midrow.core.ui.common.MediaTab
import dev.lscythe.samples.midrow.feature.search.SearchRoute

object SearchDestination : MidrowNavigationDestination {
    override val route = "search_route"
    override val destination = "search_destination"

    /** The selected side, kept in the entry's saved state so that another screen can set it. */
    const val tabKey = "tab"
}

fun NavGraphBuilder.searchGraph(
    onNavigateToListDestination: (MediaType.Common, MediaTab) -> Unit,
    onNavigateToDetailsDestination: (MediaType.Details) -> Unit,
    modifier: Modifier = Modifier
) = composable(route = SearchDestination.route) { entry ->
    val tab by entry.savedStateHandle
        .getStateFlow(SearchDestination.tabKey, MediaTab.Movies)
        .collectAsStateWithLifecycle()
    SearchRoute(
        modifier = modifier,
        tab = tab,
        onTabSelect = { entry.savedStateHandle[SearchDestination.tabKey] = it },
        onSeeAllClick = onNavigateToListDestination,
        onMovieClick = { onNavigateToDetailsDestination(MediaType.Details.Movie(it)) },
        onTvShowClick = { onNavigateToDetailsDestination(MediaType.Details.TvShow(it)) }
    )
}
