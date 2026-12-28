/*
 * Copyright 2021 The Android Open Source Project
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

package dev.lscythe.samples.galepod.ui

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Player : Screen("player?$ARG_EPISODE_URI={$ARG_EPISODE_URI}") {
        const val BASE_ROUTE = "player"
        fun createRoute(episodeUri: String? = null): String = if (episodeUri.isNullOrBlank()) {
            BASE_ROUTE
        } else {
            "$BASE_ROUTE?$ARG_EPISODE_URI=${Uri.encode(episodeUri)}"
        }
    }

    data object PodcastDetails : Screen("podcast/{$ARG_PODCAST_URI}") {
        fun createRoute(podcastUri: String) = "podcast/$podcastUri"
    }

    companion object {
        const val ARG_PODCAST_URI = "podcastUri"
        const val ARG_EPISODE_URI = "episodeUri"
    }
}

@Composable
fun rememberGalepodAppState(navController: NavHostController = rememberNavController()): GalepodAppState = remember(navController) {
    GalepodAppState(navController)
}

class GalepodAppState(val navController: NavHostController) {

    fun navigateToPlayer(episodeUri: String? = null, from: NavBackStackEntry? = null) {
        if (from != null && !from.lifecycleIsResumed()) return
        navController.navigate(Screen.Player.createRoute(episodeUri)) {
            launchSingleTop = true
        }
    }

    fun navigateToPodcastDetails(podcastUri: String, from: NavBackStackEntry) {
        if (from.lifecycleIsResumed()) {
            val encodedUri = Uri.encode(podcastUri)
            navController.navigate(Screen.PodcastDetails.createRoute(encodedUri))
        }
    }

    fun navigateBack() {
        navController.popBackStack()
    }
}

private fun NavBackStackEntry.lifecycleIsResumed() = this.lifecycle.currentState == Lifecycle.State.RESUMED
