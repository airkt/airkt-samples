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

package dev.lscythe.samples.galepod.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.SupportingPaneScaffold
import androidx.compose.material3.adaptive.layout.SupportingPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.material3.adaptive.navigation.rememberSupportingPaneScaffoldNavigator
import androidx.compose.material3.adaptive.separatingVerticalHingeBounds
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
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
import dev.lscythe.samples.galepod.core.model.PodcastCategoryFilterResult
import dev.lscythe.samples.galepod.core.model.PodcastInfo
import dev.lscythe.samples.galepod.core.player.EpisodePlayerState
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import dev.lscythe.samples.galepod.ui.home.discover.discoverItems
import dev.lscythe.samples.galepod.ui.home.library.libraryItems
import dev.lscythe.samples.galepod.ui.home.search.SearchPage
import dev.lscythe.samples.galepod.ui.podcast.PodcastDetailsScreen
import dev.lscythe.samples.galepod.ui.podcast.PodcastDetailsViewModel
import dev.lscythe.samples.galepod.ui.shared.AppSettingsBottomSheet
import dev.lscythe.samples.galepod.ui.shared.Dock
import dev.lscythe.samples.galepod.ui.shared.DockContentGap
import dev.lscythe.samples.galepod.ui.shared.DockSnackbarGap
import dev.lscythe.samples.galepod.ui.shared.EmptyState
import dev.lscythe.samples.galepod.ui.shared.EpisodeGrid
import dev.lscythe.samples.galepod.ui.shared.EpisodeRowState
import dev.lscythe.samples.galepod.ui.shared.ErrorBanner
import dev.lscythe.samples.galepod.ui.shared.GalepodSnackbarHost
import dev.lscythe.samples.galepod.ui.shared.HomeTabs
import dev.lscythe.samples.galepod.ui.shared.MainButton
import dev.lscythe.samples.galepod.ui.shared.MiniPlayerBar
import dev.lscythe.samples.galepod.ui.shared.QueueBottomSheet
import dev.lscythe.samples.galepod.ui.shared.RefreshLine
import dev.lscythe.samples.galepod.ui.shared.RoundIconButton
import dev.lscythe.samples.galepod.ui.shared.SearchFieldButton
import dev.lscythe.samples.galepod.ui.shared.rememberEpisodeRowStates
import dev.lscythe.samples.galepod.ui.tooling.DevicePreviews
import dev.lscythe.samples.galepod.util.isCompact
import dev.lscythe.samples.galepod.util.isWideWindow
import dev.lscythe.samples.galepod.util.pageInsets
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
private fun <T> ThreePaneScaffoldNavigator<T>.isMainPaneHidden(): Boolean =
    scaffoldValue[SupportingPaneScaffoldRole.Main] == PaneAdaptedValue.Hidden

private val PodcastPaneWidth = 368.dp
private val PodcastPaneMargin = 16.dp
private val PodcastPaneShape = RoundedCornerShape(28.dp)

fun calculateScaffoldDirective(windowAdaptiveInfo: WindowAdaptiveInfo): PaneScaffoldDirective {
    val sizeClass = windowAdaptiveInfo.windowSizeClass
    val hasTwoPanes = !sizeClass.isCompact && sizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)
    return PaneScaffoldDirective(
        maxHorizontalPartitions = if (hasTwoPanes) 2 else 1,
        horizontalPartitionSpacerSize = if (hasTwoPanes) 12.dp else 0.dp,
        maxVerticalPartitions = 1,
        verticalPartitionSpacerSize = 0.dp,
        defaultPanePreferredWidth = PodcastPaneWidth + PodcastPaneMargin,
        excludedBounds = windowAdaptiveInfo.windowPosture.separatingVerticalHingeBounds,
    )
}

@Composable
fun MainScreen(navigateToPlayer: (String?) -> Unit, viewModel: HomeViewModel = hiltViewModel()) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    if (uiState.hasFailed) {
        HomeScreenError(onRetry = viewModel::refresh)
    } else {
        HomeScreenReady(
            uiState = uiState,
            navigateToPlayer = navigateToPlayer,
            onHomeAction = viewModel::onHomeAction,
        )
    }
}

@Composable
private fun HomeScreenError(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    EmptyState(
        heading = stringResource(R.string.an_error_has_occurred),
        action = { RetryButton(onRetry) },
        modifier = modifier
            .fillMaxSize()
            .background(GalepodTheme.colors.ground),
    )
}

