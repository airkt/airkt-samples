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

package dev.lscythe.samples.galepod.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarColors
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.Posture
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.allVerticalHingeBounds
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.HingePolicy
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.SupportingPaneScaffold
import androidx.compose.material3.adaptive.layout.SupportingPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.material3.adaptive.navigation.rememberSupportingPaneScaffoldNavigator
import androidx.compose.material3.adaptive.occludingVerticalHingeBounds
import androidx.compose.material3.adaptive.separatingVerticalHingeBounds
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.core.domain.testing.PreviewCategories
import dev.lscythe.samples.galepod.core.domain.testing.PreviewPodcastEpisodes
import dev.lscythe.samples.galepod.core.domain.testing.PreviewPodcasts
import dev.lscythe.samples.galepod.core.model.EpisodeInfo
import dev.lscythe.samples.galepod.core.model.FilterableCategoriesModel
import dev.lscythe.samples.galepod.core.model.LibraryInfo
import dev.lscythe.samples.galepod.core.model.PodcastCategoryFilterResult
import dev.lscythe.samples.galepod.core.model.PodcastInfo
import dev.lscythe.samples.galepod.core.model.PodcastToEpisodeInfo
import dev.lscythe.samples.galepod.core.player.EpisodePlayerState
import dev.lscythe.samples.galepod.core.player.model.PlayerEpisode
import dev.lscythe.samples.galepod.designsystem.component.PodcastImage
import dev.lscythe.samples.galepod.player.EpisodeProgress
import dev.lscythe.samples.galepod.ui.home.discover.discoverItems
import dev.lscythe.samples.galepod.ui.home.library.libraryItems
import dev.lscythe.samples.galepod.ui.podcast.PodcastDetailsScreen
import dev.lscythe.samples.galepod.ui.podcast.PodcastDetailsViewModel
import dev.lscythe.samples.galepod.ui.shared.AppSettingsBottomSheet
import dev.lscythe.samples.galepod.ui.shared.MiniPlayerBar
import dev.lscythe.samples.galepod.ui.shared.QueueBottomSheet
import dev.lscythe.samples.galepod.ui.theme.GalepodTheme
import dev.lscythe.samples.galepod.ui.tooling.DevicePreviews
import dev.lscythe.samples.galepod.util.ToggleFollowPodcastIconButton
import dev.lscythe.samples.galepod.util.fullWidthItem
import dev.lscythe.samples.galepod.util.isCompact
import dev.lscythe.samples.galepod.util.quantityStringResource
import dev.lscythe.samples.galepod.util.radialGradientScrim
import java.time.Duration
import java.time.LocalDateTime
import java.time.OffsetDateTime
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private val CardScrimGradient = Brush.verticalGradient(
    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)),
)

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
private fun <T> ThreePaneScaffoldNavigator<T>.isMainPaneHidden(): Boolean =
    scaffoldValue[SupportingPaneScaffoldRole.Main] == PaneAdaptedValue.Hidden

fun calculateScaffoldDirective(
    windowAdaptiveInfo: WindowAdaptiveInfo,
    verticalHingePolicy: HingePolicy = HingePolicy.AvoidSeparating,
): PaneScaffoldDirective {
    val maxHorizontalPartitions: Int
    val verticalSpacerSize: Dp
    if (windowAdaptiveInfo.windowSizeClass.isCompact) {
        maxHorizontalPartitions = 1
        verticalSpacerSize = 0.dp
    } else if (windowAdaptiveInfo.windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)) {
        maxHorizontalPartitions = 2
        verticalSpacerSize = 24.dp
    } else {
        maxHorizontalPartitions = 1
        verticalSpacerSize = 0.dp
    }

    val maxVerticalPartitions: Int
    val horizontalSpacerSize: Dp
    if (windowAdaptiveInfo.windowPosture.isTabletop) {
        maxVerticalPartitions = 2
        horizontalSpacerSize = 24.dp
    } else {
        maxVerticalPartitions = 1
        horizontalSpacerSize = 0.dp
    }

    return PaneScaffoldDirective(
        maxHorizontalPartitions,
        verticalSpacerSize,
        maxVerticalPartitions,
        horizontalSpacerSize,
        360.dp,
        getExcludedVerticalBounds(windowAdaptiveInfo.windowPosture, verticalHingePolicy),
    )
}

