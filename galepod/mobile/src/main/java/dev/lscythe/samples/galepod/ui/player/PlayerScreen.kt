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
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.layout.DisplayFeature
import androidx.window.layout.FoldingFeature
import com.google.accompanist.adaptive.HorizontalTwoPaneStrategy
import com.google.accompanist.adaptive.TwoPane
import com.google.accompanist.adaptive.VerticalTwoPaneStrategy
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.core.player.EpisodePlayerState
import dev.lscythe.samples.galepod.core.player.model.PlayerEpisode
import dev.lscythe.samples.galepod.designsystem.component.PodcastImage
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import dev.lscythe.samples.galepod.designsystem.theme.GalepodType
import dev.lscythe.samples.galepod.ui.LocalAnimatedVisibilityScope
import dev.lscythe.samples.galepod.ui.LocalSharedTransitionScope
import dev.lscythe.samples.galepod.ui.shared.GalepodSnackbarHost
import dev.lscythe.samples.galepod.ui.shared.PLAYER_ARTWORK_SHARED_KEY
import dev.lscythe.samples.galepod.ui.shared.PLAYER_CONTAINER_SHARED_KEY
import dev.lscythe.samples.galepod.ui.shared.SockSize
import dev.lscythe.samples.galepod.ui.shared.Spinner
import dev.lscythe.samples.galepod.ui.shared.episodeArtworkSharedKey
import dev.lscythe.samples.galepod.ui.shared.linesUnlessLargeText
import dev.lscythe.samples.galepod.ui.tooling.DevicePreviews
import dev.lscythe.samples.galepod.util.isBookPosture
import dev.lscythe.samples.galepod.util.isSeparatingPosture
import dev.lscythe.samples.galepod.util.isTableTopPosture
import dev.lscythe.samples.galepod.util.shareEpisode
import java.time.Duration
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PlayerScreen(displayFeatures: List<DisplayFeature>, onBackPress: () -> Unit, viewModel: PlayerViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PlayerScreen(
        uiState = uiState,
        displayFeatures = displayFeatures,
        onErrorShown = viewModel::onErrorShown,
        actions = PlayerControlActions(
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
            onAddToQueue = viewModel::onAddToQueue,
            onSwitchToActiveEpisode = viewModel::onSwitchToActiveEpisode,
            onBack = onBackPress,
        ),
    )
}

@Composable
private fun PlayerScreen(
    uiState: PlayerUiState,
    displayFeatures: List<DisplayFeature>,
    onErrorShown: () -> Unit,
    actions: PlayerControlActions,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val addedToQueue = stringResource(R.string.episode_added_to_your_queue)
    val snackbarHostState = remember { SnackbarHostState() }
    var openSheet by rememberSaveable { mutableStateOf<PlayerSheet?>(null) }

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
            actions.onBack()
        }
    }

    Box(
        modifier
            .fillMaxSize()
            .then(if (uiState.isViewingActiveEpisode) playerContainerTransition() else Modifier)
            .background(GalepodTheme.colors.sky),
    ) {
        if (displayedEpisode != null) {
            PlayerContent(
                uiState = uiState,
                episode = displayedEpisode,
                displayFeatures = displayFeatures,
                actions = actions.copy(
                    onAddToQueue = {
                        coroutineScope.launch { snackbarHostState.showSnackbar(addedToQueue) }
                        actions.onAddToQueue()
                    },
                    onShare = {
                        shareEpisode(
                            context = context,
                            title = displayedEpisode.title,
                            podcastName = displayedEpisode.podcastName,
                            audioUrl = displayedEpisode.mediaUrls.firstOrNull(),
                        )
                    },
                    onOpenSheet = { openSheet = it },
                ),
            )
        } else {
            Spinner(
                color = if (isSystemInDarkTheme()) GalepodTheme.colors.signal else GalepodTheme.colors.text,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(48.dp),
            )
        }
        GalepodSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 14.dp),
        )
    }

    PlayerSheets(openSheet, uiState, actions, onDismiss = { openSheet = null })
}

