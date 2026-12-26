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

import android.text.format.DateFormat
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.core.model.EpisodeInfo
import dev.lscythe.samples.galepod.core.model.PodcastInfo
import dev.lscythe.samples.galepod.core.player.model.PlayerEpisode
import dev.lscythe.samples.galepod.designsystem.component.HtmlTextContainer
import dev.lscythe.samples.galepod.designsystem.component.PodcastImage
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import dev.lscythe.samples.galepod.designsystem.theme.GalepodType
import dev.lscythe.samples.galepod.ui.LocalAnimatedVisibilityScope
import dev.lscythe.samples.galepod.ui.LocalSharedTransitionScope
import dev.lscythe.samples.galepod.util.shareEpisode
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

@Composable
fun EpisodeListItem(
    episode: EpisodeInfo,
    podcast: PodcastInfo,
    state: EpisodeRowState,
    onClick: (EpisodeInfo) -> Unit,
    onPlayClick: (PlayerEpisode) -> Unit,
    onQueueEpisode: (PlayerEpisode) -> Unit,
    onTogglePlayed: (EpisodeInfo, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enableSharedTransition: Boolean = false,
    showPodcast: Boolean = true,
    showSummary: Boolean = false,
    showDivider: Boolean = true,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .focusRing(RectangleShape, gap = (-3).dp)
            .clickable { onClick(episode) },
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            if (showPodcast) {
                PodcastImage(
                    podcastImageUrl = podcast.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(MaterialTheme.shapes.small),
                    imageModifier = if (enableSharedTransition && !state.isCurrent) {
                        episodeArtworkModifier(episode.uri)
                    } else {
                        Modifier
                    },
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                EpisodeHeading(episode, podcast.title.takeIf { showPodcast }, state)
                if (showSummary && episode.summary.isNotBlank()) {
                    HtmlTextContainer(text = episode.summary, modifier = Modifier.padding(top = 3.dp)) {
                        Text(
                            text = it,
                            style = GalepodType.summary,
                            color = GalepodTheme.colors.textQuiet,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                EpisodeButtons(
                    episode = episode,
                    podcast = podcast,
                    state = state,
                    onPlayClick = onPlayClick,
                    onQueueEpisode = onQueueEpisode,
                    onTogglePlayed = onTogglePlayed,
                    modifier = Modifier.padding(top = 9.dp),
                )
            }
        }
        if (showDivider) {
            HorizontalDivider(
                thickness = 1.dp,
                color = GalepodTheme.colors.fill,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
    }
}

@Composable
private fun episodeArtworkModifier(episodeUri: String): Modifier {
    val sharedTransitionScope = LocalSharedTransitionScope.current ?: return Modifier
    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current ?: return Modifier
    return with(sharedTransitionScope) {
        Modifier.sharedElement(
            sharedContentState = rememberSharedContentState(key = episodeArtworkSharedKey(episodeUri)),
            animatedVisibilityScope = animatedVisibilityScope,
            boundsTransform = { _, _ -> tween(320, easing = FastOutSlowInEasing) },
            clipInOverlayDuringTransition = OverlayClip(MaterialTheme.shapes.small),
            zIndexInOverlay = 1f,
        )
    }
}

@Composable
private fun EpisodeHeading(episode: EpisodeInfo, podcastTitle: String?, state: EpisodeRowState) {
    val colors = GalepodTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1f)) {
            Text(
                text = listOfNotNull(episodeDate(episode.published), podcastTitle).joinToString(" · "),
                style = GalepodType.caption,
                color = colors.textQuiet,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = episode.title,
                style = GalepodType.episodeTitle,
                color = if (state.status == EpisodeRowStatus.Played) colors.textQuiet else colors.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (state.isCurrent) {
            val isPaused = state.status == EpisodeRowStatus.Paused
            Image(
                painter = painterResource(if (isPaused) R.drawable.ic_windsock_dropping else R.drawable.ic_windsock_flying),
                contentDescription = stringResource(if (isPaused) R.string.cd_paused else R.string.cd_playing_now),
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun EpisodeButtons(
    episode: EpisodeInfo,
    podcast: PodcastInfo,
    state: EpisodeRowState,
    onPlayClick: (PlayerEpisode) -> Unit,
    onQueueEpisode: (PlayerEpisode) -> Unit,
    onTogglePlayed: (EpisodeInfo, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var isMenuOpen by remember { mutableStateOf(false) }
    val playerEpisode = { PlayerEpisode(podcastInfo = podcast, episodeInfo = episode) }

    FlowRow(
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth(),
    ) {
        PlayPill(state = state, onClick = { onPlayClick(playerEpisode()) })
        // Lines the drawing of the last icon up with the edge of the row, not its touch area.
        Row(modifier = Modifier.offset(x = 10.dp)) {
            RoundIconButton(
                icon = R.drawable.ic_playlist_add,
                label = stringResource(R.string.add_to_queue),
                onClick = { onQueueEpisode(playerEpisode()) },
            )
            Box {
                RoundIconButton(
                    icon = R.drawable.ic_more_vert,
                    label = stringResource(R.string.cd_more),
                    onClick = { isMenuOpen = true },
                )
                GalepodMenu(expanded = isMenuOpen, onDismissRequest = { isMenuOpen = false }) {
                    GalepodMenuItem(R.drawable.ic_playlist_add, stringResource(R.string.add_to_queue)) {
                        isMenuOpen = false
                        onQueueEpisode(playerEpisode())
                    }
                    val isPlayed = state.status == EpisodeRowStatus.Played
                    GalepodMenuItem(
                        icon = R.drawable.ic_check,
                        text = stringResource(if (isPlayed) R.string.mark_as_unplayed else R.string.mark_as_played),
                    ) {
                        isMenuOpen = false
                        onTogglePlayed(episode, !isPlayed)
                    }
                    GalepodMenuItem(R.drawable.ic_share, stringResource(R.string.share_episode)) {
                        isMenuOpen = false
                        shareEpisode(
                            context = context,
                            title = episode.title,
                            podcastName = podcast.title,
                            audioUrl = episode.mediaUrls.firstOrNull(),
                        )
                    }
                }
            }
        }
    }
}

/** The day and month in the phone's language, with the year only when it isn't this year. */
@Composable
private fun episodeDate(published: OffsetDateTime): String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(published, locale) {
        val skeleton = if (published.year == LocalDate.now().year) "MMMd" else "yMMMd"
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale).format(published)
    }
}
