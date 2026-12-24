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

package dev.lscythe.samples.midrow.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import dev.lscythe.samples.midrow.R
import dev.lscythe.samples.midrow.core.model.MediaType
import dev.lscythe.samples.midrow.core.ui.common.MediaTab
import dev.lscythe.samples.midrow.feature.details.navigation.DetailsDestination
import dev.lscythe.samples.midrow.feature.details.navigation.detailsGraph
import dev.lscythe.samples.midrow.feature.home.navigation.homeGraph
import dev.lscythe.samples.midrow.feature.list.navigation.ListDestination
import dev.lscythe.samples.midrow.feature.list.navigation.listGraph
import dev.lscythe.samples.midrow.feature.search.navigation.searchGraph
import dev.lscythe.samples.midrow.feature.settings.navigation.LicencesDestination
import dev.lscythe.samples.midrow.feature.settings.navigation.licencesGraph
import dev.lscythe.samples.midrow.feature.settings.navigation.settingsGraph
import dev.lscythe.samples.midrow.feature.wishlist.navigation.wishlistGraph

@Composable
fun MidrowNavHost(
    navController: NavHostController,
    onNavigate: (String) -> Unit,
    onNavigateToSearch: (MediaTab) -> Unit,
    onBackClick: () -> Unit,
    onShowMessage: (String) -> Unit,
    tabInsets: WindowInsets,
    subpageInsets: WindowInsets,
    modifier: Modifier = Modifier
) {
    val tabModifier = Modifier.windowInsetsPadding(tabInsets)
    val subpageModifier = Modifier.windowInsetsPadding(subpageInsets)
    val onNavigateToDetails = { mediaType: MediaType.Details ->
        onNavigate(DetailsDestination.createNavigationRoute(mediaType))
    }
    val onNavigateToList = { mediaType: MediaType.Common, tab: MediaTab ->
        onNavigate(ListDestination.createNavigationRoute(mediaType, tab))
    }
    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = TopLevelDestination.Home.route,
        enterTransition = { if (isBetweenTabs) TabEnter else slideIn(from = 1) },
        exitTransition = { if (isBetweenTabs) TabExit else slideOut(to = -1) },
        popEnterTransition = { if (isBetweenTabs) TabEnter else slideIn(from = -1) },
        popExitTransition = { if (isBetweenTabs) TabExit else slideOut(to = 1) }
    ) {
        homeGraph(
            modifier = tabModifier,
            onNavigateToListDestination = onNavigateToList,
            onNavigateToDetailsDestination = onNavigateToDetails
        )
        searchGraph(
            modifier = tabModifier,
            onNavigateToListDestination = onNavigateToList,
            onNavigateToDetailsDestination = onNavigateToDetails
        )
        wishlistGraph(
            modifier = tabModifier,
            onNavigateToDetailsDestination = onNavigateToDetails,
            onNavigateToSearchDestination = onNavigateToSearch
        )
        settingsGraph(
            modifier = tabModifier,
            onNavigateToLicencesDestination = { onNavigate(LicencesDestination.route) },
            onShowMessage = onShowMessage
        )
        licencesGraph(
            modifier = subpageModifier,
            librariesResourceId = R.raw.aboutlibraries,
            onBackButtonClick = onBackClick
        )
        listGraph(
            modifier = subpageModifier,
            onBackButtonClick = onBackClick,
            onNavigateToDetailsDestination = onNavigateToDetails
        )
        detailsGraph(
            onBackButtonClick = onBackClick,
            onShowMessage = onShowMessage
        )
    }
}

private val AnimatedContentTransitionScope<NavBackStackEntry>.isBetweenTabs: Boolean
    get() = initialState.isTab && targetState.isTab

private val NavBackStackEntry.isTab: Boolean
    get() = TopLevelDestination.entries.any { it.route == destination.route }

private fun slideIn(from: Int): EnterTransition =
    slideInHorizontally(tween(SlideMillis)) { from * it / SlideFraction } +
        fadeIn(tween(SlideMillis))

private fun slideOut(to: Int): ExitTransition =
    slideOutHorizontally(tween(SlideMillis)) { to * it / SlideFraction } +
        fadeOut(tween(SlideMillis / 2))

private const val SlideMillis = 300
private const val SlideFraction = 6
private const val TabExitMillis = 90
private const val TabEnterMillis = 210
private val TabEnter = fadeIn(tween(TabEnterMillis, delayMillis = TabExitMillis)) +
    scaleIn(tween(TabEnterMillis, delayMillis = TabExitMillis), initialScale = 0.97f)
private val TabExit = fadeOut(tween(TabExitMillis))