private fun getExcludedVerticalBounds(posture: Posture, hingePolicy: HingePolicy): List<Rect> = when (hingePolicy) {
    HingePolicy.AvoidSeparating -> posture.separatingVerticalHingeBounds
    HingePolicy.AvoidOccluding -> posture.occludingVerticalHingeBounds
    HingePolicy.AlwaysAvoid -> posture.allVerticalHingeBounds
    else -> emptyList()
}

@Composable
fun MainScreen(windowSizeClass: WindowSizeClass, navigateToPlayer: (String?) -> Unit, viewModel: HomeViewModel = hiltViewModel()) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    Box {
        HomeScreenReady(
            uiState = uiState,
            windowSizeClass = windowSizeClass,
            navigateToPlayer = navigateToPlayer,
            onHomeAction = viewModel::onHomeAction,
        )

        if (uiState.errorMessage != null) {
            HomeScreenError(onRetry = viewModel::refresh)
        }
    }
}

@Composable
private fun HomeScreenError(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Surface(modifier = modifier) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize(),
        ) {
            Text(
                text = stringResource(id = R.string.an_error_has_occurred),
                modifier = Modifier.padding(16.dp),
            )
            Button(onClick = onRetry) {
                Text(text = stringResource(id = R.string.retry_label))
            }
        }
    }
}

