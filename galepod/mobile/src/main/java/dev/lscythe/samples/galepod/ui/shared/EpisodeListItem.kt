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

@file:OptIn(ExperimentalSharedTransitionApi::class)

package dev.lscythe.samples.galepod.ui.shared

import android.content.res.Configuration
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.core.domain.testing.PreviewEpisodes
import dev.lscythe.samples.galepod.core.domain.testing.PreviewPodcasts
import dev.lscythe.samples.galepod.core.model.EpisodeInfo
import dev.lscythe.samples.galepod.core.model.PodcastInfo
import dev.lscythe.samples.galepod.core.player.model.PlayerEpisode
import dev.lscythe.samples.galepod.designsystem.component.HtmlTextContainer
import dev.lscythe.samples.galepod.designsystem.component.PodcastImage
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import dev.lscythe.samples.galepod.player.EpisodeProgress
import dev.lscythe.samples.galepod.ui.LocalAnimatedVisibilityScope
import dev.lscythe.samples.galepod.ui.LocalSharedTransitionScope
import dev.lscythe.samples.galepod.util.shareEpisode
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun EpisodeListItem(
    episode: EpisodeInfo,
    podcast: PodcastInfo,
    onClick: (EpisodeInfo) -> Unit,
    onPlayClick: (PlayerEpisode) -> Unit,
    onQueueEpisode: (PlayerEpisode) -> Unit,
    modifier: Modifier = Modifier,
    imageModifier: Modifier = Modifier,
    isCurrent: Boolean = false,
    isPlaying: Boolean = false,
    isBuffering: Boolean = false,
    progress: EpisodeProgress? = null,
    onTogglePlayed: ((EpisodeInfo, Boolean) -> Unit)? = null,
    enableSharedTransition: Boolean = false,
    showPodcastImage: Boolean = true,
    showSummary: Boolean = false,
) {
    val sharedTransitionScope = LocalSharedTransitionScope.current
    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current
    val resolvedImageModifier = if (
        enableSharedTransition &&
        !isCurrent &&
        showPodcastImage &&
        sharedTransitionScope != null &&
        animatedVisibilityScope != null
    ) {
        with(sharedTransitionScope) {
            imageModifier.sharedElement(
                sharedContentState = rememberSharedContentState(
                    key = episodeArtworkSharedKey(episode.uri),
                ),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = { _, _ -> tween(320, easing = FastOutSlowInEasing) },
                clipInOverlayDuringTransition = OverlayClip(MaterialTheme.shapes.medium),
                zIndexInOverlay = 1f,
            )
        }
    } else {
        imageModifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 16.dp),
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainer,
            onClick = { onClick(episode) },
        ) {
            Column {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    EpisodeListItemHeader(
                        episode = episode,
                        podcast = podcast,
                        isPlayed = progress?.isPlayed == true,
                        showPodcastImage = showPodcastImage,
                        showSummary = showSummary,
                        modifier = Modifier.padding(bottom = 8.dp),
                        imageModifier = resolvedImageModifier,
                    )
                    EpisodeListItemFooter(
                        episode = episode,
                        podcast = podcast,
                        isPlaying = isPlaying,
                        isBuffering = isBuffering,
                        progress = progress,
                        onPlayClick = {
                            onPlayClick(
                                PlayerEpisode(
                                    podcastInfo = podcast,
                                    episodeInfo = episode,
                                ),
                            )
                        },
                        onQueueEpisode = onQueueEpisode,
                        onTogglePlayed = onTogglePlayed,
                    )
                }
                if (progress != null && progress.hasStarted && progress.progressFraction > 0f) {
                    LinearProgressIndicator(
                        progress = { progress.progressFraction },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)),
                    )
                }
            }
        }
    }
}

