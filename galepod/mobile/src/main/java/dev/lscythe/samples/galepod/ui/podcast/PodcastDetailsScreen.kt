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

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.EaseOutExpo
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.core.domain.testing.PreviewEpisodes
import dev.lscythe.samples.galepod.core.domain.testing.PreviewPodcasts
import dev.lscythe.samples.galepod.core.model.EpisodeInfo
import dev.lscythe.samples.galepod.core.model.PodcastInfo
import dev.lscythe.samples.galepod.core.player.EpisodePlayerState
import dev.lscythe.samples.galepod.core.player.model.PlayerEpisode
import dev.lscythe.samples.galepod.designsystem.component.HtmlTextContainer
import dev.lscythe.samples.galepod.designsystem.component.PodcastImage
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import dev.lscythe.samples.galepod.designsystem.theme.GalepodType
import dev.lscythe.samples.galepod.player.EpisodeProgress
import dev.lscythe.samples.galepod.ui.shared.Dock
import dev.lscythe.samples.galepod.ui.shared.DockContentGap
import dev.lscythe.samples.galepod.ui.shared.DockSnackbarGap
import dev.lscythe.samples.galepod.ui.shared.EpisodeListItem
import dev.lscythe.samples.galepod.ui.shared.EpisodeRowState
import dev.lscythe.samples.galepod.ui.shared.GalepodSnackbarHost
import dev.lscythe.samples.galepod.ui.shared.LoadingShape
import dev.lscythe.samples.galepod.ui.shared.MainButton
import dev.lscythe.samples.galepod.ui.shared.MainButtonStyle
import dev.lscythe.samples.galepod.ui.shared.MiniPlayerBar
import dev.lscythe.samples.galepod.ui.shared.RoundIconButton
import dev.lscythe.samples.galepod.ui.shared.loadingPulse
import dev.lscythe.samples.galepod.ui.shared.rememberEpisodeRowStates
import dev.lscythe.samples.galepod.ui.tooling.DevicePreviews
import dev.lscythe.samples.galepod.util.fullWidthItem
import kotlinx.coroutines.launch

/** Off because nothing notifies about new episodes yet, so the bell would promise something the app does not do. */
private const val SHOW_PODCAST_BELL = false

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
            PodcastDetailsLoading(
                navigateBack = navigateBack.takeIf { showBackButton },
                modifier = modifier,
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
private fun PodcastDetailsLoading(navigateBack: (() -> Unit)?, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(372.dp)
                .background(GalepodTheme.colors.sky)
                .statusBarsPadding(),
        ) {
            if (navigateBack != null) BackButton(navigateBack)
        }
        Column(Modifier.loadingPulse()) {
            repeat(2) { EpisodeLoadingShapes() }
        }
    }
}

@Composable
private fun EpisodeLoadingShapes() {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        LoadingShape(Modifier.size(width = 60.dp, height = 12.dp))
        LoadingShape(Modifier.widthIn(max = 260.dp).fillMaxWidth().height(18.dp))
        LoadingShape(Modifier.fillMaxWidth().height(34.dp), MaterialTheme.shapes.small)
        LoadingShape(Modifier.size(width = 104.dp, height = 44.dp))
    }
}

@Composable
private fun PodcastDetailsScreen(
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
    var dockHeight by remember { mutableStateOf(0.dp) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = {
            GalepodSnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = dockHeight + DockSnackbarGap),
            )
        },
        contentWindowInsets = WindowInsets(),
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
        ) {
            PodcastDetailsContent(
                podcast = podcast,
                episodes = episodes,
                rowState = rememberEpisodeRowStates(playerState, episodeProgress),
                navigateBack = navigateBack.takeIf { showBackButton },
                isNotificationsEnabled = isNotificationsEnabled,
                bottomPadding = dockHeight + DockContentGap,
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
                    navigateToPlayer(episode.uri.takeIf { it != playerState.currentEpisode?.uri })
                },
                onPlayClick = onPlayOrToggleEpisode,
                onToggleEpisodePlayed = onToggleEpisodePlayed,
                onQueueEpisode = {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(snackBarText)
                    }
                    onQueueEpisode(it)
                },
            )

            Dock(
                hasMiniPlayer = hasMiniPlayer,
                miniPlayer = {
                    MiniPlayerBar(
                        playerState = playerState,
                        onOpenPlayer = { navigateToPlayer(null) },
                        onTogglePlayPause = onTogglePlayPause,
                        onDismiss = onDismissMiniPlayer,
                        enableSharedTransition = showMiniPlayer,
                    )
                },
                onHeightChange = { dockHeight = it },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun PodcastDetailsContent(
    podcast: PodcastInfo,
    episodes: List<EpisodeInfo>,
    rowState: (EpisodeInfo) -> EpisodeRowState,
    navigateBack: (() -> Unit)?,
    isNotificationsEnabled: Boolean,
    bottomPadding: Dp,
    toggleSubscribe: (PodcastInfo) -> Unit,
    onNotificationToggle: () -> Unit,
    onEpisodeClick: (EpisodeInfo) -> Unit,
    onPlayClick: (PlayerEpisode) -> Unit,
    onToggleEpisodePlayed: (EpisodeInfo, Boolean) -> Unit,
    onQueueEpisode: (PlayerEpisode) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(362.dp),
        contentPadding = PaddingValues(bottom = bottomPadding),
        modifier = Modifier.fillMaxSize(),
    ) {
        fullWidthItem(key = "podcast_header", contentType = "podcast_header") {
            PodcastHeader(
                podcast = podcast,
                navigateBack = navigateBack,
                isNotificationsEnabled = isNotificationsEnabled,
                onToggleFollow = { toggleSubscribe(podcast) },
                onNotificationToggle = onNotificationToggle,
            )
        }
        items(
            items = episodes,
            key = { it.uri },
            contentType = { "episode" },
        ) { episode ->
            EpisodeListItem(
                episode = episode,
                podcast = podcast,
                state = rowState(episode),
                onClick = onEpisodeClick,
                onPlayClick = onPlayClick,
                onQueueEpisode = onQueueEpisode,
                onTogglePlayed = onToggleEpisodePlayed,
                modifier = Modifier.animateItem(),
                showPodcast = false,
                showSummary = true,
            )
        }
    }
}