@Preview
@Composable
fun HomeScreenErrorPreview() {
    GalepodTheme {
        HomeScreenError(onRetry = {})
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun HomeScreenReady(
    uiState: HomeScreenUiState,
    windowSizeClass: WindowSizeClass,
    navigateToPlayer: (String?) -> Unit,
    onHomeAction: (HomeAction) -> Unit,
) {
    val navigator = rememberSupportingPaneScaffoldNavigator<String>(
        scaffoldDirective = calculateScaffoldDirective(currentWindowAdaptiveInfo()),
    )
    val scope = rememberCoroutineScope()
    val isMainPaneHidden = navigator.isMainPaneHidden()

    BackHandler(enabled = navigator.canNavigateBack()) {
        scope.launch {
            navigator.navigateBack()
        }
    }

    Surface {
        SupportingPaneScaffold(
            value = navigator.scaffoldValue,
            directive = navigator.scaffoldDirective,
            mainPane = {
                HomeScreen(
                    isHomeAppBarExpanded = windowSizeClass.isCompact,
                    isLoading = uiState.isLoading,
                    refreshErrorMessage = uiState.refreshErrorMessage,
                    searchQuery = uiState.searchQuery,
                    searchResults = uiState.searchResults,
                    featuredPodcasts = uiState.featuredPodcasts,
                    homeCategories = uiState.homeCategories,
                    selectedHomeCategory = uiState.selectedHomeCategory,
                    filterableCategoriesModel = uiState.filterableCategoriesModel,
                    podcastCategoryFilterResult = uiState.podcastCategoryFilterResult,
                    library = uiState.library,
                    playerState = uiState.playerState,
                    episodeProgress = uiState.episodeProgress,
                    enableMiniPlayerSharedTransition = !isMainPaneHidden,
                    onHomeAction = onHomeAction,
                    navigateToPodcastDetails = {
                        scope.launch {
                            navigator.navigateTo(SupportingPaneScaffoldRole.Supporting, it.uri)
                        }
                    },
                    navigateToPlayer = navigateToPlayer,
                    modifier = Modifier.fillMaxSize(),
                )
            },
            supportingPane = {
                val podcastUri = navigator.currentDestination?.contentKey
                if (!podcastUri.isNullOrEmpty()) {
                    val podcastDetailsViewModel =
                        hiltViewModel<PodcastDetailsViewModel, PodcastDetailsViewModel.Factory>(
                            key = podcastUri,
                        ) {
                            it.create(podcastUri)
                        }
                    PodcastDetailsScreen(
                        viewModel = podcastDetailsViewModel,
                        navigateToPlayer = navigateToPlayer,
                        navigateBack = {
                            if (navigator.canNavigateBack()) {
                                scope.launch {
                                    navigator.navigateBack()
                                }
                            }
                        },
                        showBackButton = isMainPaneHidden,
                        showMiniPlayer = isMainPaneHidden,
                    )
                }
            },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeAppBar(
    isExpanded: Boolean,
    searchQuery: String,
    searchResults: SearchResults,
    currentEpisodeUri: String?,
    isPlaying: Boolean,
    isBuffering: Boolean,
    onSearchQueryChanged: (String) -> Unit,
    onSettingsClick: () -> Unit,
    onPodcastSelected: (PodcastInfo) -> Unit,
    onEpisodeSelected: (PodcastToEpisodeInfo) -> Unit,
    onEpisodePlayClick: (PlayerEpisode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val textFieldState = rememberTextFieldState()
    val searchBarState = rememberSearchBarState()
    val scope = rememberCoroutineScope()
    val isSearchExpanded = searchBarState.currentValue == SearchBarValue.Expanded

    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }
            .distinctUntilChanged()
            .collect { query ->
                onSearchQueryChanged(query)
            }
    }

    val inputField: @Composable () -> Unit = {
        SearchBarDefaults.InputField(
            textFieldState = textFieldState,
            searchBarState = searchBarState,
            onSearch = { onSearchQueryChanged(textFieldState.text.toString()) },
            enabled = true,
            placeholder = {
                Text(stringResource(id = R.string.search_for_a_podcast))
            },
            leadingIcon = {
                if (isSearchExpanded) {
                    IconButton(
                        onClick = {
                            textFieldState.clearText()
                            onSearchQueryChanged("")
                            scope.launch { searchBarState.animateToCollapsed() }
                        },
                    ) {
                        Icon(
                            painterResource(id = R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                } else {
                    Icon(
                        painterResource(id = R.drawable.ic_search),
                        contentDescription = stringResource(R.string.cd_search),
                    )
                }
            },
            trailingIcon = {
                if (isSearchExpanded && textFieldState.text.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            textFieldState.clearText()
                            onSearchQueryChanged("")
                        },
                    ) {
                        Icon(
                            painterResource(id = R.drawable.ic_close),
                            contentDescription = stringResource(R.string.cd_clear_search),
                        )
                    }
                } else if (!isSearchExpanded) {
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            painterResource(id = R.drawable.ic_settings),
                            contentDescription = stringResource(R.string.cd_settings),
                        )
                    }
                }
            },
            interactionSource = null,
            modifier = if (isExpanded) Modifier.fillMaxWidth() else Modifier,
        )
    }

    Row(
        horizontalArrangement = Arrangement.End,
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        SearchBar(
            state = searchBarState,
            inputField = inputField,
        )
    }

    ExpandedFullScreenSearchBar(
        state = searchBarState,
        inputField = inputField,
    ) {
        SearchResultsContent(
            query = searchQuery,
            results = searchResults,
            currentEpisodeUri = currentEpisodeUri,
            isPlaying = isPlaying,
            isBuffering = isBuffering,
            onPodcastClick = { podcast ->
                textFieldState.clearText()
                onSearchQueryChanged("")
                scope.launch { searchBarState.animateToCollapsed() }
                onPodcastSelected(podcast)
            },
            onEpisodeClick = { item ->
                textFieldState.clearText()
                onSearchQueryChanged("")
                scope.launch { searchBarState.animateToCollapsed() }
                onEpisodeSelected(item)
            },
            onEpisodePlayClick = onEpisodePlayClick,
        )
    }
}

@Composable
private fun SearchResultsContent(
    query: String,
    results: SearchResults,
    currentEpisodeUri: String?,
    isPlaying: Boolean,
    isBuffering: Boolean,
    onPodcastClick: (PodcastInfo) -> Unit,
    onEpisodeClick: (PodcastToEpisodeInfo) -> Unit,
    onEpisodePlayClick: (PlayerEpisode) -> Unit,
) {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_search),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(40.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.search_empty_prompt),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    if (results.podcasts.isEmpty() && results.episodes.isEmpty()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
        ) {
            Text(
                text = stringResource(R.string.search_no_results, trimmed),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(vertical = 8.dp),
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        if (results.podcasts.isNotEmpty()) {
            item(key = "header_podcasts", contentType = "search_header") {
                Text(
                    text = stringResource(R.string.search_section_podcasts),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                )
            }
            items(
                items = results.podcasts,
                key = { "podcast_${it.uri}" },
                contentType = { "search_podcast" },
            ) { podcast ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPodcastClick(podcast) }
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                ) {
                    PodcastImage(
                        podcastImageUrl = podcast.imageUrl,
                        contentDescription = podcast.title,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp)),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = podcast.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (podcast.author.isNotBlank()) {
                            Text(
                                text = podcast.author,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        if (results.episodes.isNotEmpty()) {
            item(key = "header_episodes", contentType = "search_header") {
                Text(
                    text = stringResource(R.string.search_section_episodes),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                )
            }
            items(
                items = results.episodes,
                key = { "episode_${it.episode.uri}" },
                contentType = { "search_episode" },
            ) { item ->
                val isCurrent = currentEpisodeUri == item.episode.uri
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEpisodeClick(item) }
                        .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                ) {
                    PodcastImage(
                        podcastImageUrl = item.podcast.imageUrl,
                        contentDescription = item.podcast.title,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp)),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.episode.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = item.podcast.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(
                        onClick = {
                            onEpisodePlayClick(
                                PlayerEpisode(
                                    podcastInfo = item.podcast,
                                    episodeInfo = item.episode,
                                ),
                            )
                        },
                    ) {
                        if (isCurrent && isBuffering) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        } else {
                            Icon(
                                painter = painterResource(
                                    id = if (isCurrent && isPlaying) {
                                        R.drawable.ic_pause_circle
                                    } else {
                                        R.drawable.ic_play_circle
                                    },
                                ),
                                contentDescription = stringResource(
                                    if (isCurrent && isPlaying) R.string.cd_pause else R.string.cd_play,
                                ),
                                tint = if (isCurrent && isPlaying) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RefreshErrorBanner(onRetry: () -> Unit, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
        ) {
            Text(
                text = stringResource(R.string.refresh_error_banner),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onRetry) {
                Text(
                    text = stringResource(R.string.retry_label),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_close),
                    contentDescription = stringResource(R.string.dismiss),
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun HomeScreenBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.background),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .radialGradientScrim(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
        )
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(
    isHomeAppBarExpanded: Boolean,
    isLoading: Boolean,
    refreshErrorMessage: String?,
    searchQuery: String,
    searchResults: SearchResults,
    featuredPodcasts: List<PodcastInfo>,
    selectedHomeCategory: HomeCategory,
    homeCategories: List<HomeCategory>,
    filterableCategoriesModel: FilterableCategoriesModel,
    podcastCategoryFilterResult: PodcastCategoryFilterResult,
    library: LibraryInfo,
    playerState: EpisodePlayerState,
    episodeProgress: Map<String, EpisodeProgress> = emptyMap(),
    enableMiniPlayerSharedTransition: Boolean = true,
    onHomeAction: (HomeAction) -> Unit,
    navigateToPodcastDetails: (PodcastInfo) -> Unit,
    navigateToPlayer: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val snackBarText = stringResource(id = R.string.episode_added_to_your_queue)
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showQueueSheet by remember { mutableStateOf(false) }

    LaunchedEffect(playerState.errorMessage) {
        val message = playerState.errorMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onHomeAction(HomeAction.ClearPlayerError)
        }
    }

    val showHomeCategoryTabs = featuredPodcasts.isNotEmpty() && homeCategories.isNotEmpty()
    val showMiniPlayer = playerState.currentEpisode != null
    val isOfflineEmpty = !isLoading &&
        featuredPodcasts.isEmpty() &&
        podcastCategoryFilterResult.episodes.isEmpty() &&
        refreshErrorMessage != null
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomChromeHeight = when {
        showMiniPlayer && showHomeCategoryTabs -> 176.dp
        showMiniPlayer -> 96.dp
        showHomeCategoryTabs -> 104.dp
        else -> 24.dp
    }

    HomeScreenBackground(modifier = modifier) {
        Scaffold(
            topBar = {
                Column {
                    HomeAppBar(
                        isExpanded = isHomeAppBarExpanded,
                        searchQuery = searchQuery,
                        searchResults = searchResults,
                        currentEpisodeUri = playerState.currentEpisode?.uri,
                        isPlaying = playerState.isPlaying,
                        isBuffering = playerState.isBuffering,
                        onSearchQueryChanged = { query ->
                            onHomeAction(HomeAction.SearchQueryChanged(query))
                        },
                        onSettingsClick = { showSettingsSheet = true },
                        onPodcastSelected = navigateToPodcastDetails,
                        onEpisodeSelected = { item ->
                            val targetUri = if (playerState.currentEpisode?.uri == item.episode.uri) {
                                null
                            } else {
                                item.episode.uri
                            }
                            navigateToPlayer(targetUri)
                        },
                        onEpisodePlayClick = { onHomeAction(HomeAction.PlayOrToggleEpisode(it)) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (isLoading) {
                        LinearProgressIndicator(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                        )
                    }
                    AnimatedVisibility(visible = refreshErrorMessage != null && !isOfflineEmpty) {
                        RefreshErrorBanner(
                            onRetry = { onHomeAction(HomeAction.Refresh) },
                            onDismiss = { onHomeAction(HomeAction.DismissRefreshError) },
                        )
                    }
                }
            },
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(bottom = (bottomChromeHeight - 16.dp).coerceAtLeast(0.dp)),
                )
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = Color.Transparent,
        ) { contentPadding ->
            Box(modifier = Modifier.fillMaxSize()) {
                if (isOfflineEmpty) {
                    OfflineEmptyState(
                        onRetry = { onHomeAction(HomeAction.Refresh) },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = contentPadding.calculateTopPadding()),
                    )
                } else {
                    PullToRefreshBox(
                        isRefreshing = isLoading,
                        onRefresh = { onHomeAction(HomeAction.Refresh) },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = contentPadding.calculateTopPadding()),
                    ) {
                        HomeContentGrid(
                            featuredPodcasts = featuredPodcasts,
                            selectedHomeCategory = selectedHomeCategory,
                            filterableCategoriesModel = filterableCategoriesModel,
                            podcastCategoryFilterResult = podcastCategoryFilterResult,
                            library = library,
                            currentEpisodeUri = playerState.currentEpisode?.uri,
                            isPlaying = playerState.isPlaying,
                            isBuffering = playerState.isBuffering,
                            episodeProgress = episodeProgress,
                            enableListSharedTransition = enableMiniPlayerSharedTransition,
                            contentPadding = PaddingValues(bottom = navBarBottomPadding + bottomChromeHeight),
                            onHomeAction = { action ->
                                if (action is HomeAction.QueueEpisode) {
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(snackBarText)
                                    }
                                }
                                onHomeAction(action)
                            },
                            navigateToPodcastDetails = navigateToPodcastDetails,
                            onEpisodeClick = { item ->
                                val targetUri = if (playerState.currentEpisode?.uri == item.episode.uri) {
                                    null
                                } else {
                                    item.episode.uri
                                }
                                navigateToPlayer(targetUri)
                            },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(bottom = 12.dp),
                ) {
                    AnimatedVisibility(
                        visible = showMiniPlayer,
                        enter = fadeIn() + slideInVertically { it / 2 },
                        exit = fadeOut() + slideOutVertically { it / 2 },
                    ) {
                        MiniPlayerBar(
                            playerState = playerState,
                            onOpenPlayer = { navigateToPlayer(null) },
                            onTogglePlayPause = { onHomeAction(HomeAction.TogglePlayPause) },
                            onDismiss = { onHomeAction(HomeAction.DismissMiniPlayer) },
                            enableSharedTransition = enableMiniPlayerSharedTransition,
                            modifier = Modifier
                                .padding(horizontal = 12.dp)
                                .padding(bottom = if (showHomeCategoryTabs) 8.dp else 0.dp),
                        )
                    }

                    if (showHomeCategoryTabs) {
                        PillToolbar(
                            selectedHomeCategory = selectedHomeCategory,
                            onHomeAction = onHomeAction,
                        )
                    }
                }
            }
        }
    }

    if (showSettingsSheet) {
        AppSettingsBottomSheet(
            subscribedCount = featuredPodcasts.size,
            queueCount = playerState.queue.size,
            sleepTimerRemaining = playerState.sleepTimerRemaining,
            skipSilenceEnabled = playerState.skipSilenceEnabled,
            onToggleSkipSilence = { onHomeAction(HomeAction.SetSkipSilence(it)) },
            onDismissRequest = { showSettingsSheet = false },
            onRefreshFeeds = { onHomeAction(HomeAction.Refresh) },
            onOpenQueue = { showQueueSheet = true },
            onClearQueue = { onHomeAction(HomeAction.ClearQueue) },
        )
    }

    if (showQueueSheet) {
        QueueBottomSheet(
            queue = playerState.queue,
            onDismissRequest = { showQueueSheet = false },
            onPlayFromQueue = { index ->
                onHomeAction(HomeAction.PlayFromQueue(index))
                showQueueSheet = false
            },
            onRemoveFromQueue = { episode ->
                onHomeAction(HomeAction.RemoveFromQueue(episode))
            },
            onClearQueue = { onHomeAction(HomeAction.ClearQueue) },
        )
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PillToolbar(selectedHomeCategory: HomeCategory, onHomeAction: (HomeAction) -> Unit, modifier: Modifier = Modifier) {
    HorizontalFloatingToolbar(
        modifier = modifier,
        colors = FloatingToolbarColors(
            toolbarContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            toolbarContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            fabContainerColor = MaterialTheme.colorScheme.tertiary,
            fabContentColor = MaterialTheme.colorScheme.onTertiary,
        ),
        expanded = true,
        content = {
            val isLibrary = selectedHomeCategory == HomeCategory.Library
            val libraryContainerColor =
                if (isLibrary) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHighest
                }
            val libraryContentColor =
                if (isLibrary) {
                    MaterialTheme.colorScheme.onSecondary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }

            Button(
                onClick = { onHomeAction(HomeAction.HomeCategorySelected(HomeCategory.Library)) },
                colors = ButtonColors(
                    containerColor = libraryContainerColor,
                    contentColor = libraryContentColor,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            ) {
                Row {
                    Icon(
                        painterResource(id = R.drawable.ic_library_music),
                        modifier = Modifier.padding(end = 8.dp),
                        contentDescription = stringResource(
                            R.string.library_toolbar_content_description,
                        ),
                    )
                    Text(stringResource(R.string.library_toolbar))
                }
            }

            val discoverContainerColor =
                if (isLibrary) {
                    MaterialTheme.colorScheme.surfaceContainerHighest
                } else {
                    MaterialTheme.colorScheme.secondary
                }
            val discoverContentColor =
                if (isLibrary) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSecondary
                }

            Button(
                onClick = { onHomeAction(HomeAction.HomeCategorySelected(HomeCategory.Discover)) },
                colors = ButtonColors(
                    containerColor = discoverContainerColor,
                    contentColor = discoverContentColor,
                    disabledContainerColor = MaterialTheme.colorScheme.secondary,
                    disabledContentColor = MaterialTheme.colorScheme.onSecondary,
                ),
            ) {
                Row {
                    Icon(
                        painterResource(R.drawable.genres),
                        modifier = Modifier.padding(end = 8.dp),
                        contentDescription = stringResource(
                            R.string.discover_toolbar_content_description,
                        ),
                    )
                    Text(stringResource(R.string.discover_toolbar))
                }
            }
        },
    )
}

@Composable
private fun OfflineEmptyState(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(32.dp),
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_refresh),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.offline_empty_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.offline_empty_message),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onRetry) {
            Text(text = stringResource(R.string.retry_label))
        }
    }
}

@Composable
private fun HomeContentGrid(
    featuredPodcasts: List<PodcastInfo>,
    selectedHomeCategory: HomeCategory,
    filterableCategoriesModel: FilterableCategoriesModel,
    podcastCategoryFilterResult: PodcastCategoryFilterResult,
    library: LibraryInfo,
    currentEpisodeUri: String?,
    isPlaying: Boolean,
    isBuffering: Boolean,
    episodeProgress: Map<String, EpisodeProgress>,
    enableListSharedTransition: Boolean,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    onHomeAction: (HomeAction) -> Unit,
    navigateToPodcastDetails: (PodcastInfo) -> Unit,
    onEpisodeClick: (PodcastToEpisodeInfo) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(362.dp),
        contentPadding = contentPadding,
        modifier = modifier,
    ) {
        when (selectedHomeCategory) {
            HomeCategory.Library -> {
                if (featuredPodcasts.isNotEmpty()) {
                    fullWidthItem(key = "followed_podcasts", contentType = "followed_podcasts") {
                        FollowedPodcastItem(
                            items = featuredPodcasts,
                            onPodcastUnfollowed = {
                                onHomeAction(HomeAction.PodcastUnfollowed(it))
                            },
                            navigateToPodcastDetails = navigateToPodcastDetails,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                libraryItems(
                    library = library,
                    currentEpisodeUri = currentEpisodeUri,
                    isPlaying = isPlaying,
                    isBuffering = isBuffering,
                    episodeProgress = episodeProgress,
                    enableListSharedTransition = enableListSharedTransition,
                    onEpisodeClick = onEpisodeClick,
                    onPlayClick = { onHomeAction(HomeAction.PlayOrToggleEpisode(it)) },
                    onQueueEpisode = { onHomeAction(HomeAction.QueueEpisode(it)) },
                    onToggleEpisodePlayed = { episode, played ->
                        onHomeAction(HomeAction.ToggleEpisodePlayed(episode, played))
                    },
                )
            }

            HomeCategory.Discover -> {
                discoverItems(
                    filterableCategoriesModel = filterableCategoriesModel,
                    podcastCategoryFilterResult = podcastCategoryFilterResult,
                    currentEpisodeUri = currentEpisodeUri,
                    isPlaying = isPlaying,
                    isBuffering = isBuffering,
                    episodeProgress = episodeProgress,
                    enableListSharedTransition = enableListSharedTransition,
                    navigateToPodcastDetails = navigateToPodcastDetails,
                    onEpisodeClick = onEpisodeClick,
                    onPlayClick = { onHomeAction(HomeAction.PlayOrToggleEpisode(it)) },
                    onCategorySelected = { onHomeAction(HomeAction.CategorySelected(it)) },
                    onTogglePodcastFollowed = {
                        onHomeAction(HomeAction.TogglePodcastFollowed(it))
                    },
                    onQueueEpisode = { onHomeAction(HomeAction.QueueEpisode(it)) },
                    onToggleEpisodePlayed = { episode, played ->
                        onHomeAction(HomeAction.ToggleEpisodePlayed(episode, played))
                    },
                )
            }
        }
    }
}

@Composable
private fun FollowedPodcastItem(
    items: List<PodcastInfo>,
    onPodcastUnfollowed: (PodcastInfo) -> Unit,
    navigateToPodcastDetails: (PodcastInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Spacer(Modifier.height(12.dp))
        FollowedPodcasts(
            items = items,
            onPodcastUnfollowed = onPodcastUnfollowed,
            navigateToPodcastDetails = navigateToPodcastDetails,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FollowedPodcasts(
    items: List<PodcastInfo>,
    onPodcastUnfollowed: (PodcastInfo) -> Unit,
    navigateToPodcastDetails: (PodcastInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    HorizontalMultiBrowseCarousel(
        state = rememberCarouselState { items.count() },
        preferredItemWidth = 205.dp,
        itemSpacing = 12.dp,
        contentPadding = PaddingValues(horizontal = 16.dp),
        modifier = modifier,
    ) { page ->
        val podcast = items[page]
        FollowedPodcastCarouselItem(
            podcastImageUrl = podcast.imageUrl,
            podcastTitle = podcast.title,
            onUnfollowedClick = { onPodcastUnfollowed(podcast) },
            lastEpisodeDateText = podcast.lastEpisodeDate?.let { lastUpdated(it) },
            modifier = Modifier
                .fillMaxSize()
                .maskClip(MaterialTheme.shapes.large)
                .clickable {
                    navigateToPodcastDetails(podcast)
                },
        )
    }
}

@Composable
private fun FollowedPodcastCarouselItem(
    podcastTitle: String,
    podcastImageUrl: String,
    modifier: Modifier = Modifier,
    lastEpisodeDateText: String? = null,
    onUnfollowedClick: () -> Unit,
) {
    Box(modifier = modifier.height(230.dp)) {
        PodcastImage(
            podcastImageUrl = podcastImageUrl,
            contentDescription = podcastTitle,
            modifier = Modifier
                .fillMaxSize()
                .clip(MaterialTheme.shapes.medium)
                .drawWithContent {
                    drawContent()
                    drawRect(CardScrimGradient)
                },
        )
        ToggleFollowPodcastIconButton(
            onClick = onUnfollowedClick,
            isFollowed = true,
            modifier = Modifier.align(Alignment.TopStart),
        )
        if (lastEpisodeDateText != null) {
            Text(
                text = lastEpisodeDateText,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(12.dp)
                    .align(Alignment.BottomStart),
            )
        }
    }
}

@Composable
private fun lastUpdated(updated: OffsetDateTime): String {
    val duration = Duration.between(updated.toLocalDateTime(), LocalDateTime.now())
    val days = duration.toDays().toInt()

    return when {
        days > 28 -> stringResource(R.string.updated_longer)

        days >= 7 -> {
            val weeks = days / 7
            quantityStringResource(R.plurals.updated_weeks_ago, weeks, weeks)
        }

        days > 0 -> quantityStringResource(R.plurals.updated_days_ago, days, days)

        else -> stringResource(R.string.updated_today)
    }
}

@Preview
@Composable
private fun HomeAppBarPreview() {
    GalepodTheme {
        HomeAppBar(
            isExpanded = false,
            searchQuery = "",
            searchResults = SearchResults(),
            currentEpisodeUri = null,
            isPlaying = false,
            isBuffering = false,
            onSearchQueryChanged = {},
            onSettingsClick = {},
            onPodcastSelected = {},
            onEpisodeSelected = {},
            onEpisodePlayClick = {},
        )
    }
}

@DevicePreviews
@Composable
private fun PreviewHome() {
    GalepodTheme {
        HomeScreen(
            isHomeAppBarExpanded = true,
            isLoading = true,
            refreshErrorMessage = null,
            searchQuery = "",
            searchResults = SearchResults(),
            featuredPodcasts = PreviewPodcasts,
            homeCategories = HomeCategory.entries,
            selectedHomeCategory = HomeCategory.Discover,
            filterableCategoriesModel = FilterableCategoriesModel(
                categories = PreviewCategories,
                selectedCategory = PreviewCategories.firstOrNull(),
            ),
            podcastCategoryFilterResult = PodcastCategoryFilterResult(
                topPodcasts = PreviewPodcasts,
                episodes = PreviewPodcastEpisodes,
            ),
            library = LibraryInfo(),
            playerState = EpisodePlayerState(),
            onHomeAction = {},
            navigateToPodcastDetails = {},
            navigateToPlayer = {},
        )
    }
}

@Composable
@Preview
private fun PreviewPodcastCard() {
    GalepodTheme {
        FollowedPodcastCarouselItem(
            modifier = Modifier.size(128.dp),
            podcastTitle = "",
            podcastImageUrl = "",
            onUnfollowedClick = {},
        )
    }
}
