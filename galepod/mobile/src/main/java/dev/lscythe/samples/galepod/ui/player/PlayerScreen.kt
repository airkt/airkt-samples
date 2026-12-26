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

@file:OptIn(ExperimentalSharedTransitionApi::class)

package dev.lscythe.samples.galepod.ui.player

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonColors
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.computeWindowSizeClass
import androidx.window.layout.DisplayFeature
import androidx.window.layout.FoldingFeature
import com.google.accompanist.adaptive.HorizontalTwoPaneStrategy
import com.google.accompanist.adaptive.TwoPane
import com.google.accompanist.adaptive.VerticalTwoPaneStrategy
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.core.player.EpisodePlayerState
import dev.lscythe.samples.galepod.core.player.model.PlayerEpisode
import dev.lscythe.samples.galepod.designsystem.component.HtmlTextContainer
import dev.lscythe.samples.galepod.designsystem.component.ImageBackground
import dev.lscythe.samples.galepod.designsystem.component.PodcastImage
import dev.lscythe.samples.galepod.ui.LocalAnimatedVisibilityScope
import dev.lscythe.samples.galepod.ui.LocalSharedTransitionScope
import dev.lscythe.samples.galepod.ui.shared.PLAYER_ARTWORK_SHARED_KEY
import dev.lscythe.samples.galepod.ui.shared.PLAYER_CONTAINER_SHARED_KEY
import dev.lscythe.samples.galepod.ui.shared.QueueBottomSheet
import dev.lscythe.samples.galepod.ui.shared.episodeArtworkSharedKey
import dev.lscythe.samples.galepod.ui.theme.GalepodTheme
import dev.lscythe.samples.galepod.ui.tooling.DevicePreviews
import dev.lscythe.samples.galepod.util.isBookPosture
import dev.lscythe.samples.galepod.util.isSeparatingPosture
import dev.lscythe.samples.galepod.util.isTableTopPosture
import dev.lscythe.samples.galepod.util.shareEpisode
import dev.lscythe.samples.galepod.util.verticalGradientScrim
import java.time.Duration
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val PlaybackSpeedOptions = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
private val SleepTimerMinutesOptions = listOf(15, 30, 45, 60)

@Composable
fun PlayerScreen(
    windowSizeClass: WindowSizeClass,
    displayFeatures: List<DisplayFeature>,
    onBackPress: () -> Unit,
    viewModel: PlayerViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PlayerScreen(
        uiState = uiState,
        windowSizeClass = windowSizeClass,
        displayFeatures = displayFeatures,
        onBackPress = onBackPress,
        onAddToQueue = viewModel::onAddToQueue,
        onSwitchToActiveEpisode = viewModel::onSwitchToActiveEpisode,
        onErrorShown = viewModel::onErrorShown,
        playerControlActions = PlayerControlActions(
            onPlayPress = viewModel::onPlay,
            onPausePress = viewModel::onPause,
            onAdvanceBy = viewModel::onAdvanceBy,
            onRewindBy = viewModel::onRewindBy,
            onSeekingStarted = viewModel::onSeekingStarted,
            onSeekingFinished = viewModel::onSeekingFinished,
            onNext = viewModel::onNext,
            onPrevious = viewModel::onPrevious,
            onSetPlaybackSpeed = viewModel::onSetPlaybackSpeed,
            onSetSkipSilence = viewModel::onSetSkipSilence,
            onTogglePlayed = viewModel::onToggleDisplayedEpisodePlayed,
            onSetSleepTimer = viewModel::onSetSleepTimer,
            onRemoveFromQueue = viewModel::onRemoveFromQueue,
            onPlayFromQueue = viewModel::onPlayFromQueue,
            onClearQueue = viewModel::onClearQueue,
        ),
    )
}

