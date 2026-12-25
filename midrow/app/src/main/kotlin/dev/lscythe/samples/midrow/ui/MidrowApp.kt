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

package dev.lscythe.samples.midrow.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import dev.lscythe.samples.midrow.core.designsystem.component.LocalSnackbarHostState
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowSnackbarHost
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme
import dev.lscythe.samples.midrow.core.ui.LocalBottomBarInsets
import dev.lscythe.samples.midrow.core.ui.WindowWidth
import dev.lscythe.samples.midrow.core.ui.currentWindowWidth
import dev.lscythe.samples.midrow.feature.details.navigation.DetailsDestination
import dev.lscythe.samples.midrow.navigation.MidrowNavHost
import dev.lscythe.samples.midrow.ui.component.MidrowBottomBar
import dev.lscythe.samples.midrow.ui.component.MidrowSideRail

@Suppress("ModifierMissing")
@Composable
fun MidrowApp(appState: MidrowAppState = rememberMidrowAppState()) {
    MidrowTheme {
        CompositionLocalProvider(
            LocalSnackbarHostState provides appState.snackbarHostState
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MidrowTheme.colors.ground,
                contentColor = MidrowTheme.colors.text
            ) {
                Box {
                    MidrowPages(appState = appState)
                }
            }
        }
    }
}

@Composable
private fun BoxScope.MidrowPages(appState: MidrowAppState) {
    val currentRoute = appState.currentRoute
    val currentTab = appState.currentTopLevelDestination
    val isCompact by rememberUpdatedState(currentWindowWidth() == WindowWidth.Compact)
    val isDetails = currentRoute == DetailsDestination.routeWithArguments
    val hasBottomBar = isCompact && currentRoute == currentTab.route

    var railWidth by rememberSaveable { mutableIntStateOf(0) }
    var barHeight by rememberSaveable { mutableIntStateOf(0) }
    val railInsets = remember {
        NavigationInsets(start = { if (isCompact) 0 else railWidth }, bottom = { 0 })
    }
    val barInsets = remember {
        NavigationInsets(start = { 0 }, bottom = { if (isCompact) barHeight else 0 })
    }

    // The rail and the bar come first in the layout, so the pages know their size at once.
    AnimatedVisibility(
        modifier = Modifier.align(Alignment.CenterStart).zIndex(1f),
        visible = !isCompact && !isDetails,
        enter = fadeIn() + expandHorizontally(expandFrom = Alignment.End),
        exit = shrinkHorizontally(shrinkTowards = Alignment.End) + fadeOut()
    ) {
        MidrowSideRail(
            modifier = Modifier
                .onSizeChanged { railWidth = it.width }
                .padding(end = 8.dp),
            currentDestination = currentTab,
            onDestinationClick = appState::navigate
        )
    }
    AnimatedVisibility(
        modifier = Modifier.align(Alignment.BottomCenter).zIndex(1f),
        visible = hasBottomBar,
        enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
        exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut()
    ) {
        MidrowBottomBar(
            modifier = Modifier.onSizeChanged { barHeight = it.height },
            currentDestination = currentTab,
            onDestinationClick = appState::navigate
        )
    }
    CompositionLocalProvider(LocalBottomBarInsets provides barInsets) {
        MidrowNavHost(
            modifier = Modifier.fillMaxSize(),
            navController = appState.navController,
            onNavigate = appState::navigate,
            onNavigateToSearch = appState::navigateToSearch,
            onBackClick = { appState.onBackClick() },
            onShowMessage = appState::showMessage,
            railInsets = railInsets
        )
    }
    // Details draws its own, above the wishlist button.
    if (!isDetails) {
        MidrowSnackbarHost(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(if (hasBottomBar) barInsets else railInsets)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(bottom = 12.dp),
            snackbarHostState = appState.snackbarHostState
        )
    }
}
