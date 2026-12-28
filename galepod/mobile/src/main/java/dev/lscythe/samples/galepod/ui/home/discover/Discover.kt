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

package dev.lscythe.samples.galepod.ui.home.discover

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.galepod.core.model.CategoryInfo
import dev.lscythe.samples.galepod.core.model.EpisodeInfo
import dev.lscythe.samples.galepod.core.model.FilterableCategoriesModel
import dev.lscythe.samples.galepod.core.model.PodcastCategoryFilterResult
import dev.lscythe.samples.galepod.core.model.PodcastInfo
import dev.lscythe.samples.galepod.core.player.model.PlayerEpisode
import dev.lscythe.samples.galepod.ui.home.PodcastCardSizes
import dev.lscythe.samples.galepod.ui.home.latestEpisodes
import dev.lscythe.samples.galepod.ui.shared.EpisodeRowState
import dev.lscythe.samples.galepod.ui.shared.PodcastCard
import dev.lscythe.samples.galepod.ui.shared.TopicChip
import dev.lscythe.samples.galepod.util.fullWidthItem

fun LazyGridScope.discoverItems(
    filterableCategoriesModel: FilterableCategoriesModel,
    podcastCategoryFilterResult: PodcastCategoryFilterResult,
    columns: Int,
    cardSizes: PodcastCardSizes,
    rowState: (EpisodeInfo) -> EpisodeRowState,
    enableListSharedTransition: Boolean,
    onPodcastClick: (PodcastInfo) -> Unit,
    onEpisodeClick: (EpisodeInfo) -> Unit,
    onPlayClick: (PlayerEpisode) -> Unit,
    onCategorySelected: (CategoryInfo) -> Unit,
    onTogglePodcastFollowed: (PodcastInfo) -> Unit,
    onQueueEpisode: (PlayerEpisode) -> Unit,
    onToggleEpisodePlayed: (EpisodeInfo, Boolean) -> Unit,
) {
    if (filterableCategoriesModel.isEmpty) {
        return
    }

    fullWidthItem(key = "category_tabs", contentType = "category_tabs") {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 20.dp),
            modifier = Modifier.padding(bottom = 16.dp),
        ) {
            // Without keys the row stays at its start while the first feeds arrive and reorder it.
            items(filterableCategoriesModel.categories) { category ->
                TopicChip(
                    text = category.name,
                    isSelected = category == filterableCategoriesModel.selectedCategory,
                    onClick = { onCategorySelected(category) },
                )
            }
        }
    }

    if (podcastCategoryFilterResult.topPodcasts.isNotEmpty()) {
        fullWidthItem(key = "category_podcasts", contentType = "podcast_cards") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(cardSizes.gap),
                contentPadding = PaddingValues(horizontal = 20.dp),
                modifier = Modifier.padding(bottom = 16.dp),
            ) {
                items(podcastCategoryFilterResult.topPodcasts) { podcast ->
                    PodcastCard(
                        podcast = podcast,
                        width = cardSizes.discover,
                        onClick = { onPodcastClick(podcast) },
                        onToggleFollow = { onTogglePodcastFollowed(podcast) },
                    )
                }
            }
        }
    }

    latestEpisodes(
        episodes = podcastCategoryFilterResult.episodes,
        columns = columns,
        rowState = rowState,
        enableListSharedTransition = enableListSharedTransition,
        onEpisodeClick = onEpisodeClick,
        onPlayClick = onPlayClick,
        onQueueEpisode = onQueueEpisode,
        onToggleEpisodePlayed = onToggleEpisodePlayed,
    )
}