@Composable
private fun RetryButton(onClick: () -> Unit) {
    MainButton(text = stringResource(R.string.retry_label), onClick = onClick, icon = R.drawable.ic_refresh)
}

@Preview
@Composable
private fun HomeScreenErrorPreview() {
    GalepodTheme {
        HomeScreenError(onRetry = {})
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun HomeScreenReady(uiState: HomeScreenUiState, navigateToPlayer: (String?) -> Unit, onHomeAction: (HomeAction) -> Unit) {
    val navigator = rememberSupportingPaneScaffoldNavigator<String>(
        scaffoldDirective = calculateScaffoldDirective(currentWindowAdaptiveInfoV2()),
    )
    val scope = rememberCoroutineScope()
    val hasTwoPanes = navigator.scaffoldDirective.maxHorizontalPartitions > 1
    val panesState = rememberSaveableStateHolder()
    // Kept here because the page with the list leaves the screen when a narrow window shows a podcast.
    val gridStates = HomeCategory.entries.associateWith { rememberLazyGridState() }
    var isSearchOpen by rememberSaveable { mutableStateOf(false) }
    var showSettingsSheet by rememberSaveable { mutableStateOf(false) }
    var showQueueSheet by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.playerState.errorMessage) {
        val message = uiState.playerState.errorMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onHomeAction(HomeAction.ClearPlayerError)
        }
    }

    val rowState = rememberEpisodeRowStates(uiState.playerState, uiState.episodeProgress)
    val openPodcast: (PodcastInfo) -> Unit = {
        scope.launch {
            navigator.navigateTo(SupportingPaneScaffoldRole.Supporting, it.uri)
        }
    }
    val currentEpisodeUri = uiState.playerState.currentEpisode?.uri
    val openEpisode: (EpisodeInfo) -> Unit = { episode ->
        navigateToPlayer(episode.uri.takeIf { it != currentEpisodeUri })
    }
    val closeSearch = {
        onHomeAction(HomeAction.SearchQueryChanged(""))
        isSearchOpen = false
    }

    BackHandler(enabled = navigator.canNavigateBack()) {
        scope.launch {
            navigator.navigateBack()
        }
    }

    if (isSearchOpen) {
        SearchPage(
            query = uiState.searchQuery,
            results = uiState.searchResults,
            rowState = rowState,
            snackbarHostState = snackbarHostState,
            onQueryChange = { onHomeAction(HomeAction.SearchQueryChanged(it)) },
            onClose = closeSearch,
            onPodcastClick = {
                closeSearch()
                openPodcast(it)
            },
            onEpisodeClick = {
                closeSearch()
                openEpisode(it)
            },
            onPlayClick = { onHomeAction(HomeAction.PlayOrToggleEpisode(it)) },
        )
        return
    }

    panesState.SaveableStateProvider("panes") {
        SupportingPaneScaffold(
            value = navigator.scaffoldValue,
            directive = navigator.scaffoldDirective,
            mainPane = {
                HomeScreen(
                    uiState = uiState,
                    rowState = rowState,
                    snackbarHostState = snackbarHostState,
                    gridStates = gridStates,
                    cardSizes = when {
                        hasTwoPanes -> PodcastCardSizes.BesidePodcastPane
                        isWideWindow() -> PodcastCardSizes.WideWindow
                        else -> PodcastCardSizes.Phone
                    },
                    enableMiniPlayerSharedTransition = !navigator.isMainPaneHidden(),
                    onHomeAction = onHomeAction,
                    onSearchClick = { isSearchOpen = true },
                    onSettingsClick = { showSettingsSheet = true },
                    onPodcastClick = openPodcast,
                    onEpisodeClick = openEpisode,
                    onOpenPlayer = { navigateToPlayer(null) },
                )
            },
            supportingPane = {
                val podcastUri = navigator.currentDestination?.contentKey
                val paneModifier = if (hasTwoPanes) Modifier.podcastPane() else Modifier
                if (podcastUri.isNullOrEmpty()) {
                    EmptyState(
                        heading = stringResource(R.string.podcast_pane_empty_title),
                        text = stringResource(R.string.podcast_pane_empty_message),
                        image = R.drawable.windsock_flying,
                        modifier = paneModifier.fillMaxSize(),
                    )
                } else {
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
                        showBackButton = !hasTwoPanes,
                        showMiniPlayer = !hasTwoPanes,
                        modifier = paneModifier,
                    )
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .background(GalepodTheme.colors.ground)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
        )
    }

    val playerState = uiState.playerState
    if (showSettingsSheet) {
        AppSettingsBottomSheet(
            subscribedCount = uiState.featuredPodcasts.size,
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

@Composable
private fun Modifier.podcastPane(): Modifier = windowInsetsPadding(
    WindowInsets.systemBars
        .only(WindowInsetsSides.Vertical)
        .union(WindowInsets(top = PodcastPaneMargin, bottom = PodcastPaneMargin)),
)
    .padding(end = PodcastPaneMargin)
    .clip(PodcastPaneShape)
    .border(2.dp, GalepodTheme.colors.fill, PodcastPaneShape)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(
    uiState: HomeScreenUiState,
    rowState: (EpisodeInfo) -> EpisodeRowState,
    snackbarHostState: SnackbarHostState,
    gridStates: Map<HomeCategory, LazyGridState>,
    cardSizes: PodcastCardSizes,
    enableMiniPlayerSharedTransition: Boolean,
    onHomeAction: (HomeAction) -> Unit,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onPodcastClick: (PodcastInfo) -> Unit,
    onEpisodeClick: (EpisodeInfo) -> Unit,
    onOpenPlayer: () -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    val snackBarText = stringResource(id = R.string.episode_added_to_your_queue)
    var dockHeight by remember { mutableStateOf(0.dp) }
    val playerState = uiState.playerState

    val showHomeCategoryTabs = uiState.featuredPodcasts.isNotEmpty() && uiState.homeCategories.isNotEmpty()
    val isOfflineEmpty = !uiState.isLoading &&
        uiState.featuredPodcasts.isEmpty() &&
        uiState.podcastCategoryFilterResult.episodes.isEmpty() &&
        uiState.hasRefreshFailed

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GalepodTheme.colors.ground),
    ) {
        Column(modifier = Modifier.windowInsetsPadding(pageInsets())) {
            HomeTopRow(onSearchClick = onSearchClick, onSettingsClick = onSettingsClick)
            if (uiState.isLoading) {
                RefreshLine(Modifier.padding(bottom = 16.dp))
            }
            AnimatedVisibility(visible = uiState.hasRefreshFailed && !isOfflineEmpty) {
                ErrorBanner(
                    message = stringResource(R.string.refresh_error_banner),
                    onRetry = { onHomeAction(HomeAction.Refresh) },
                    onDismiss = { onHomeAction(HomeAction.DismissRefreshError) },
                    modifier = Modifier.padding(bottom = 16.dp),
                )
            }
            if (uiState.isFirstLoad) {
                HomeLoading()
            } else if (isOfflineEmpty) {
                EmptyState(
                    heading = stringResource(R.string.offline_empty_title),
                    text = stringResource(R.string.offline_empty_message),
                    action = { RetryButton(onClick = { onHomeAction(HomeAction.Refresh) }) },
                    modifier = Modifier.fillMaxSize().navigationBarsPadding(),
                )
            } else {
                PullToRefreshBox(
                    isRefreshing = uiState.isLoading,
                    onRefresh = { onHomeAction(HomeAction.Refresh) },
                    indicator = {},
                ) {
                    HomeContentGrid(
                        uiState = uiState,
                        rowState = rowState,
                        gridState = gridStates.getValue(uiState.selectedHomeCategory),
                        cardSizes = cardSizes,
                        enableListSharedTransition = enableMiniPlayerSharedTransition,
                        contentPadding = PaddingValues(bottom = dockHeight + DockContentGap),
                        onHomeAction = { action ->
                            if (action is HomeAction.QueueEpisode) {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(snackBarText)
                                }
                            }
                            onHomeAction(action)
                        },
                        onPodcastClick = onPodcastClick,
                        onEpisodeClick = onEpisodeClick,
                    )
                }
            }
        }

        Dock(
            hasMiniPlayer = playerState.currentEpisode != null,
            miniPlayer = {
                MiniPlayerBar(
                    playerState = playerState,
                    onOpenPlayer = onOpenPlayer,
                    onTogglePlayPause = { onHomeAction(HomeAction.TogglePlayPause) },
                    onDismiss = { onHomeAction(HomeAction.DismissMiniPlayer) },
                    enableSharedTransition = enableMiniPlayerSharedTransition,
                )
            },
            onHeightChange = { dockHeight = it },
            tabs = if (showHomeCategoryTabs) {
                {
                    HomeTabs(
                        selected = uiState.selectedHomeCategory,
                        onSelect = { onHomeAction(HomeAction.HomeCategorySelected(it)) },
                    )
                }
            } else {
                null
            },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
        GalepodSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = dockHeight + DockSnackbarGap),
        )
    }
}