@Composable
private fun playerContainerTransition(): Modifier {
    val sharedTransitionScope = LocalSharedTransitionScope.current ?: return Modifier
    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current ?: return Modifier
    return with(sharedTransitionScope) {
        Modifier.sharedBounds(
            sharedContentState = rememberSharedContentState(key = PLAYER_CONTAINER_SHARED_KEY),
            animatedVisibilityScope = animatedVisibilityScope,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(160)),
            boundsTransform = { _, _ -> tween(320, easing = FastOutSlowInEasing) },
            resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.FillWidth, Alignment.TopCenter),
            clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(0.dp)),
        )
    }
}

private class PlayerDimensions(
    val cover: Dp,
    val coverRadius: Dp,
    val titleStyle: TextStyle,
    val sock: SockSize,
    val columnWidth: Dp = Dp.Infinity,
    val sidePadding: Dp = 0.dp,
    val bottomPadding: Dp = 28.dp,
    val maxGap: Dp = Dp.Infinity,
    val controlsWidth: Dp = 420.dp,
    val nameStyle: TextStyle = GalepodType.playerPodcastTablet,
)

private fun uprightDimensions(width: Dp, showsPill: Boolean) = when {
    width < 600.dp -> PlayerDimensions(
        cover = if (showsPill) 226.dp else 272.dp,
        coverRadius = 24.dp,
        titleStyle = GalepodType.playerTitlePhone,
        sock = SockSize.Phone,
        sidePadding = 20.dp,
        bottomPadding = 26.dp,
        nameStyle = GalepodType.playerPodcast,
    )

    width < 700.dp -> PlayerDimensions(
        cover = 400.dp,
        coverRadius = 32.dp,
        titleStyle = GalepodType.playerTitleSmallTablet,
        sock = SockSize.SmallTablet,
        sidePadding = 40.dp,
        bottomPadding = 44.dp,
        maxGap = 28.dp,
    )

    else -> PlayerDimensions(
        cover = 460.dp,
        coverRadius = 32.dp,
        titleStyle = GalepodType.playerTitleTablet,
        sock = SockSize.Upright,
        columnWidth = 560.dp,
        sidePadding = 40.dp,
        bottomPadding = 48.dp,
        maxGap = 32.dp,
    )
}

private fun wideDimensions(windowHeight: Dp) = PlayerDimensions(
    cover = if (windowHeight < 760.dp) 264.dp else 330.dp,
    coverRadius = 28.dp,
    titleStyle = GalepodType.playerTitleWide,
    sock = SockSize.Wide,
    columnWidth = 520.dp,
    maxGap = 22.dp,
    controlsWidth = 400.dp,
)

private val HalfFoldedDimensions = PlayerDimensions(
    cover = 340.dp,
    coverRadius = 28.dp,
    titleStyle = GalepodType.playerTitleHalfFolded,
    sock = SockSize.HalfFolded,
    sidePadding = 36.dp,
    bottomPadding = 20.dp,
    nameStyle = GalepodType.playerPodcast,
)

@Composable
private fun PlayerContent(
    uiState: PlayerUiState,
    episode: PlayerEpisode,
    displayFeatures: List<DisplayFeature>,
    actions: PlayerControlActions,
) {
    val window = LocalWindowInfo.current.containerDpSize
    val fold = displayFeatures.filterIsInstance<FoldingFeature>().firstOrNull()
    val isSplitByFold = isTableTopPosture(fold) || isBookPosture(fold) || isSeparatingPosture(fold)
    when {
        isSplitByFold && fold?.orientation == FoldingFeature.Orientation.HORIZONTAL ->
            HalfFoldedPlayer(uiState, episode, displayFeatures, actions)

        isSplitByFold || window.width >= 840.dp -> WidePlayer(uiState, episode, displayFeatures, window, actions)

        else -> UprightPlayer(uiState, episode, window, actions)
    }
}

