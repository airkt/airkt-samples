/*
 * Copyright 2020-2025 The Android Open Source Project
 * Modified by AirKt for Galepod, 2026.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

@file:OptIn(ExperimentalSharedTransitionApi::class)

package dev.lscythe.samples.galepod.ui

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.window.layout.DisplayFeature
import dev.lscythe.samples.galepod.ui.home.MainScreen
import dev.lscythe.samples.galepod.ui.player.PlayerScreen

@Composable
@OptIn(ExperimentalSharedTransitionApi::class)
fun GalepodApp(
    displayFeatures: List<DisplayFeature>,
    openPlayerSignal: Int = 0,
    onPlayerSignalHandled: () -> Unit = {},
    appState: GalepodAppState = rememberGalepodAppState(),
) {
    val adaptiveInfo = currentWindowAdaptiveInfo()

    LaunchedEffect(openPlayerSignal) {
        if (openPlayerSignal > 0) {
            appState.navigateToPlayer(episodeUri = null)
            onPlayerSignalHandled()
        }
    }

    SharedTransitionLayout {
        CompositionLocalProvider(
            LocalSharedTransitionScope provides this,
        ) {
            NavHost(
                navController = appState.navController,
                startDestination = Screen.Home.route,
                enterTransition = { fadeIn(animationSpec = tween(220)) },
                exitTransition = { fadeOut(animationSpec = tween(180)) },
                popEnterTransition = { fadeIn(animationSpec = tween(200)) },
                popExitTransition = { fadeOut(animationSpec = tween(180)) },
            ) {
                composable(Screen.Home.route) { backStackEntry ->
                    CompositionLocalProvider(
                        LocalAnimatedVisibilityScope provides this,
                    ) {
                        MainScreen(
                            windowSizeClass = adaptiveInfo.windowSizeClass,
                            navigateToPlayer = { episodeUri ->
                                appState.navigateToPlayer(episodeUri, backStackEntry)
                            },
                        )
                    }
                }
                composable(
                    route = Screen.Player.route,
                    arguments = listOf(
                        navArgument(Screen.ARG_EPISODE_URI) {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                    ),
                ) {
                    CompositionLocalProvider(
                        LocalAnimatedVisibilityScope provides this,
                    ) {
                        PlayerScreen(
                            windowSizeClass = adaptiveInfo.windowSizeClass,
                            displayFeatures = displayFeatures,
                            onBackPress = appState::navigateBack,
                        )
                    }
                }
            }
        }
    }
}

val LocalAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }
