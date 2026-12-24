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

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.lscythe.samples.midrow.core.ui.common.MediaTab
import dev.lscythe.samples.midrow.feature.search.navigation.SearchDestination
import dev.lscythe.samples.midrow.navigation.TopLevelDestination
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Composable
fun rememberMidrowAppState(
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
    navController: NavHostController = rememberNavController()
): MidrowAppState {
    val topLevelDestination = rememberSaveable { mutableStateOf(TopLevelDestination.Home) }
    return remember(snackbarHostState, coroutineScope, navController, topLevelDestination) {
        MidrowAppState(
            snackbarHostState = snackbarHostState,
            coroutineScope = coroutineScope,
            navController = navController,
            topLevelDestination = topLevelDestination
        )
    }
}

@Stable
class MidrowAppState(
    val snackbarHostState: SnackbarHostState,
    coroutineScope: CoroutineScope,
    val navController: NavHostController,
    topLevelDestination: MutableState<TopLevelDestination>
) {
    private val snackbarMessages = MutableStateFlow<List<String>>(emptyList())

    init {
        coroutineScope.launch {
            snackbarMessages.collect { messages ->
                if (messages.isNotEmpty()) {
                    val message = messages.first()
                    snackbarHostState.showSnackbar(message = message)
                    snackbarMessages.update { messageList ->
                        messageList.filterNot { it == message }
                    }
                }
            }
        }
    }

    private var lastTopLevelDestination by topLevelDestination

    val currentRoute: String?
        @Composable get() = navController.currentBackStackEntryAsState().value?.destination?.route

    /** The tab on screen, or the tab that the current screen was opened from. */
    val currentTopLevelDestination: TopLevelDestination
        @Composable get() {
            TopLevelDestination.entries.firstOrNull { it.route == currentRoute }
                ?.let { lastTopLevelDestination = it }
            return lastTopLevelDestination
        }

    fun navigate(route: String) = navController.navigate(route)

    fun navigate(destination: TopLevelDestination) = with(navController) {
        if (destination == lastTopLevelDestination) {
            popBackStack(route = destination.route, inclusive = false)
            return@with
        }
        navigate(destination.route) {
            popUpTo(graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateToSearch(tab: MediaTab) {
        navigate(TopLevelDestination.Search)
        navController.getBackStackEntry(SearchDestination.route)
            .savedStateHandle[SearchDestination.tabKey] = tab
    }

    fun onBackClick() = navController.popBackStack()

    fun showMessage(message: String) = snackbarMessages.update { it + message }
}