@Composable
private fun PodcastHeader(
    podcast: PodcastInfo,
    navigateBack: (() -> Unit)?,
    isNotificationsEnabled: Boolean,
    onToggleFollow: () -> Unit,
    onNotificationToggle: () -> Unit,
) {
    val colors = GalepodTheme.colors
    Column(
        Modifier
            .fillMaxWidth()
            .background(colors.sky)
            .statusBarsPadding(),
    ) {
        if (navigateBack != null) BackButton(navigateBack)
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(
                start = 20.dp,
                top = if (navigateBack != null) 14.dp else 28.dp,
                end = 20.dp,
                bottom = 22.dp,
            ),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Bottom) {
                PodcastImage(
                    podcastImageUrl = podcast.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(132.dp)
                        .clip(RoundedCornerShape(20.dp)),
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                    Text(
                        text = podcast.title,
                        style = GalepodType.podcastTitle,
                        color = colors.text,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(text = podcast.author, style = GalepodType.author, color = colors.textQuietOnSky)
                }
            }
            if (podcast.description.isNotBlank()) PodcastDescription(podcast)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FollowPodcastButton(podcast, onToggleFollow, Modifier.weight(1f))
                if (SHOW_PODCAST_BELL) BellButton(isNotificationsEnabled, onNotificationToggle)
            }
        }
    }
}

@Composable
private fun BackButton(onClick: () -> Unit) {
    RoundIconButton(
        icon = R.drawable.ic_arrow_back,
        label = stringResource(R.string.cd_back),
        onClick = onClick,
        size = 48.dp,
        tint = GalepodTheme.colors.text,
        modifier = Modifier.padding(start = 8.dp),
    )
}

@Composable
private fun PodcastDescription(podcast: PodcastInfo) {
    var isExpanded by rememberSaveable(podcast.uri) { mutableStateOf(false) }
    var isCut by remember(podcast.uri) { mutableStateOf(false) }
    Column(Modifier.animateContentSize(tween(durationMillis = 200, easing = EaseOutExpo))) {
        // The signal text color is too weak to read on the sky background.
        HtmlTextContainer(podcast.description, linkColor = GalepodTheme.colors.text) { description ->
            Text(
                text = description,
                style = GalepodType.description,
                color = GalepodTheme.colors.text,
                maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis,
                onTextLayout = { if (!isExpanded) isCut = it.hasVisualOverflow },
            )
        }
        if (isCut && !isExpanded) {
            Text(
                text = stringResource(R.string.see_more),
                style = GalepodType.seeMore,
                color = GalepodTheme.colors.text,
                modifier = Modifier
                    .clickable(role = Role.Button) { isExpanded = true }
                    .heightIn(min = 32.dp)
                    .padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun FollowPodcastButton(podcast: PodcastInfo, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val isFollowed = podcast.isSubscribed == true
    val label = stringResource(if (isFollowed) R.string.cd_unfollow_podcast else R.string.cd_follow_podcast, podcast.title)
    MainButton(
        text = stringResource(if (isFollowed) R.string.following else R.string.follow),
        onClick = onClick,
        icon = if (isFollowed) R.drawable.ic_check else R.drawable.ic_add,
        style = if (isFollowed) MainButtonStyle.Outlined else MainButtonStyle.Signal,
        modifier = modifier.semantics { contentDescription = label },
    )
}

@Composable
private fun BellButton(isOn: Boolean, onClick: () -> Unit) {
    val colors = GalepodTheme.colors
    RoundIconButton(
        icon = if (isOn) R.drawable.ic_notifications_active else R.drawable.ic_notifications,
        label = stringResource(R.string.cd_toggle_notifications),
        onClick = onClick,
        size = 52.dp,
        fill = if (isOn) colors.text else Color.Transparent,
        tint = if (isOn) colors.sky else colors.text,
        modifier = Modifier
            .semantics { selected = isOn }
            .border(2.dp, colors.text, CircleShape),
    )
}

@Preview
@Composable
private fun PodcastHeaderPreview() {
    GalepodTheme {
        PodcastHeader(
            podcast = PreviewPodcasts[0],
            navigateBack = {},
            isNotificationsEnabled = false,
            onToggleFollow = {},
            onNotificationToggle = {},
        )
    }
}

@DevicePreviews
@Composable
private fun PodcastDetailsScreenPreview() {
    GalepodTheme {
        PodcastDetailsScreen(
            podcast = PreviewPodcasts[0],
            episodes = PreviewEpisodes,
            toggleSubscribe = {},
            onQueueEpisode = {},
            navigateToPlayer = {},
            navigateBack = {},
            showBackButton = true,
        )
    }
}