@Composable
private fun PlayerScreen(
    uiState: PlayerUiState,
    windowSizeClass: WindowSizeClass,
    displayFeatures: List<DisplayFeature>,
    onBackPress: () -> Unit,
    onAddToQueue: () -> Unit,
    onErrorShown: () -> Unit,
    playerControlActions: PlayerControlActions,
    modifier: Modifier = Modifier,
    onSwitchToActiveEpisode: () -> Unit = {},
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackBarText = stringResource(id = R.string.episode_added_to_your_queue)
    val snackbarHostState = remember { SnackbarHostState() }
    var showQueueSheet by remember { mutableStateOf(false) }
    var showSpeedSheet by remember { mutableStateOf(false) }
    var showSleepTimerSheet by remember { mutableStateOf(false) }
    var showNotesSheet by remember { mutableStateOf(false) }

    val errorMessage = uiState.episodePlayerState.errorMessage
    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            snackbarHostState.showSnackbar(errorMessage)
            onErrorShown()
        }
    }

    val displayedEpisode = uiState.displayedEpisode
    LaunchedEffect(displayedEpisode, uiState.isLoadingRequestedEpisode) {
        if (displayedEpisode == null && !uiState.isLoadingRequestedEpisode) {
            delay(600L)
            onBackPress()
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        modifier = modifier,
    ) { contentPadding ->
        if (displayedEpisode != null) {
            PlayerContentWithBackground(
                uiState = uiState,
                windowSizeClass = windowSizeClass,
                displayFeatures = displayFeatures,
                onBackPress = onBackPress,
                onAddToQueue = {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(snackBarText)
                    }
                    onAddToQueue()
                },
                onOpenQueue = { showQueueSheet = true },
                onOpenSpeed = { showSpeedSheet = true },
                onOpenSleepTimer = { showSleepTimerSheet = true },
                onOpenNotes = { showNotesSheet = true },
                onSwitchToActiveEpisode = onSwitchToActiveEpisode,
                onShareEpisode = {
                    shareEpisode(
                        context = context,
                        title = displayedEpisode.title,
                        podcastName = displayedEpisode.podcastName,
                        audioUrl = displayedEpisode.mediaUrls.firstOrNull(),
                    )
                },
                playerControlActions = playerControlActions,
                contentPadding = contentPadding,
            )
        } else {
            FullScreenLoading()
        }
    }

    if (showQueueSheet) {
        QueueBottomSheet(
            queue = uiState.episodePlayerState.queue,
            onDismissRequest = { showQueueSheet = false },
            onPlayFromQueue = { index ->
                playerControlActions.onPlayFromQueue(index)
                showQueueSheet = false
            },
            onRemoveFromQueue = playerControlActions.onRemoveFromQueue,
            onClearQueue = playerControlActions.onClearQueue,
        )
    }

    if (showSpeedSheet) {
        SpeedBottomSheet(
            podcastName = displayedEpisode?.podcastName,
            currentSpeed = uiState.episodePlayerState.playbackSpeed.toMillis() / 1000f,
            skipSilenceEnabled = uiState.episodePlayerState.skipSilenceEnabled,
            onSelectSpeed = { speed ->
                playerControlActions.onSetPlaybackSpeed(speed)
                showSpeedSheet = false
            },
            onToggleSkipSilence = playerControlActions.onSetSkipSilence,
            onDismissRequest = { showSpeedSheet = false },
        )
    }

    if (showSleepTimerSheet) {
        SleepTimerBottomSheet(
            remaining = uiState.episodePlayerState.sleepTimerRemaining,
            onSelectTimer = { duration ->
                playerControlActions.onSetSleepTimer(duration)
                showSleepTimerSheet = false
            },
            onDismissRequest = { showSleepTimerSheet = false },
        )
    }

    if (showNotesSheet && displayedEpisode != null) {
        ShowNotesBottomSheet(
            episode = displayedEpisode,
            onDismissRequest = { showNotesSheet = false },
        )
    }
}

@Composable
private fun PlayerBackground(episode: PlayerEpisode?, modifier: Modifier) {
    val topColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
    val midColor = MaterialTheme.colorScheme.background.copy(alpha = 0.97f)
    val bottomColor = MaterialTheme.colorScheme.background
    ImageBackground(
        url = episode?.podcastImageUrl,
        overlay = {
            drawRect(
                brush = Brush.verticalGradient(
                    0.0f to topColor,
                    0.38f to midColor,
                    0.65f to bottomColor,
                    1.0f to bottomColor,
                ),
            )
        },
        modifier = modifier,
    )
}

@Composable
fun PlayerContentWithBackground(
    uiState: PlayerUiState,
    windowSizeClass: WindowSizeClass,
    displayFeatures: List<DisplayFeature>,
    onBackPress: () -> Unit,
    onAddToQueue: () -> Unit,
    playerControlActions: PlayerControlActions,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onOpenQueue: () -> Unit = {},
    onOpenSpeed: () -> Unit = {},
    onOpenSleepTimer: () -> Unit = {},
    onOpenNotes: () -> Unit = {},
    onSwitchToActiveEpisode: () -> Unit = {},
    onShareEpisode: () -> Unit = {},
) {
    val sharedTransitionScope = LocalSharedTransitionScope.current
    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current
    val containerModifier = if (
        uiState.isViewingActiveEpisode &&
        sharedTransitionScope != null &&
        animatedVisibilityScope != null
    ) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = PLAYER_CONTAINER_SHARED_KEY),
                animatedVisibilityScope = animatedVisibilityScope,
                enter = fadeIn(tween(220)),
                exit = fadeOut(tween(160)),
                boundsTransform = { _, _ -> tween(320, easing = FastOutSlowInEasing) },
                resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.Crop, Alignment.Center),
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(0.dp)),
            )
        }
    } else {
        Modifier
    }

    Box(modifier = modifier.then(containerModifier), contentAlignment = Alignment.Center) {
        PlayerBackground(
            episode = uiState.displayedEpisode,
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
        )
        PlayerContent(
            uiState = uiState,
            windowSizeClass = windowSizeClass,
            displayFeatures = displayFeatures,
            onBackPress = onBackPress,
            onAddToQueue = onAddToQueue,
            onOpenQueue = onOpenQueue,
            onOpenSpeed = onOpenSpeed,
            onOpenSleepTimer = onOpenSleepTimer,
            onOpenNotes = onOpenNotes,
            onSwitchToActiveEpisode = onSwitchToActiveEpisode,
            onShareEpisode = onShareEpisode,
            playerControlActions = playerControlActions,
        )
    }
}

