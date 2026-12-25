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

package dev.lscythe.samples.midrow.feature.list.navigation

import androidx.compose.ui.Modifier
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import dev.lscythe.samples.midrow.core.model.MediaType
import dev.lscythe.samples.midrow.core.navigation.MidrowNavigationDestination
import dev.lscythe.samples.midrow.core.ui.WithoutBottomBar
import dev.lscythe.samples.midrow.core.ui.common.MediaTab
import dev.lscythe.samples.midrow.feature.list.ListRoute

object ListDestination : MidrowNavigationDestination {
    override val route = "list_route"
    override val destination = "list_destination"

    const val mediaTypeArgument = "mediaType"
    const val tabArgument = "tab"
    val routeWithArguments = "$route/{$mediaTypeArgument}/{$tabArgument}"

    fun createNavigationRoute(mediaType: MediaType.Common, tab: MediaTab) =
        "$route/${mediaType.mediaType}/${tab.name}"

    fun fromSavedStateHandle(savedStateHandle: SavedStateHandle) = MediaType.Common[
        checkNotNull(savedStateHandle[mediaTypeArgument]) { MediaTypeNullMessage }
    ]

    internal fun initialTab(savedStateHandle: SavedStateHandle) =
        MediaTab.valueOf(checkNotNull(savedStateHandle[tabArgument]) { TabNullMessage })
}

fun NavGraphBuilder.listGraph(
    onBackButtonClick: () -> Unit,
    onNavigateToDetailsDestination: (MediaType.Details) -> Unit,
    modifier: Modifier = Modifier
) = composable(
    route = ListDestination.routeWithArguments,
    arguments = listOf(
        navArgument(ListDestination.mediaTypeArgument) { type = NavType.StringType },
        navArgument(ListDestination.tabArgument) { type = NavType.StringType }
    )
) {
    WithoutBottomBar {
        ListRoute(
            modifier = modifier,
            onBackButtonClick = onBackButtonClick,
            onMovieClick = { onNavigateToDetailsDestination(MediaType.Details.Movie(it)) },
            onTvShowClick = { onNavigateToDetailsDestination(MediaType.Details.TvShow(it)) }
        )
    }
}

private const val MediaTypeNullMessage = "Media type is null."
private const val TabNullMessage = "Tab is null."
