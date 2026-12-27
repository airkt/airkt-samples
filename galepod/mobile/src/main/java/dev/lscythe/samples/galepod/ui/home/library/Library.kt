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

package dev.lscythe.samples.galepod.ui.home.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.core.model.EpisodeInfo
import dev.lscythe.samples.galepod.core.model.LibraryInfo
import dev.lscythe.samples.galepod.core.model.PodcastInfo
import dev.lscythe.samples.galepod.core.player.model.PlayerEpisode
import dev.lscythe.samples.galepod.ui.home.PodcastCardSizes
import dev.lscythe.samples.galepod.ui.home.latestEpisodes
import dev.lscythe.samples.galepod.ui.shared.EpisodeRowState
import dev.lscythe.samples.galepod.ui.shared.PodcastCard
import dev.lscythe.samples.galepod.ui.shared.SectionTitle
import dev.lscythe.samples.galepod.util.fullWidthItem

fun LazyGridScope.libraryItems(
    followedPodcasts: List<PodcastInfo>,
    library: LibraryInfo,
    columns: Int,
    cardSizes: PodcastCardSizes,
    rowState: (EpisodeInfo) -> EpisodeRowState,
    enableListSharedTransition: Boolean,
    onPodcastClick: (PodcastInfo) -> Unit,
    onUnfollowPodcast: (PodcastInfo) -> Unit,
    onEpisodeClick: (EpisodeInfo) -> Unit,
    onPlayClick: (PlayerEpisode) -> Unit,
    onQueueEpisode: (PlayerEpisode) -> Unit,
    onToggleEpisodePlayed: (EpisodeInfo, Boolean) -> Unit,
) {
    if (followedPodcasts.isNotEmpty()) {
        fullWidthItem(key = "followed_podcasts_header", contentType = "section_header") {
            SectionTitle(stringResource(R.string.your_podcasts))
        }
        fullWidthItem(key = "followed_podcasts", contentType = "podcast_cards") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(cardSizes.gap),
                contentPadding = PaddingValues(horizontal = 20.dp),
                modifier = Modifier.padding(bottom = 16.dp),
            ) {
                itemsIndexed(followedPodcasts, key = { _, podcast -> podcast.uri }) { index, podcast ->
                    PodcastCard(
                        podcast = podcast,
                        width = if (index == 0) cardSizes.firstFollowed else cardSizes.followed,
                        onClick = { onPodcastClick(podcast) },
                        onToggleFollow = { onUnfollowPodcast(podcast) },
                        showsLastUpdate = true,
                    )
                }
            }
        }
    }

    latestEpisodes(
        episodes = library,
        columns = columns,
        rowState = rowState,
        enableListSharedTransition = enableListSharedTransition,
        onEpisodeClick = onEpisodeClick,
        onPlayClick = onPlayClick,
        onQueueEpisode = onQueueEpisode,
        onToggleEpisodePlayed = onToggleEpisodePlayed,
    )
}