data class PlayerControlActions(
    val onPlayPress: () -> Unit,
    val onPausePress: () -> Unit,
    val onAdvanceBy: (Duration) -> Unit,
    val onRewindBy: (Duration) -> Unit,
    val onNext: () -> Unit,
    val onPrevious: () -> Unit,
    val onSeekingStarted: () -> Unit,
    val onSeekingFinished: (newElapsed: Duration) -> Unit,
    val onSetPlaybackSpeed: (Float) -> Unit = {},
    val onSetSkipSilence: (Boolean) -> Unit = {},
    val onTogglePlayed: () -> Unit = {},
    val onSetSleepTimer: (Duration?) -> Unit = {},
    val onRemoveFromQueue: (PlayerEpisode) -> Unit = {},
    val onPlayFromQueue: (Int) -> Unit = {},
    val onClearQueue: () -> Unit = {},
)

@Composable
fun PlayerContent(
    uiState: PlayerUiState,
    windowSizeClass: WindowSizeClass,
    displayFeatures: List<DisplayFeature>,
    onBackPress: () -> Unit,
    onAddToQueue: () -> Unit,
    playerControlActions: PlayerControlActions,
    modifier: Modifier = Modifier,
    onOpenQueue: () -> Unit = {},
    onOpenSpeed: () -> Unit = {},
    onOpenSleepTimer: () -> Unit = {},
    onOpenNotes: () -> Unit = {},
    onSwitchToActiveEpisode: () -> Unit = {},
    onShareEpisode: () -> Unit = {},
) {
    val foldingFeature = displayFeatures.filterIsInstance<FoldingFeature>().firstOrNull()

    if (
        windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) ||
        isBookPosture(foldingFeature) ||
        isTableTopPosture(foldingFeature) ||
        isSeparatingPosture(foldingFeature)
    ) {
        val usingVerticalStrategy =
            isTableTopPosture(foldingFeature) ||
                (
                    isSeparatingPosture(foldingFeature) &&
                        foldingFeature.orientation ==
                        FoldingFeature.Orientation.HORIZONTAL
                    )

        if (usingVerticalStrategy) {
            TwoPane(
                first = { PlayerContentTableTopTop(uiState = uiState) },
                second = {
                    PlayerContentTableTopBottom(
                        uiState = uiState,
                        onBackPress = onBackPress,
                        onAddToQueue = onAddToQueue,
                        onOpenQueue = onOpenQueue,
                        onOpenSpeed = onOpenSpeed,
                        onOpenSleepTimer = onOpenSleepTimer,
                        onShareEpisode = onShareEpisode,
                        playerControlActions = playerControlActions,
                    )
                },
                strategy = VerticalTwoPaneStrategy(splitFraction = 0.5f),
                displayFeatures = displayFeatures,
                modifier = modifier,
            )
        } else {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalGradientScrim(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                        startYPercentage = 1f,
                        endYPercentage = 0f,
                    )
                    .systemBarsPadding()
                    .padding(horizontal = 8.dp),
            ) {
                TopAppBar(
                    queueCount = uiState.episodePlayerState.queue.size,
                    onBackPress = onBackPress,
                    onAddToQueue = onAddToQueue,
                    onOpenQueue = onOpenQueue,
                    onShareEpisode = onShareEpisode,
                )
                TwoPane(
                    first = { PlayerContentBookStart(uiState = uiState) },
                    second = {
                        PlayerContentBookEnd(
                            uiState = uiState,
                            onOpenQueue = onOpenQueue,
                            onOpenSpeed = onOpenSpeed,
                            onOpenSleepTimer = onOpenSleepTimer,
                            playerControlActions = playerControlActions,
                        )
                    },
                    strategy = HorizontalTwoPaneStrategy(splitFraction = 0.5f),
                    displayFeatures = displayFeatures,
                )
            }
        }
    } else {
        PlayerContentRegular(
            uiState = uiState,
            onBackPress = onBackPress,
            onAddToQueue = onAddToQueue,
            onOpenQueue = onOpenQueue,
            onOpenSpeed = onOpenSpeed,
            onOpenSleepTimer = onOpenSleepTimer,
            onOpenNotes = onOpenNotes,
            onSwitchToActiveEpisode = onSwitchToActiveEpisode,
            onShareEpisode = onShareEpisode,
            playerControlActions = playerControlActions,
            modifier = modifier,
        )
    }
}