@Composable
private fun EpisodeListItemFooter(
    episode: EpisodeInfo,
    podcast: PodcastInfo,
    isPlaying: Boolean,
    isBuffering: Boolean,
    progress: EpisodeProgress?,
    onPlayClick: () -> Unit,
    onQueueEpisode: (PlayerEpisode) -> Unit,
    onTogglePlayed: ((EpisodeInfo, Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = false, radius = 24.dp),
                    onClick = onPlayClick,
                )
                .size(48.dp)
                .semantics { role = Role.Button },
        ) {
            if (isBuffering) {
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    strokeWidth = 2.5.dp,
                    color = MaterialTheme.colorScheme.secondary,
                )
            } else {
                Image(
                    painter = painterResource(
                        id = if (isPlaying) R.drawable.ic_pause_circle else R.drawable.ic_play_circle,
                    ),
                    contentDescription = stringResource(
                        if (isPlaying) R.string.cd_pause else R.string.cd_play,
                    ),
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(
                        if (isPlaying) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .padding(6.dp),
                )
            }
        }

        val duration = episode.duration
        val dateText = MediumDateFormatter.format(episode.published)
        val isPlayed = progress?.isPlayed == true
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .weight(1f),
        ) {
            if (isPlayed) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_check),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            val metaText = when {
                isPlayed -> stringResource(R.string.episode_played, dateText)

                progress != null && progress.hasStarted -> {
                    val totalMs = progress.durationMs.takeIf { it > 0L } ?: duration?.toMillis() ?: 0L
                    if (totalMs > 0L) {
                        val remMins = ((totalMs - progress.positionMs).coerceAtLeast(0L) / 60_000L).toInt()
                        if (remMins <= 0) {
                            stringResource(R.string.episode_date_less_than_min_left, dateText)
                        } else {
                            stringResource(R.string.episode_date_mins_left, dateText, remMins)
                        }
                    } else {
                        dateText
                    }
                }

                duration != null -> {
                    stringResource(
                        R.string.episode_date_duration,
                        dateText,
                        duration.toMinutes().toInt(),
                    )
                }

                else -> dateText
            }
            Text(
                text = metaText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall,
                color = if (isPlayed) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }

        IconButton(
            onClick = {
                onQueueEpisode(
                    PlayerEpisode(
                        podcastInfo = podcast,
                        episodeInfo = episode,
                    ),
                )
            },
        ) {
            Icon(
                painterResource(id = R.drawable.ic_playlist_add),
                contentDescription = stringResource(R.string.cd_add),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Box {
            IconButton(onClick = { menuExpanded = true }) {
                Icon(
                    painterResource(id = R.drawable.ic_more_vert),
                    contentDescription = stringResource(R.string.cd_more),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.add_to_queue)) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_playlist_add),
                            contentDescription = null,
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onQueueEpisode(
                            PlayerEpisode(
                                podcastInfo = podcast,
                                episodeInfo = episode,
                            ),
                        )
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
                            onTogglePlayed(episode, !isPlayed)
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
                        shareEpisode(
                            context = context,
                            title = episode.title,
                            podcastName = podcast.title,
                            audioUrl = episode.mediaUrls.firstOrNull(),
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun EpisodeListItemHeader(
    episode: EpisodeInfo,
    podcast: PodcastInfo,
    isPlayed: Boolean,
    showPodcastImage: Boolean,
    showSummary: Boolean,
    modifier: Modifier = Modifier,
    imageModifier: Modifier = Modifier,
) {
    Row(modifier = modifier) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 16.dp),
        ) {
            Text(
                text = episode.title,
                maxLines = 2,
                minLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .padding(vertical = 2.dp)
                    .alpha(if (isPlayed) 0.72f else 1f),
            )

            if (showSummary) {
                HtmlTextContainer(text = episode.summary) {
                    Text(
                        text = it,
                        maxLines = 2,
                        minLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
            } else {
                Text(
                    text = podcast.title,
                    maxLines = 2,
                    minLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleSmall,
                )
            }
        }
        if (showPodcastImage) {
            EpisodeListItemImage(
                podcast = podcast,
                modifier = Modifier
                    .size(56.dp)
                    .clip(MaterialTheme.shapes.medium),
                imageModifier = imageModifier,
            )
        }
    }
}

@Composable
private fun EpisodeListItemImage(podcast: PodcastInfo, modifier: Modifier = Modifier, imageModifier: Modifier = Modifier) {
    PodcastImage(
        podcastImageUrl = podcast.imageUrl,
        contentDescription = null,
        modifier = modifier,
        imageModifier = imageModifier,
    )
}

@Preview(
    name = "Light Mode",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Dark Mode",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun EpisodeListItemPreview() {
    GalepodTheme {
        EpisodeListItem(
            episode = PreviewEpisodes[0],
            podcast = PreviewPodcasts[0],
            onClick = {},
            onPlayClick = {},
            onQueueEpisode = {},
            showSummary = true,
        )
    }
}

private val MediumDateFormatter by lazy {
    DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
}
