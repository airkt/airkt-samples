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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.midrow.core.designsystem.component.LocalSnackbarHostState
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowSnackbarHost
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme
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
            val currentRoute = appState.currentRoute
            val currentTab = appState.currentTopLevelDestination
            val isCompact = currentWindowWidth() == WindowWidth.Compact
            val isDetails = currentRoute == DetailsDestination.routeWithArguments
            val hasBottomBar = isCompact && currentRoute == currentTab.route
            val hasSideRail = !isCompact && !isDetails

            Scaffold(
                containerColor = MidrowTheme.colors.ground,
                contentColor = MidrowTheme.colors.text,
                bottomBar = {
                    AnimatedVisibility(
                        visible = hasBottomBar,
                        enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                        exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut()
                    ) {
                        MidrowBottomBar(
                            currentDestination = currentTab,
                            onDestinationClick = appState::navigate
                        )
                    }
                },
                snackbarHost = {
                    // Details draws its own, above the wishlist button.
                    if (!isDetails) {
                        MidrowSnackbarHost(
                            modifier = Modifier.windowInsetsPadding(
                                if (hasBottomBar) {
                                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
                                } else {
                                    WindowInsets.safeDrawing
                                }
                            ),
                            snackbarHostState = appState.snackbarHostState
                        )
                    }
                },
                contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp)
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .padding(paddingValues = innerPadding)
                        .consumeWindowInsets(paddingValues = innerPadding)
                ) {
                    AnimatedVisibility(
                        visible = hasSideRail,
                        enter = fadeIn() + expandHorizontally(expandFrom = Alignment.End),
                        exit = shrinkHorizontally(shrinkTowards = Alignment.End) + fadeOut()
                    ) {
                        MidrowSideRail(
                            currentDestination = currentTab,
                            onDestinationClick = appState::navigate
                        )
                    }
                    MidrowNavHost(
                        modifier = Modifier
                            .weight(1f)
                            .consumeWindowInsets(
                                if (hasSideRail) {
                                    WindowInsets.safeDrawing.only(WindowInsetsSides.Start)
                                } else {
                                    WindowInsets(0.dp, 0.dp, 0.dp, 0.dp)
                                }
                            ),
                        navController = appState.navController,
                        onNavigate = appState::navigate,
                        onNavigateToSearch = appState::navigateToSearch,
                        onBackClick = { appState.onBackClick() },
                        onShowMessage = appState::showMessage
                    )
                }
            }
        }
    }
}
