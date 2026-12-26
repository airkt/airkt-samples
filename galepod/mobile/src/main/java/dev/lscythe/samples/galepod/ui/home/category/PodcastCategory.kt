/*
 * Copyright 2020 The Android Open Source Project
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

package dev.lscythe.samples.galepod.ui.home.category

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.HorizontalUncontainedCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.galepod.core.domain.testing.PreviewEpisodes
import dev.lscythe.samples.galepod.core.domain.testing.PreviewPodcasts
import dev.lscythe.samples.galepod.core.model.EpisodeInfo
import dev.lscythe.samples.galepod.core.model.PodcastCategoryFilterResult
import dev.lscythe.samples.galepod.core.model.PodcastInfo
import dev.lscythe.samples.galepod.core.model.PodcastToEpisodeInfo
import dev.lscythe.samples.galepod.core.player.model.PlayerEpisode
import dev.lscythe.samples.galepod.designsystem.component.PodcastImage
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import dev.lscythe.samples.galepod.player.EpisodeProgress
import dev.lscythe.samples.galepod.ui.shared.EpisodeListItem
import dev.lscythe.samples.galepod.util.ToggleFollowPodcastIconButton
import dev.lscythe.samples.galepod.util.fullWidthItem

private val CategoryCardScrimGradient = Brush.verticalGradient(
    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)),
)

fun LazyGridScope.podcastCategory(
    podcastCategoryFilterResult: PodcastCategoryFilterResult,
    currentEpisodeUri: String?,
    isPlaying: Boolean,
    isBuffering: Boolean,
    episodeProgress: Map<String, EpisodeProgress>,
    enableListSharedTransition: Boolean,
    navigateToPodcastDetails: (PodcastInfo) -> Unit,
    onEpisodeClick: (PodcastToEpisodeInfo) -> Unit,
    onPlayClick: (PlayerEpisode) -> Unit,
    onQueueEpisode: (PlayerEpisode) -> Unit,
    onTogglePodcastFollowed: (PodcastInfo) -> Unit,
    onToggleEpisodePlayed: (EpisodeInfo, Boolean) -> Unit,
) {
    if (podcastCategoryFilterResult.topPodcasts.isNotEmpty()) {
        fullWidthItem(key = "category_podcasts", contentType = "category_podcasts") {
            CategoryPodcasts(
                topPodcasts = podcastCategoryFilterResult.topPodcasts,
                navigateToPodcastDetails = navigateToPodcastDetails,
                onTogglePodcastFollowed = onTogglePodcastFollowed,
            )
        }
    }

    val episodes = podcastCategoryFilterResult.episodes
    items(
        items = episodes,
        key = { it.episode.uri },
        contentType = { "episode" },
    ) { item ->
        val isCurrent = currentEpisodeUri == item.episode.uri
        EpisodeListItem(
            episode = item.episode,
            podcast = item.podcast,
            onClick = { onEpisodeClick(item) },
            onPlayClick = onPlayClick,
            onQueueEpisode = onQueueEpisode,
            isCurrent = isCurrent,
            isPlaying = isCurrent && isPlaying,
            isBuffering = isCurrent && isBuffering,
            progress = episodeProgress[item.episode.uri],
            onTogglePlayed = onToggleEpisodePlayed,
            enableSharedTransition = enableListSharedTransition,
            modifier = Modifier
                .fillMaxWidth()
                .animateItem(),
        )
    }
}

@Composable
private fun CategoryPodcasts(
    topPodcasts: List<PodcastInfo>,
    navigateToPodcastDetails: (PodcastInfo) -> Unit,
    onTogglePodcastFollowed: (PodcastInfo) -> Unit,
) {
    CategoryPodcastRow(
        podcasts = topPodcasts,
        onTogglePodcastFollowed = onTogglePodcastFollowed,
        navigateToPodcastDetails = navigateToPodcastDetails,
        modifier = Modifier.fillMaxWidth(),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryPodcastRow(
    podcasts: List<PodcastInfo>,
    onTogglePodcastFollowed: (PodcastInfo) -> Unit,
    navigateToPodcastDetails: (PodcastInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    HorizontalUncontainedCarousel(
        state = rememberCarouselState { podcasts.count() },
        modifier = modifier.padding(start = 8.dp),
        itemWidth = 128.dp,
        itemSpacing = 4.dp,
    ) { i ->
        val podcast = podcasts[i]
        TopPodcastRowItem(
            podcastTitle = podcast.title,
            podcastImageUrl = podcast.imageUrl,
            isFollowed = podcast.isSubscribed ?: false,
            onToggleFollowClicked = { onTogglePodcastFollowed(podcast) },
            modifier = Modifier
                .width(128.dp)
                .clickable {
                    navigateToPodcastDetails(podcast)
                }
                .maskClip(MaterialTheme.shapes.large),
        )
    }
}

@Composable
private fun TopPodcastRowItem(
    podcastTitle: String,
    podcastImageUrl: String,
    isFollowed: Boolean,
    modifier: Modifier = Modifier,
    onToggleFollowClicked: () -> Unit,
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(128.dp)
            .aspectRatio(1f)
            .clip(MaterialTheme.shapes.large),
    ) {
        PodcastImage(
            modifier = Modifier
                .fillMaxSize()
                .clip(MaterialTheme.shapes.medium)
                .drawWithContent {
                    drawContent()
                    drawRect(CategoryCardScrimGradient)
                },
            podcastImageUrl = podcastImageUrl,
            contentDescription = podcastTitle,
        )

        ToggleFollowPodcastIconButton(
            onClick = onToggleFollowClicked,
            isFollowed = isFollowed,
            modifier = Modifier.align(Alignment.TopStart),
        )

        Text(
            text = podcastTitle,
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, end = 8.dp, bottom = 12.dp),
        )
    }
}

@Preview
@Composable
fun PreviewEpisodeListItem() {
    GalepodTheme {
        EpisodeListItem(
            episode = PreviewEpisodes[0],
            podcast = PreviewPodcasts[0],
            onClick = { },
            onPlayClick = { },
            onQueueEpisode = { },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