@Composable
private fun PlayerContentRegular(
    uiState: PlayerUiState,
    onBackPress: () -> Unit,
    onAddToQueue: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenSpeed: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenNotes: () -> Unit,
    onSwitchToActiveEpisode: () -> Unit,
    onShareEpisode: () -> Unit,
    playerControlActions: PlayerControlActions,
    modifier: Modifier = Modifier,
) {
    val playerEpisode = uiState.episodePlayerState
    val displayedEpisode = uiState.displayedEpisode ?: return
    val isActive = uiState.isViewingActiveEpisode
    val activeEpisode = playerEpisode.currentEpisode

    val sharedTransitionScope = LocalSharedTransitionScope.current
    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalGradientScrim(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                startYPercentage = 1f,
                endYPercentage = 0f,
            )
            .systemBarsPadding()
            .padding(horizontal = 8.dp),
    ) {
        TopAppBar(
            queueCount = playerEpisode.queue.size,
            isPlayed = uiState.displayedEpisodeProgress?.isPlayed == true,
            onBackPress = onBackPress,
            onAddToQueue = onAddToQueue,
            onOpenQueue = onOpenQueue,
            onShareEpisode = onShareEpisode,
            onTogglePlayed = playerControlActions.onTogglePlayed,
        )
        if (!isActive && activeEpisode != null) {
            NowPlayingBanner(
                title = activeEpisode.title,
                isPlaying = playerEpisode.isPlaying,
                onClick = onSwitchToActiveEpisode,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .align(Alignment.CenterHorizontally),
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.weight(0.5f))
            val artworkKey = if (isActive) {
                PLAYER_ARTWORK_SHARED_KEY
            } else {
                episodeArtworkSharedKey(displayedEpisode.uri)
            }
            val imageSharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
                with(sharedTransitionScope) {
                    Modifier.sharedElement(
                        sharedContentState = rememberSharedContentState(key = artworkKey),
                        animatedVisibilityScope = animatedVisibilityScope,
                        boundsTransform = { _, _ -> tween(320, easing = FastOutSlowInEasing) },
                        clipInOverlayDuringTransition = OverlayClip(MaterialTheme.shapes.medium),
                        zIndexInOverlay = 1f,
                    )
                }
            } else {
                Modifier
            }
            PlayerImage(
                podcastImageUrl = displayedEpisode.podcastImageUrl,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .sizeIn(maxWidth = 300.dp, maxHeight = 300.dp)
                    .padding(horizontal = 16.dp),
                imageModifier = imageSharedModifier,
            )
            Spacer(modifier = Modifier.height(24.dp))
            PodcastDescription(displayedEpisode.title, displayedEpisode.podcastName)
            Spacer(modifier = Modifier.height(20.dp))
            val savedPosition = uiState.displayedEpisodeProgress
                ?.takeIf { it.hasStarted }
                ?.let { Duration.ofMillis(it.positionMs) }
                ?: Duration.ZERO
            PlayerSlider(
                episodeUri = displayedEpisode.uri,
                timeElapsed = if (isActive) playerEpisode.timeElapsed else savedPosition,
                bufferedPosition = if (isActive) playerEpisode.bufferedPosition else Duration.ZERO,
                episodeDuration = if (isActive) {
                    playerEpisode.duration.takeIf { it > Duration.ZERO } ?: displayedEpisode.duration
                } else {
                    displayedEpisode.duration
                },
                onSeekingStarted = playerControlActions.onSeekingStarted,
                onSeekingFinished = playerControlActions.onSeekingFinished,
            )
            Spacer(modifier = Modifier.height(12.dp))
            PlayerButtons(
                hasNext = isActive && playerEpisode.queue.isNotEmpty(),
                isPlaying = isActive && playerEpisode.isPlaying,
                isBuffering = isActive && playerEpisode.isBuffering,
                controlsEnabled = isActive,
                onPlayPress = playerControlActions.onPlayPress,
                onPausePress = playerControlActions.onPausePress,
                onAdvanceBy = playerControlActions.onAdvanceBy,
                onRewindBy = playerControlActions.onRewindBy,
                onNext = playerControlActions.onNext,
                onPrevious = playerControlActions.onPrevious,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            PlayerSecondaryControls(
                playbackSpeed = playerEpisode.playbackSpeed,
                skipSilenceEnabled = playerEpisode.skipSilenceEnabled,
                sleepTimerRemaining = playerEpisode.sleepTimerRemaining,
                queueCount = playerEpisode.queue.size,
                hasNotes = displayedEpisode.summary.isNotBlank(),
                onOpenSpeed = onOpenSpeed,
                onOpenSleepTimer = onOpenSleepTimer,
                onOpenQueue = onOpenQueue,
                onOpenNotes = onOpenNotes,
            )
            Spacer(modifier = Modifier.weight(0.5f))
        }
    }
}

@Composable
private fun PlayerContentTableTopTop(uiState: PlayerUiState, modifier: Modifier = Modifier) {
    val episode = uiState.displayedEpisode ?: return
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalGradientScrim(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                startYPercentage = 1f,
                endYPercentage = 0f,
            )
            .windowInsetsPadding(
                WindowInsets.systemBars.only(
                    WindowInsetsSides.Horizontal + WindowInsetsSides.Top,
                ),
            )
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PlayerImage(episode.podcastImageUrl)
    }
}

