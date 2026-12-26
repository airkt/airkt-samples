/*
 * Copyright 2024 The Android Open Source Project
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

package dev.lscythe.samples.galepod.ui.podcast

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.EaseOutExpo
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonColors
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.core.domain.testing.PreviewEpisodes
import dev.lscythe.samples.galepod.core.domain.testing.PreviewPodcasts
import dev.lscythe.samples.galepod.core.model.EpisodeInfo
import dev.lscythe.samples.galepod.core.model.PodcastInfo
import dev.lscythe.samples.galepod.core.player.EpisodePlayerState
import dev.lscythe.samples.galepod.core.player.model.PlayerEpisode
import dev.lscythe.samples.galepod.designsystem.component.PodcastImage
import dev.lscythe.samples.galepod.designsystem.theme.Keyline1
import dev.lscythe.samples.galepod.player.EpisodeProgress
import dev.lscythe.samples.galepod.ui.shared.EpisodeListItem
import dev.lscythe.samples.galepod.ui.shared.Loading
import dev.lscythe.samples.galepod.ui.shared.MiniPlayerBar
import dev.lscythe.samples.galepod.ui.tooling.DevicePreviews
import dev.lscythe.samples.galepod.util.fullWidthItem
import kotlinx.coroutines.launch

@Composable
fun PodcastDetailsScreen(
    viewModel: PodcastDetailsViewModel,
    navigateToPlayer: (String?) -> Unit,
    navigateBack: () -> Unit,
    showBackButton: Boolean,
    showMiniPlayer: Boolean,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (val s = state) {
        is PodcastUiState.Loading -> {
            PodcastDetailsLoadingScreen(
                modifier = Modifier.fillMaxSize(),
            )
        }

        is PodcastUiState.Ready -> {
            PodcastDetailsScreen(
                podcast = s.podcast,
                episodes = s.episodes,
                isNotificationsEnabled = s.isNotificationsEnabled,
                playerState = s.playerState,
                episodeProgress = s.episodeProgress,
                toggleSubscribe = viewModel::toggleSubscribe,
                toggleNotifications = viewModel::toggleNotifications,
                onPlayOrToggleEpisode = viewModel::onPlayOrToggleEpisode,
                onTogglePlayPause = viewModel::onTogglePlayPause,
                onDismissMiniPlayer = viewModel::onDismissMiniPlayer,
                onQueueEpisode = viewModel::onQueueEpisode,
                onToggleEpisodePlayed = viewModel::onToggleEpisodePlayed,
                onPlayerErrorShown = viewModel::onPlayerErrorShown,
                navigateToPlayer = navigateToPlayer,
                navigateBack = navigateBack,
                showBackButton = showBackButton,
                showMiniPlayer = showMiniPlayer,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun PodcastDetailsLoadingScreen(modifier: Modifier = Modifier) {
    Loading(modifier = modifier)
}

@Composable
fun PodcastDetailsScreen(
    podcast: PodcastInfo,
    episodes: List<EpisodeInfo>,
    toggleSubscribe: (PodcastInfo) -> Unit,
    onQueueEpisode: (PlayerEpisode) -> Unit,
    navigateToPlayer: (String?) -> Unit,
    navigateBack: () -> Unit,
    showBackButton: Boolean,
    modifier: Modifier = Modifier,
    isNotificationsEnabled: Boolean = false,
    playerState: EpisodePlayerState = EpisodePlayerState(),
    episodeProgress: Map<String, EpisodeProgress> = emptyMap(),
    showMiniPlayer: Boolean = false,
    toggleNotifications: () -> Boolean = { false },
    onPlayOrToggleEpisode: (PlayerEpisode) -> Unit = {},
    onTogglePlayPause: () -> Unit = {},
    onDismissMiniPlayer: () -> Unit = {},
    onToggleEpisodePlayed: (EpisodeInfo, Boolean) -> Unit = { _, _ -> },
    onPlayerErrorShown: () -> Unit = {},
) {
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val snackBarText = stringResource(id = R.string.episode_added_to_your_queue)
    val notificationsEnabledText = stringResource(id = R.string.notifications_enabled)
    val notificationsDisabledText = stringResource(id = R.string.notifications_disabled)

    LaunchedEffect(playerState.errorMessage) {
        val message = playerState.errorMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onPlayerErrorShown()
        }
    }

    val hasMiniPlayer = showMiniPlayer && playerState.currentEpisode != null

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            if (showBackButton) {
                PodcastDetailsTopAppBar(
                    navigateBack = navigateBack,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = if (hasMiniPlayer) {
                    Modifier.padding(bottom = 76.dp)
                } else {
                    Modifier
                },
            )
        },
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
        ) {
            PodcastDetailsContent(
                podcast = podcast,
                episodes = episodes,
                isNotificationsEnabled = isNotificationsEnabled,
                currentEpisodeUri = playerState.currentEpisode?.uri,
                isPlaying = playerState.isPlaying,
                isBuffering = playerState.isBuffering,
                episodeProgress = episodeProgress,
                bottomPadding = if (hasMiniPlayer) 96.dp else 24.dp,
                toggleSubscribe = toggleSubscribe,
                onNotificationToggle = {
                    val enabled = toggleNotifications()
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                            if (enabled) notificationsEnabledText else notificationsDisabledText,
                        )
                    }
                },
                onEpisodeClick = { episode ->
                    val targetUri = if (playerState.currentEpisode?.uri == episode.uri) {
                        null
                    } else {
                        episode.uri
                    }
                    navigateToPlayer(targetUri)
                },
                onPlayClick = onPlayOrToggleEpisode,
                onToggleEpisodePlayed = onToggleEpisodePlayed,
                onQueueEpisode = {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(snackBarText)
                    }
                    onQueueEpisode(it)
                },
                modifier = Modifier.fillMaxSize(),
            )

            AnimatedVisibility(
                visible = hasMiniPlayer,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
            ) {
                MiniPlayerBar(
                    playerState = playerState,
                    onOpenPlayer = { navigateToPlayer(null) },
                    onTogglePlayPause = onTogglePlayPause,
                    onDismiss = onDismissMiniPlayer,
                    enableSharedTransition = showMiniPlayer,
                )
            }
        }
    }
}

@Composable
fun PodcastDetailsContent(
    podcast: PodcastInfo,
    episodes: List<EpisodeInfo>,
    toggleSubscribe: (PodcastInfo) -> Unit,
    onQueueEpisode: (PlayerEpisode) -> Unit,
    modifier: Modifier = Modifier,
    isNotificationsEnabled: Boolean = false,
    currentEpisodeUri: String? = null,
    isPlaying: Boolean = false,
    isBuffering: Boolean = false,
    episodeProgress: Map<String, EpisodeProgress> = emptyMap(),
    bottomPadding: androidx.compose.ui.unit.Dp = 24.dp,
    onEpisodeClick: (EpisodeInfo) -> Unit = {},
    onPlayClick: (PlayerEpisode) -> Unit = {},
    onToggleEpisodePlayed: (EpisodeInfo, Boolean) -> Unit = { _, _ -> },
    onNotificationToggle: () -> Unit = {},
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(362.dp),
        contentPadding = PaddingValues(bottom = bottomPadding),
        modifier = modifier.fillMaxSize(),
    ) {
        fullWidthItem(key = "podcast_header", contentType = "podcast_header") {
            PodcastDetailsHeaderItem(
                podcast = podcast,
                isNotificationsEnabled = isNotificationsEnabled,
                toggleSubscribe = toggleSubscribe,
                onNotificationToggle = onNotificationToggle,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        items(
            items = episodes,
            key = { it.uri },
            contentType = { "episode" },
        ) { episode ->
            val isCurrent = currentEpisodeUri == episode.uri
            EpisodeListItem(
                episode = episode,
                podcast = podcast,
                onClick = onEpisodeClick,
                onPlayClick = onPlayClick,
                onQueueEpisode = onQueueEpisode,
                isCurrent = isCurrent,
                isPlaying = isCurrent && isPlaying,
                isBuffering = isCurrent && isBuffering,
                progress = episodeProgress[episode.uri],
                onTogglePlayed = onToggleEpisodePlayed,
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem(),
                showPodcastImage = false,
                showSummary = true,
            )
        }
    }
}

@Composable
fun PodcastDetailsHeaderItem(
    podcast: PodcastInfo,
    toggleSubscribe: (PodcastInfo) -> Unit,
    modifier: Modifier = Modifier,
    isNotificationsEnabled: Boolean = false,
    onNotificationToggle: () -> Unit = {},
) {
    Box(
        modifier = modifier.padding(Keyline1),
    ) {
        Column {
            PodcastImage(
                modifier = Modifier
                    .size(280.dp)
                    .clip(MaterialTheme.shapes.large)
                    .align(Alignment.CenterHorizontally),
                podcastImageUrl = podcast.imageUrl,
                contentDescription = podcast.title,
            )
            Text(
                text = podcast.title,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.displayMedium,
                modifier = Modifier.padding(top = 16.dp),
            )
            PodcastDetailsDescription(
                podcast = podcast,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
            )
            PodcastDetailsHeaderItemButtons(
                isSubscribed = podcast.isSubscribed ?: false,
                isNotificationOn = isNotificationsEnabled,
                onClick = {
                    toggleSubscribe(podcast)
                },
                onNotificationToggle = onNotificationToggle,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun PodcastDetailsDescription(podcast: PodcastInfo, modifier: Modifier) {
    var isExpanded by remember { mutableStateOf(false) }
    var showSeeMore by remember { mutableStateOf(false) }
    Box(
        modifier = modifier.clickable {
            val nextExpanded = !isExpanded
            isExpanded = nextExpanded
            if (nextExpanded) showSeeMore = false
        },
    ) {
        Text(
            text = podcast.description,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = if (isExpanded) Int.MAX_VALUE else 3,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { result ->
                if (!isExpanded && result.hasVisualOverflow != showSeeMore) {
                    showSeeMore = result.hasVisualOverflow
                }
            },
            modifier = Modifier.animateContentSize(
                animationSpec = tween(
                    durationMillis = 200,
                    easing = EaseOutExpo,
                ),
            ),
        )
        if (showSeeMore) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .background(MaterialTheme.colorScheme.surface),
            ) {
                Text(
                    text = stringResource(id = R.string.see_more),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        textDecoration = TextDecoration.Underline,
                        fontWeight = FontWeight.Bold,
                    ),
                    modifier = Modifier.padding(start = 16.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PodcastDetailsHeaderItemButtons(
    isSubscribed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isNotificationOn: Boolean = false,
    onNotificationToggle: () -> Unit = {},
) {
    val interactionSource1 = remember { MutableInteractionSource() }
    val interactionSource2 = remember { MutableInteractionSource() }
    ButtonGroup(
        overflowIndicator = {},
        modifier = modifier,
    ) {
        customItem(
            buttonGroupContent = {
                ToggleButton(
                    checked = isSubscribed,
                    onCheckedChange = { onClick() },
                    colors = ToggleButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                        disabledContainerColor = MaterialTheme.colorScheme.inverseSurface,
                        disabledContentColor = MaterialTheme.colorScheme.surfaceVariant,
                        checkedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        checkedContentColor = MaterialTheme.colorScheme.secondary,
                    ),
                    shapes = ToggleButtonShapes(
                        shape = RoundedCornerShape(15.dp),
                        pressedShape = RoundedCornerShape(if (isSubscribed) 15.dp else 60.dp),
                        checkedShape = RoundedCornerShape(60.dp),
                    ),
                    modifier = Modifier
                        .width(76.dp)
                        .height(56.dp)
                        .animateWidth(interactionSource = interactionSource1)
                        .semantics(mergeDescendants = true) { },
                    interactionSource = interactionSource1,
                ) {
                    Icon(
                        painterResource(id = if (isSubscribed) R.drawable.ic_check else R.drawable.ic_add),
                        contentDescription = null,
                    )
                }
            },
            menuContent = { },
        )

        customItem(
            buttonGroupContent = {
                ToggleButton(
                    checked = isNotificationOn,
                    onCheckedChange = { onNotificationToggle() },
                    colors = ToggleButtonColors(
                        containerColor = MaterialTheme.colorScheme.inverseSurface,
                        contentColor = MaterialTheme.colorScheme.surfaceVariant,
                        disabledContainerColor = MaterialTheme.colorScheme.inverseSurface,
                        disabledContentColor = MaterialTheme.colorScheme.surfaceVariant,
                        checkedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        checkedContentColor = MaterialTheme.colorScheme.secondary,
                    ),
                    shapes = ToggleButtonShapes(
                        shape = RoundedCornerShape(100.dp),
                        pressedShape = RoundedCornerShape(if (isNotificationOn) 100.dp else 20.dp),
                        checkedShape = RoundedCornerShape(20.dp),
                    ),
                    interactionSource = interactionSource2,
                    modifier = Modifier
                        .size(56.dp)
                        .animateWidth(interactionSource = interactionSource2),
                ) {
                    Icon(
                        painterResource(id = if (isNotificationOn) R.drawable.ic_notifications_active else R.drawable.ic_notifications),
                        contentDescription = stringResource(R.string.cd_toggle_notifications),
                    )
                }
            },
            menuContent = {},
        )
        customItem(
            buttonGroupContent = { Spacer(modifier.weight(1f)) },
            menuContent = { },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PodcastDetailsTopAppBar(navigateBack: () -> Unit, modifier: Modifier = Modifier) {
    TopAppBar(
        title = { },
        navigationIcon = {
            IconButton(onClick = navigateBack) {
                Icon(
                    painterResource(id = R.drawable.ic_arrow_back),
                    contentDescription = stringResource(id = R.string.cd_back),
                )
            }
        },
        modifier = modifier,
    )
}

@Preview
@Composable
fun PodcastDetailsHeaderItemPreview() {
    PodcastDetailsHeaderItem(
        podcast = PreviewPodcasts[0],
        toggleSubscribe = { },
    )
}

@DevicePreviews
@Composable
fun PodcastDetailsScreenPreview() {
    PodcastDetailsScreen(
        podcast = PreviewPodcasts[0],
        episodes = PreviewEpisodes,
        toggleSubscribe = { },
        onQueueEpisode = { },
        navigateToPlayer = { },
        navigateBack = { },
        showBackButton = true,
    )
}
