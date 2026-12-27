/*
 * Copyright 2026 AirKt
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

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.core.player.EpisodePlayerState
import dev.lscythe.samples.galepod.designsystem.component.PodcastImage
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import dev.lscythe.samples.galepod.designsystem.theme.GalepodType
import dev.lscythe.samples.galepod.ui.LocalAnimatedVisibilityScope
import dev.lscythe.samples.galepod.ui.LocalSharedTransitionScope
import dev.lscythe.samples.galepod.util.isWideWindow
import java.time.Duration

const val PLAYER_CONTAINER_SHARED_KEY = "player_container"
const val PLAYER_ARTWORK_SHARED_KEY = "player_artwork"

private val ArtworkShape = RoundedCornerShape(9.dp)

fun episodeArtworkSharedKey(episodeUri: String): String = "episode_artwork_$episodeUri"

@Composable
fun MiniPlayerBar(
    playerState: EpisodePlayerState,
    onOpenPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    enableSharedTransition: Boolean = true,
) {
    val episode = playerState.currentEpisode ?: return
    val colors = GalepodTheme.colors
    val sharedTransitionScope = LocalSharedTransitionScope.current
    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current
    val canAnimate = enableSharedTransition && sharedTransitionScope != null && animatedVisibilityScope != null

    val totalMs = playerState.duration
        .takeIf { it > Duration.ZERO }
        ?.toMillis()
        ?: episode.duration?.toMillis()
        ?: 0L
    val progress = if (totalMs > 0L) {
        (playerState.timeElapsed.toMillis().toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val containerModifier = if (canAnimate) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = PLAYER_CONTAINER_SHARED_KEY),
                animatedVisibilityScope = animatedVisibilityScope,
                enter = fadeIn(tween(220)),
                exit = fadeOut(tween(160)),
                boundsTransform = { _, _ -> tween(320, easing = FastOutSlowInEasing) },
                resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.FillWidth, Alignment.TopCenter),
                clipInOverlayDuringTransition = OverlayClip(if (isWideWindow()) FloatingDockShape else RectangleShape),
            )
        }
    } else {
        Modifier
    }

    val artworkSharedModifier = if (canAnimate) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                sharedContentState = rememberSharedContentState(key = PLAYER_ARTWORK_SHARED_KEY),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = { _, _ -> tween(320, easing = FastOutSlowInEasing) },
                clipInOverlayDuringTransition = OverlayClip(ArtworkShape),
                zIndexInOverlay = 1f,
            )
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(containerModifier)
            .background(colors.card)
            .focusRing(RectangleShape, gap = (-3).dp)
            .clickable(onClickLabel = stringResource(R.string.open_player), onClick = onOpenPlayer),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .heightIn(min = 68.dp)
                .padding(start = 12.dp, end = 6.dp, top = 7.dp),
        ) {
            PodcastImage(
                podcastImageUrl = episode.podcastImageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(44.dp)
                    .clip(ArtworkShape),
                imageModifier = artworkSharedModifier,
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
            ) {
                Text(
                    text = episode.title,
                    style = GalepodType.cardTitle,
                    color = colors.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = episode.podcastName,
                    style = GalepodType.caption,
                    color = colors.textQuiet,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            MiniPlayPauseButton(playerState, onTogglePlayPause)
            RoundIconButton(
                icon = R.drawable.ic_close,
                label = stringResource(R.string.cd_close_player),
                onClick = onDismiss,
                iconSize = 20.dp,
            )
        }
        ThinSock(
            played = { progress },
            restColor = colors.fill,
            startHeight = 7.dp,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun MiniPlayPauseButton(playerState: EpisodePlayerState, onClick: () -> Unit) {
    val isActive = playerState.isPlaying || playerState.isBuffering
    Box(contentAlignment = Alignment.Center) {
        RoundIconButton(
            icon = if (isActive) R.drawable.ic_pause else R.drawable.ic_play_arrow,
            label = stringResource(if (isActive) R.string.cd_pause else R.string.cd_play),
            onClick = onClick,
            size = 48.dp,
            tint = if (playerState.isBuffering) GalepodTheme.colors.card else GalepodTheme.colors.signalText,
        )
        if (playerState.isBuffering) {
            Spinner(color = GalepodTheme.colors.signalText, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
        }
    }
}