@Composable
private fun UprightPlayer(uiState: PlayerUiState, episode: PlayerEpisode, window: DpSize, actions: PlayerControlActions) {
    val dimensions = uprightDimensions(window.width, showsPill = uiState.otherEpisodePlaying != null)
    val isPhone = window.width < 600.dp
    Column(Modifier.windowInsetsPadding(topAndSides(minTop = if (isPhone) 0.dp else 20.dp))) {
        PlayerTopBar(uiState, actions, Modifier.padding(horizontal = if (isPhone) 0.dp else 20.dp))
        ScrollingPlayerColumn(uiState, episode, dimensions, actions) {
            EpisodeHeading(episode, dimensions)
            PlayerProgressBar(uiState, actions.onSeekingStarted, actions.onSeekingFinished, size = dimensions.sock)
            PlayerButtons(uiState, actions, Modifier.controlsWidth(dimensions))
            PlayerTools(uiState, actions.onOpenSheet)
        }
    }
}

@Composable
private fun WidePlayer(
    uiState: PlayerUiState,
    episode: PlayerEpisode,
    displayFeatures: List<DisplayFeature>,
    window: DpSize,
    actions: PlayerControlActions,
) {
    val dimensions = wideDimensions(window.height)
    Column(Modifier.windowInsetsPadding(topAndSides(minTop = 20.dp))) {
        PlayerTopBar(uiState, actions, Modifier.padding(horizontal = 20.dp))
        TwoPane(
            first = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(22.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .windowInsetsPadding(bottomInset(dimensions.bottomPadding))
                        .padding(start = 40.dp, top = 16.dp, end = 20.dp)
                        .wrapContentWidth(Alignment.Start)
                        .widthIn(max = 520.dp),
                ) {
                    EpisodeHeading(episode, dimensions)
                    if (uiState.hasNotes) {
                        EpisodeNotes(episode.summary, GalepodType.notesWide, GalepodTheme.colors.text)
                    }
                }
            },
            second = {
                Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.padding(start = 20.dp, end = 40.dp)) {
                    ScrollingPlayerColumn(uiState, episode, dimensions, actions) {
                        PlayerProgressBar(uiState, actions.onSeekingStarted, actions.onSeekingFinished, size = dimensions.sock)
                        PlayerButtons(uiState, actions, Modifier.controlsWidth(dimensions))
                        PlayerTools(uiState, actions.onOpenSheet, hasNotes = false)
                    }
                }
            },
            strategy = HorizontalTwoPaneStrategy(splitFraction = 0.5f),
            displayFeatures = displayFeatures,
        )
    }
}

@Composable
private fun HalfFoldedPlayer(
    uiState: PlayerUiState,
    episode: PlayerEpisode,
    displayFeatures: List<DisplayFeature>,
    actions: PlayerControlActions,
) {
    val dimensions = HalfFoldedDimensions
    TwoPane(
        first = {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(topAndSides(minTop = 16.dp))
                    .padding(bottom = 16.dp),
            ) {
                PlayerCover(
                    uiState = uiState,
                    episode = episode,
                    radius = dimensions.coverRadius,
                    modifier = Modifier
                        .widthIn(max = dimensions.cover)
                        .aspectRatio(1f),
                )
            }
        },
        second = {
            Column(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) {
                HorizontalDivider(thickness = Dp.Hairline, color = GalepodTheme.colors.textQuietOnSky)
                PlayerTopBar(uiState, actions, Modifier.padding(start = 16.dp, top = 6.dp, end = 16.dp), hasNotesInMenu = true)
                ScrollingPlayerColumn(uiState, episode, dimensions, actions, hasCover = false) {
                    EpisodeHeading(episode, dimensions)
                    PlayerButtons(uiState, actions, Modifier.controlsWidth(dimensions))
                    PlayerProgressBar(uiState, actions.onSeekingStarted, actions.onSeekingFinished, size = dimensions.sock)
                    PlayerTools(uiState, actions.onOpenSheet, hasNotes = false)
                }
            }
        },
        strategy = VerticalTwoPaneStrategy(splitFraction = 0.5f),
        displayFeatures = displayFeatures,
    )
}