@Composable
private fun PlayerContentTableTopBottom(
    uiState: PlayerUiState,
    onBackPress: () -> Unit,
    onAddToQueue: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenSpeed: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onShareEpisode: () -> Unit,
    playerControlActions: PlayerControlActions,
    modifier: Modifier = Modifier,
) {
    val episodePlayerState = uiState.episodePlayerState
    val episode = uiState.displayedEpisode ?: return
    val isActive = uiState.isViewingActiveEpisode
    Column(
        modifier = modifier
            .windowInsetsPadding(
                WindowInsets.systemBars.only(
                    WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom,
                ),
            )
            .padding(horizontal = 32.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TopAppBar(
            queueCount = episodePlayerState.queue.size,
            onBackPress = onBackPress,
            onAddToQueue = onAddToQueue,
            onOpenQueue = onOpenQueue,
            onShareEpisode = onShareEpisode,
        )
        PodcastDescription(
            title = episode.title,
            podcastName = episode.podcastName,
        )
        Spacer(modifier = Modifier.weight(0.5f))
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(10f),
        ) {
            PlayerButtons(
                hasNext = isActive && episodePlayerState.queue.isNotEmpty(),
                isPlaying = isActive && episodePlayerState.isPlaying,
                isBuffering = isActive && episodePlayerState.isBuffering,
                controlsEnabled = isActive,
                onPlayPress = playerControlActions.onPlayPress,
                onPausePress = playerControlActions.onPausePress,
                onAdvanceBy = playerControlActions.onAdvanceBy,
                onRewindBy = playerControlActions.onRewindBy,
                onNext = playerControlActions.onNext,
                onPrevious = playerControlActions.onPrevious,
                modifier = Modifier.padding(top = 8.dp),
            )
            PlayerSlider(
                episodeUri = episode.uri,
                timeElapsed = if (isActive) episodePlayerState.timeElapsed else Duration.ZERO,
                bufferedPosition = if (isActive) episodePlayerState.bufferedPosition else Duration.ZERO,
                episodeDuration = if (isActive) {
                    episodePlayerState.duration.takeIf { it > Duration.ZERO } ?: episode.duration
                } else {
                    episode.duration
                },
                onSeekingStarted = playerControlActions.onSeekingStarted,
                onSeekingFinished = playerControlActions.onSeekingFinished,
            )
            PlayerSecondaryControls(
                playbackSpeed = episodePlayerState.playbackSpeed,
                sleepTimerRemaining = episodePlayerState.sleepTimerRemaining,
                queueCount = episodePlayerState.queue.size,
                onOpenSpeed = onOpenSpeed,
                onOpenSleepTimer = onOpenSleepTimer,
                onOpenQueue = onOpenQueue,
            )
        }
    }
}

@Composable
private fun PlayerContentBookStart(uiState: PlayerUiState, modifier: Modifier = Modifier) {
    val episode = uiState.displayedEpisode ?: return
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 40.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PodcastInformation(
            title = episode.title,
            name = episode.podcastName,
            summary = episode.summary,
        )
    }
}

@Composable
private fun PlayerContentBookEnd(
    uiState: PlayerUiState,
    onOpenQueue: () -> Unit,
    onOpenSpeed: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    playerControlActions: PlayerControlActions,
    modifier: Modifier = Modifier,
) {
    val episodePlayerState = uiState.episodePlayerState
    val episode = uiState.displayedEpisode ?: return
    val isActive = uiState.isViewingActiveEpisode
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceAround,
    ) {
        PlayerImage(
            podcastImageUrl = episode.podcastImageUrl,
            modifier = Modifier
                .padding(vertical = 16.dp)
                .weight(1f),
        )
        PlayerSlider(
            episodeUri = episode.uri,
            timeElapsed = if (isActive) episodePlayerState.timeElapsed else Duration.ZERO,
            bufferedPosition = if (isActive) episodePlayerState.bufferedPosition else Duration.ZERO,
            episodeDuration = if (isActive) {
                episodePlayerState.duration.takeIf { it > Duration.ZERO } ?: episode.duration
            } else {
                episode.duration
            },
            onSeekingStarted = playerControlActions.onSeekingStarted,
            onSeekingFinished = playerControlActions.onSeekingFinished,
        )
        PlayerButtons(
            hasNext = isActive && episodePlayerState.queue.isNotEmpty(),
            isPlaying = isActive && episodePlayerState.isPlaying,
            isBuffering = isActive && episodePlayerState.isBuffering,
            controlsEnabled = isActive,
            onPlayPress = playerControlActions.onPlayPress,
            onPausePress = playerControlActions.onPausePress,
            onAdvanceBy = playerControlActions.onAdvanceBy,
            onRewindBy = playerControlActions.onRewindBy,
            onNext = playerControlActions.onNext,
            onPrevious = playerControlActions.onPrevious,
            modifier = Modifier.padding(vertical = 8.dp),
        )
        PlayerSecondaryControls(
            playbackSpeed = episodePlayerState.playbackSpeed,
            sleepTimerRemaining = episodePlayerState.sleepTimerRemaining,
            queueCount = episodePlayerState.queue.size,
            onOpenSpeed = onOpenSpeed,
            onOpenSleepTimer = onOpenSleepTimer,
            onOpenQueue = onOpenQueue,
        )
    }
}

@Composable
private fun TopAppBar(
    queueCount: Int,
    onBackPress: () -> Unit,
    onAddToQueue: () -> Unit,
    onOpenQueue: () -> Unit,
    onShareEpisode: () -> Unit,
    isPlayed: Boolean = false,
    onTogglePlayed: (() -> Unit)? = null,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(Modifier.fillMaxWidth()) {
        IconButton(onClick = onBackPress) {
            Icon(
                painterResource(id = R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.cd_back),
            )
        }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onAddToQueue) {
            Icon(
                painterResource(id = R.drawable.ic_playlist_add),
                contentDescription = stringResource(R.string.cd_add),
            )
        }
        Box {
            IconButton(onClick = { menuExpanded = true }) {
                Icon(
                    painterResource(id = R.drawable.ic_more_vert),
                    contentDescription = stringResource(R.string.cd_more),
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.queue_title, queueCount)) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_queue_music),
                            contentDescription = null,
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onOpenQueue()
                    },
                )
                if (onTogglePlayed != null) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                stringResource(
                                    if (isPlayed) R.string.mark_as_unplayed else R.string.mark_as_played,
                                ),
                            )
                        },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_check),
                                contentDescription = null,
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onTogglePlayed()
                        },
                    )
                }
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.share_episode)) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_share),
                            contentDescription = null,
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onShareEpisode()
                    },
                )
            }
        }
    }
}

