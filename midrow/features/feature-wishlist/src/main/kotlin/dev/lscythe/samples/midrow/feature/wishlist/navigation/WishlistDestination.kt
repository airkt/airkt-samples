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

package dev.lscythe.samples.midrow.feature.wishlist.navigation

import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.lscythe.samples.midrow.core.model.MediaType
import dev.lscythe.samples.midrow.core.navigation.MidrowNavigationDestination
import dev.lscythe.samples.midrow.core.ui.common.MediaTab
import dev.lscythe.samples.midrow.feature.wishlist.WishlistRoute

object WishlistDestination : MidrowNavigationDestination {
    override val route = "wishlist_route"
    override val destination = "wishlist_destination"
}

fun NavGraphBuilder.wishlistGraph(
    onNavigateToDetailsDestination: (MediaType.Details) -> Unit,
    onNavigateToSearchDestination: (MediaTab) -> Unit,
    modifier: Modifier = Modifier
) = composable(route = WishlistDestination.route) {
    WishlistRoute(
        modifier = modifier,
        onFindClick = onNavigateToSearchDestination,
        onMovieClick = { onNavigateToDetailsDestination(MediaType.Details.Movie(it)) },
        onTvShowClick = { onNavigateToDetailsDestination(MediaType.Details.TvShow(it)) }
    )
}