@Composable
private fun ScrollingPlayerColumn(
    uiState: PlayerUiState,
    episode: PlayerEpisode,
    dimensions: PlayerDimensions,
    actions: PlayerControlActions,
    hasCover: Boolean = true,
    content: @Composable () -> Unit,
) {
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(bottomInset(dimensions.bottomPadding))
            .padding(horizontal = dimensions.sidePadding),
    ) {
        PlayerColumn(
            maxCover = if (hasCover) dimensions.cover else 0.dp,
            maxGap = dimensions.maxGap,
            top = {
                uiState.otherEpisodePlaying?.let { NowPlayingPill(it.title, actions.onSwitchToActiveEpisode) }
            },
            cover = { if (hasCover) PlayerCover(uiState, episode, dimensions.coverRadius) },
            modifier = Modifier
                .widthIn(max = dimensions.columnWidth)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            content = content,
        )
    }
}

private fun Modifier.controlsWidth(dimensions: PlayerDimensions) = widthIn(max = dimensions.controlsWidth).fillMaxWidth()

@Composable
private fun topAndSides(minTop: Dp): WindowInsets =
    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal).union(WindowInsets(top = minTop))

@Composable
private fun bottomInset(minBottom: Dp): WindowInsets =
    WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom).union(WindowInsets(bottom = minBottom))

@Composable
private fun PlayerCover(uiState: PlayerUiState, episode: PlayerEpisode, radius: Dp, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(radius)
    PodcastImage(
        podcastImageUrl = episode.podcastImageUrl,
        contentDescription = null,
        modifier = modifier.clip(shape),
        imageModifier = coverTransition(
            key = if (uiState.isViewingActiveEpisode) PLAYER_ARTWORK_SHARED_KEY else episodeArtworkSharedKey(episode.uri),
            shape = shape,
        ),
    )
}

@Composable
private fun coverTransition(key: String, shape: RoundedCornerShape): Modifier {
    val sharedTransitionScope = LocalSharedTransitionScope.current ?: return Modifier
    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current ?: return Modifier
    return with(sharedTransitionScope) {
        Modifier.sharedElement(
            sharedContentState = rememberSharedContentState(key = key),
            animatedVisibilityScope = animatedVisibilityScope,
            boundsTransform = { _, _ -> tween(320, easing = FastOutSlowInEasing) },
            clipInOverlayDuringTransition = OverlayClip(shape),
            zIndexInOverlay = 1f,
        )
    }
}

@Composable
private fun EpisodeHeading(episode: PlayerEpisode, dimensions: PlayerDimensions) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = episode.podcastName,
            style = dimensions.nameStyle,
            color = GalepodTheme.colors.textQuietOnSky,
            maxLines = linesUnlessLargeText(1),
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = episode.title,
            style = dimensions.titleStyle,
            color = GalepodTheme.colors.text,
            maxLines = linesUnlessLargeText(3),
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.semantics { heading() },
        )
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
    val totalSeconds = seconds.coerceAtLeast(0L)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600 / 60).toString().padStart(2, '0')
    val seconds = (totalSeconds % 60).toString().padStart(2, '0')
    return if (hours > 0) "$hours:$minutes:$seconds" else "$minutes:$seconds"
}

internal fun computeSliderFractions(positionMs: Long, bufferedMs: Long, durationMs: Long): Pair<Float, Float> {
    if (durationMs <= 0L) return 0f to 0f
    val active = (positionMs.toFloat() / durationMs).coerceIn(0f, 1f)
    return active to (bufferedMs.toFloat() / durationMs).coerceIn(active, 1f)
}

@DevicePreviews
@Composable
private fun PlayerScreenPreview() {
    val episode = PlayerEpisode(
        title = "Finding a planet by its own shadow",
        duration = Duration.ofHours(2),
        podcastName = "Deep Field Notes",
    )
    GalepodTheme {
        PlayerScreen(
            uiState = PlayerUiState(
                displayedEpisode = episode,
                isViewingActiveEpisode = true,
                episodePlayerState = EpisodePlayerState(
                    currentEpisode = episode,
                    queue = listOf(PlayerEpisode(uri = "1"), PlayerEpisode(uri = "2")),
                ),
            ),
            displayFeatures = emptyList(),
            onErrorShown = {},
            actions = PlayerControlActions(),
        )
    }
}