@Composable
private fun NowPlayingBanner(title: String, isPlaying: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        ) {
            Icon(
                painter = painterResource(
                    id = if (isPlaying) R.drawable.ic_pause_circle else R.drawable.ic_play_circle,
                ),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = stringResource(R.string.now_playing_banner, title),
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlayerSecondaryControls(
    playbackSpeed: Duration,
    sleepTimerRemaining: Duration?,
    queueCount: Int,
    onOpenSpeed: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier,
    skipSilenceEnabled: Boolean = false,
    hasNotes: Boolean = false,
    onOpenNotes: () -> Unit = {},
) {
    val speedLabel = formatSpeed(playbackSpeed.toMillis() / 1000f)
    val timerLabel = sleepTimerRemaining?.takeIf { it > Duration.ZERO }?.formatString()
        ?: stringResource(R.string.sleep_timer)
    val queueLabel = if (queueCount > 0) {
        "${stringResource(R.string.view_queue)} ($queueCount)"
    } else {
        stringResource(R.string.view_queue)
    }

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        SecondaryControlPill(
            iconRes = R.drawable.ic_speed,
            label = speedLabel,
            active = abs((playbackSpeed.toMillis() / 1000f) - 1.0f) > 0.01f || skipSilenceEnabled,
            onClick = onOpenSpeed,
        )
        SecondaryControlPill(
            iconRes = R.drawable.ic_timer,
            label = timerLabel,
            active = sleepTimerRemaining != null && sleepTimerRemaining > Duration.ZERO,
            onClick = onOpenSleepTimer,
        )
        SecondaryControlPill(
            iconRes = R.drawable.ic_queue_music,
            label = queueLabel,
            active = queueCount > 0,
            onClick = onOpenQueue,
        )
        if (hasNotes) {
            SecondaryControlPill(
                iconRes = R.drawable.ic_library_music,
                label = stringResource(R.string.show_notes),
                active = false,
                onClick = onOpenNotes,
            )
        }
    }
}

@Composable
private fun SecondaryControlPill(iconRes: Int, label: String, active: Boolean, onClick: () -> Unit) {
    val containerColor = if (active) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = if (active) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor,
        contentColor = contentColor,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SpeedBottomSheet(
    currentSpeed: Float,
    onSelectSpeed: (Float) -> Unit,
    onDismissRequest: () -> Unit,
    podcastName: String? = null,
    skipSilenceEnabled: Boolean = false,
    onToggleSkipSilence: (Boolean) -> Unit = {},
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = stringResource(R.string.playback_speed),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (!podcastName.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.speed_saved_for_podcast, podcastName),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            PlaybackSpeedOptions.forEach { speed ->
                val selected = abs(speed - currentSpeed) < 0.05f
                SelectableSheetOption(
                    label = formatSpeed(speed),
                    selected = selected,
                    onClick = { onSelectSpeed(speed) },
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleSkipSilence(!skipSilenceEnabled) }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.skip_silence),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.skip_silence_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = skipSilenceEnabled,
                    onCheckedChange = onToggleSkipSilence,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SleepTimerBottomSheet(remaining: Duration?, onSelectTimer: (Duration?) -> Unit, onDismissRequest: () -> Unit) {
    val isTimerActive = remaining != null && remaining > Duration.ZERO
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.sleep_timer),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (isTimerActive) {
                    Text(
                        text = remaining.formatString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            SelectableSheetOption(
                label = stringResource(R.string.sleep_timer_off),
                selected = !isTimerActive,
                onClick = { onSelectTimer(null) },
            )
            SleepTimerMinutesOptions.forEach { minutes ->
                SelectableSheetOption(
                    label = stringResource(R.string.sleep_timer_minutes, minutes),
                    selected = false,
                    onClick = { onSelectTimer(Duration.ofMinutes(minutes.toLong())) },
                )
            }
        }
    }
}

@Composable
private fun SelectableSheetOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )
        if (selected) {
            Icon(
                painter = painterResource(id = R.drawable.ic_check),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun PlayerImage(podcastImageUrl: String, modifier: Modifier = Modifier, imageModifier: Modifier = Modifier) {
    PodcastImage(
        podcastImageUrl = podcastImageUrl,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .sizeIn(maxWidth = 500.dp, maxHeight = 500.dp)
            .aspectRatio(1f)
            .clip(MaterialTheme.shapes.medium),
        imageModifier = imageModifier,
    )
}

@Composable
private fun PodcastDescription(title: String, podcastName: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.headlineSmall,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = podcastName,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun PodcastInformation(
    title: String,
    name: String,
    summary: String,
    modifier: Modifier = Modifier,
    titleTextStyle: TextStyle = MaterialTheme.typography.headlineLarge,
    nameTextStyle: TextStyle = MaterialTheme.typography.displaySmall,
) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = name,
            style = nameTextStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = title,
            style = titleTextStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        HtmlTextContainer(text = summary) {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = LocalContentColor.current,
            )
        }
    }
}

fun formatSpeed(speed: Float): String {
    val formatted = if (abs(speed - speed.toInt()) < 0.01f) {
        speed.toInt().toString()
    } else {
        speed.toString().trimEnd('0').trimEnd('.')
    }
    return "${formatted}x"
}

fun Duration.formatString(): String {
    val totalSeconds = this.seconds.coerceAtLeast(0L)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val secondsLeft = totalSeconds % 60
    return if (hours > 0) {
        val mm = minutes.toString().padStart(2, '0')
        val ss = secondsLeft.toString().padStart(2, '0')
        "$hours:$mm:$ss"
    } else {
        val mm = minutes.toString().padStart(2, '0')
        val ss = secondsLeft.toString().padStart(2, '0')
        "$mm:$ss"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShowNotesBottomSheet(episode: PlayerEpisode, onDismissRequest: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = episode.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            val duration = episode.duration
            val metaText = if (duration != null && duration > Duration.ZERO) {
                stringResource(
                    R.string.episode_date_duration,
                    ShowNotesDateFormatter.format(episode.published),
                    duration.toMinutes().toInt(),
                )
            } else {
                episode.podcastName
            }
            Text(
                text = "${episode.podcastName} • $metaText",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                HtmlTextContainer(text = episode.summary) { formatted ->
                    Text(
                        text = formatted,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private val ShowNotesDateFormatter by lazy {
    DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
}

internal fun computeSliderFractions(positionMs: Long, bufferedMs: Long, durationMs: Long): Pair<Float, Float> {
    if (durationMs <= 0L) return 0f to 0f
    val active = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    val buffered = (bufferedMs.toFloat() / durationMs.toFloat()).coerceIn(active, 1f)
    return active to buffered
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerSlider(
    episodeUri: String,
    timeElapsed: Duration,
    bufferedPosition: Duration,
    episodeDuration: Duration?,
    onSeekingStarted: () -> Unit,
    onSeekingFinished: (newElapsed: Duration) -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        var isSeeking by remember(episodeUri) { mutableStateOf(false) }
        var seekingPositionMs by remember(episodeUri) { mutableStateOf(0L) }
        val maxDurationMs = (episodeDuration?.toMillis() ?: 0L).coerceAtLeast(0L)
        val hasDuration = maxDurationMs > 0L
        val currentMs = if (isSeeking) seekingPositionMs else timeElapsed.toMillis().coerceAtLeast(0L)
        val displayPosition = Duration.ofMillis(currentMs)
        val (activeFraction, bufferedFraction) = computeSliderFractions(
            positionMs = currentMs,
            bufferedMs = bufferedPosition.toMillis(),
            durationMs = maxDurationMs,
        )
        val durationLabel = if (hasDuration) {
            Duration.ofMillis(maxDurationMs).formatString()
        } else {
            "--:--"
        }

        val activeColor = MaterialTheme.colorScheme.primary
        val bufferedColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)
        val inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)
        val interactionSource = remember(episodeUri) { MutableInteractionSource() }
        val sliderState = remember(episodeUri) {
            SliderState(value = activeFraction)
        }
        sliderState.value = activeFraction

        Slider(
            state = sliderState,
            enabled = hasDuration,
            interactionSource = interactionSource,
            onValueChange = { fraction ->
                if (!hasDuration) return@Slider
                if (!isSeeking) {
                    isSeeking = true
                    onSeekingStarted()
                }
                seekingPositionMs = (fraction.coerceIn(0f, 1f) * maxDurationMs.toFloat()).toLong()
            },
            onValueChangeFinished = {
                if (!hasDuration) return@Slider
                val target = Duration.ofMillis(seekingPositionMs)
                isSeeking = false
                onSeekingFinished(target)
            },
            thumb = {
                val thumbSize = if (isSeeking) 18.dp else 14.dp
                Box(
                    modifier = Modifier
                        .size(thumbSize)
                        .clip(CircleShape)
                        .background(if (hasDuration) activeColor else activeColor.copy(alpha = 0.5f)),
                )
            },
            track = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(inactiveColor),
                ) {
                    if (bufferedFraction > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fraction = bufferedFraction)
                                .clip(RoundedCornerShape(50))
                                .background(bufferedColor),
                        )
                    }
                    if (activeFraction > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fraction = activeFraction)
                                .clip(RoundedCornerShape(50))
                                .background(activeColor),
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = displayPosition.formatString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = durationLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PlayerButtons(
    hasNext: Boolean,
    isPlaying: Boolean,
    onPlayPress: () -> Unit,
    onPausePress: () -> Unit,
    onAdvanceBy: (Duration) -> Unit,
    onRewindBy: (Duration) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    modifier: Modifier = Modifier,
    isBuffering: Boolean = false,
    controlsEnabled: Boolean = true,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        ToggleButton(
            checked = isPlaying,
            onCheckedChange = {
                if (isPlaying) onPausePress() else onPlayPress()
            },
            colors = ToggleButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = MaterialTheme.colorScheme.primary,
                disabledContentColor = MaterialTheme.colorScheme.onPrimary,
                checkedContainerColor = MaterialTheme.colorScheme.tertiary,
                checkedContentColor = MaterialTheme.colorScheme.onTertiary,
            ),
            shapes = ToggleButtonShapes(
                shape = RoundedCornerShape(44.dp),
                pressedShape = RoundedCornerShape(if (isPlaying) 44.dp else 24.dp),
                checkedShape = RoundedCornerShape(24.dp),
            ),
            modifier = Modifier
                .width(148.dp)
                .height(88.dp),
        ) {
            if (isBuffering) {
                CircularProgressIndicator(
                    modifier = Modifier.size(36.dp),
                    color = LocalContentColor.current,
                    strokeWidth = 3.dp,
                )
            } else {
                Icon(
                    painterResource(id = if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play_arrow),
                    modifier = Modifier.size(44.dp),
                    contentDescription = stringResource(if (isPlaying) R.string.cd_pause else R.string.cd_play),
                )
            }
        }
        ButtonGroup(
            overflowIndicator = {},
            modifier = Modifier.padding(top = 20.dp, bottom = 8.dp, start = 8.dp, end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val skipButtonsModifier = Modifier
                .width(56.dp)
                .height(56.dp)
            val rewindFastForwardButtonsModifier = Modifier.size(56.dp)
            val interactionSources = List(4) { MutableInteractionSource() }

            customItem(
                buttonGroupContent = {
                    IconButton(
                        onClick = onPrevious,
                        modifier = skipButtonsModifier.animateWidth(interactionSource = interactionSources[0]),
                        shape = RoundedCornerShape(50.dp),
                        colors = IconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f),
                            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                        ),
                        interactionSource = interactionSources[0],
                        enabled = controlsEnabled,
                    ) {
                        Icon(
                            painterResource(id = R.drawable.ic_skip_previous),
                            contentDescription = stringResource(R.string.cd_skip_previous),
                        )
                    }
                },
                menuContent = { },
            )

            customItem(
                buttonGroupContent = {
                    IconButton(
                        onClick = { onRewindBy(Duration.ofSeconds(10)) },
                        modifier = rewindFastForwardButtonsModifier.animateWidth(interactionSource = interactionSources[1]),
                        shape = RoundedCornerShape(15.dp),
                        colors = IconButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f),
                            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                        ),
                        interactionSource = interactionSources[1],
                        enabled = controlsEnabled,
                    ) {
                        Icon(
                            painterResource(id = R.drawable.ic_replay_10),
                            contentDescription = stringResource(R.string.cd_replay10),
                        )
                    }
                },
                menuContent = { },
            )

            customItem(
                buttonGroupContent = {
                    IconButton(
                        onClick = { onAdvanceBy(Duration.ofSeconds(10)) },
                        modifier = rewindFastForwardButtonsModifier.animateWidth(interactionSource = interactionSources[2]),
                        shape = RoundedCornerShape(15.dp),
                        colors = IconButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f),
                            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                        ),
                        interactionSource = interactionSources[2],
                        enabled = controlsEnabled,
                    ) {
                        Icon(
                            painterResource(id = R.drawable.ic_forward_10),
                            contentDescription = stringResource(R.string.cd_forward10),
                        )
                    }
                },
                menuContent = { },
            )

            customItem(
                buttonGroupContent = {
                    IconButton(
                        onClick = onNext,
                        modifier = skipButtonsModifier.animateWidth(interactionSource = interactionSources[3]),
                        shape = RoundedCornerShape(50.dp),
                        colors = IconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f),
                            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                        ),
                        interactionSource = interactionSources[3],
                        enabled = controlsEnabled && hasNext,
                    ) {
                        Icon(
                            painterResource(id = R.drawable.ic_skip_next),
                            contentDescription = stringResource(R.string.cd_skip_next),
                        )
                    }
                },
                menuContent = { },
            )
        }
    }
}

