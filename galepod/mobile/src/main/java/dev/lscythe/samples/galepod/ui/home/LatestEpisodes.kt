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

package dev.lscythe.samples.galepod.ui.home

import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.core.model.EpisodeInfo
import dev.lscythe.samples.galepod.core.model.PodcastToEpisodeInfo
import dev.lscythe.samples.galepod.core.player.model.PlayerEpisode
import dev.lscythe.samples.galepod.ui.shared.EpisodeListItem
import dev.lscythe.samples.galepod.ui.shared.EpisodeRowState
import dev.lscythe.samples.galepod.ui.shared.SectionTitle
import dev.lscythe.samples.galepod.util.fullWidthItem

fun LazyGridScope.latestEpisodes(
    episodes: List<PodcastToEpisodeInfo>,
    rowState: (EpisodeInfo) -> EpisodeRowState,
    enableListSharedTransition: Boolean,
    onEpisodeClick: (EpisodeInfo) -> Unit,
    onPlayClick: (PlayerEpisode) -> Unit,
    onQueueEpisode: (PlayerEpisode) -> Unit,
    onToggleEpisodePlayed: (EpisodeInfo, Boolean) -> Unit,
) {
    if (episodes.isEmpty()) return

    fullWidthItem(key = "latest_episodes_header", contentType = "section_header") {
        SectionTitle(stringResource(R.string.latest_episodes))
    }
    items(
        items = episodes,
        key = { it.episode.uri },
        contentType = { "episode" },
    ) { item ->
        EpisodeListItem(
            episode = item.episode,
            podcast = item.podcast,
            state = rowState(item.episode),
            onClick = onEpisodeClick,
            onPlayClick = onPlayClick,
            onQueueEpisode = onQueueEpisode,
            onTogglePlayed = onToggleEpisodePlayed,
            enableSharedTransition = enableListSharedTransition,
            modifier = Modifier.animateItem(),
        )
    }
}