@Composable
private fun HomeTopRow(onSearchClick: () -> Unit, onSettingsClick: () -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .padding(start = 20.dp, end = 12.dp, bottom = 16.dp),
    ) {
        SearchFieldButton(onClick = onSearchClick, modifier = Modifier.weight(1f))
        RoundIconButton(
            icon = R.drawable.ic_settings,
            label = stringResource(R.string.cd_settings),
            onClick = onSettingsClick,
            size = 48.dp,
            tint = GalepodTheme.colors.text,
        )
    }
}

@Composable
private fun HomeContentGrid(
    uiState: HomeScreenUiState,
    rowState: (EpisodeInfo) -> EpisodeRowState,
    gridState: LazyGridState,
    cardSizes: PodcastCardSizes,
    enableListSharedTransition: Boolean,
    contentPadding: PaddingValues,
    onHomeAction: (HomeAction) -> Unit,
    onPodcastClick: (PodcastInfo) -> Unit,
    onEpisodeClick: (EpisodeInfo) -> Unit,
) {
    EpisodeGrid(contentPadding = contentPadding, state = gridState) { columns ->
        when (uiState.selectedHomeCategory) {
            HomeCategory.Library -> libraryItems(
                followedPodcasts = uiState.featuredPodcasts,
                library = uiState.library,
                columns = columns,
                cardSizes = cardSizes,
                rowState = rowState,
                enableListSharedTransition = enableListSharedTransition,
                onPodcastClick = onPodcastClick,
                onUnfollowPodcast = { onHomeAction(HomeAction.PodcastUnfollowed(it)) },
                onEpisodeClick = onEpisodeClick,
                onPlayClick = { onHomeAction(HomeAction.PlayOrToggleEpisode(it)) },
                onQueueEpisode = { onHomeAction(HomeAction.QueueEpisode(it)) },
                onToggleEpisodePlayed = { episode, played ->
                    onHomeAction(HomeAction.ToggleEpisodePlayed(episode, played))
                },
            )

            HomeCategory.Discover -> discoverItems(
                filterableCategoriesModel = uiState.filterableCategoriesModel,
                podcastCategoryFilterResult = uiState.podcastCategoryFilterResult,
                columns = columns,
                cardSizes = cardSizes,
                rowState = rowState,
                enableListSharedTransition = enableListSharedTransition,
                onPodcastClick = onPodcastClick,
                onEpisodeClick = onEpisodeClick,
                onPlayClick = { onHomeAction(HomeAction.PlayOrToggleEpisode(it)) },
                onCategorySelected = { onHomeAction(HomeAction.CategorySelected(it)) },
                onTogglePodcastFollowed = { onHomeAction(HomeAction.TogglePodcastFollowed(it)) },
                onQueueEpisode = { onHomeAction(HomeAction.QueueEpisode(it)) },
                onToggleEpisodePlayed = { episode, played ->
                    onHomeAction(HomeAction.ToggleEpisodePlayed(episode, played))
                },
            )
        }
    }
}

@DevicePreviews
@Composable
private fun PreviewHome() {
    val playerState = EpisodePlayerState()
    GalepodTheme {
        HomeScreen(
            uiState = HomeScreenUiState(
                isLoading = true,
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
                playerState = playerState,
            ),
            rowState = rememberEpisodeRowStates(playerState, episodeProgress = emptyMap()),
            snackbarHostState = remember { SnackbarHostState() },
            gridStates = HomeCategory.entries.associateWith { rememberLazyGridState() },
            cardSizes = PodcastCardSizes.Phone,
            enableMiniPlayerSharedTransition = false,
            onHomeAction = {},
            onSearchClick = {},
            onSettingsClick = {},
            onPodcastClick = {},
            onEpisodeClick = {},
            onOpenPlayer = {},
        )
    }
}