@Composable
private fun FullScreenLoading(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .wrapContentSize(Alignment.Center),
    ) {
        CircularProgressIndicator()
    }
}

@Preview
@Composable
fun TopAppBarPreview() {
    GalepodTheme {
        TopAppBar(
            queueCount = 2,
            onBackPress = {},
            onAddToQueue = {},
            onOpenQueue = {},
            onShareEpisode = {},
        )
    }
}

@Preview
@Composable
fun PlayerButtonsPreview() {
    GalepodTheme {
        PlayerButtons(
            hasNext = false,
            isPlaying = true,
            onPlayPress = {},
            onPausePress = {},
            onAdvanceBy = {},
            onRewindBy = {},
            onNext = {},
            onPrevious = {},
        )
    }
}

@DevicePreviews
@Composable
fun PlayerScreenPreview() {
    GalepodTheme {
        BoxWithConstraints {
            PlayerScreen(
                PlayerUiState(
                    displayedEpisode = PlayerEpisode(
                        title = "Title",
                        duration = Duration.ofHours(2),
                        podcastName = "Podcast",
                    ),
                    isViewingActiveEpisode = true,
                    episodePlayerState = EpisodePlayerState(
                        currentEpisode = PlayerEpisode(
                            title = "Title",
                            duration = Duration.ofHours(2),
                            podcastName = "Podcast",
                        ),
                        isPlaying = false,
                        queue = listOf(
                            PlayerEpisode(uri = "q1"),
                            PlayerEpisode(uri = "q2"),
                            PlayerEpisode(uri = "q3"),
                        ),
                    ),
                ),
                displayFeatures = emptyList(),
                windowSizeClass = WindowSizeClass.BREAKPOINTS_V1.computeWindowSizeClass(maxWidth.value, maxHeight.value),
                onBackPress = { },
                onAddToQueue = {},
                onErrorShown = {},
                playerControlActions = PlayerControlActions(
                    onPlayPress = {},
                    onPausePress = {},
                    onAdvanceBy = {},
                    onRewindBy = {},
                    onSeekingStarted = {},
                    onSeekingFinished = {},
                    onNext = {},
                    onPrevious = {},
                ),
            )
        }
    }
}
