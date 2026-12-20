/*
 * Copyright 2024 The Android Open Source Project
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

package dev.airkt.app.aircast.ui.home.library

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.airkt.app.aircast.R
import dev.airkt.app.aircast.core.model.EpisodeInfo
import dev.airkt.app.aircast.core.model.LibraryInfo
import dev.airkt.app.aircast.core.model.PodcastToEpisodeInfo
import dev.airkt.app.aircast.core.player.model.PlayerEpisode
import dev.airkt.app.aircast.designsystem.theme.Keyline1
import dev.airkt.app.aircast.player.EpisodeProgress
import dev.airkt.app.aircast.ui.shared.EpisodeListItem
import dev.airkt.app.aircast.util.fullWidthItem

fun LazyGridScope.libraryItems(
    library: LibraryInfo,
    currentEpisodeUri: String?,
    isPlaying: Boolean,
    isBuffering: Boolean,
    episodeProgress: Map<String, EpisodeProgress>,
    enableListSharedTransition: Boolean,
    onEpisodeClick: (PodcastToEpisodeInfo) -> Unit,
    onPlayClick: (PlayerEpisode) -> Unit,
    onQueueEpisode: (PlayerEpisode) -> Unit,
    onToggleEpisodePlayed: (EpisodeInfo, Boolean) -> Unit,
) {
    fullWidthItem(key = "latest_episodes_header", contentType = "section_header") {
        Text(
            text = stringResource(id = R.string.latest_episodes),
            modifier = Modifier.padding(
                start = Keyline1,
                top = 16.dp,
            ),
            style = MaterialTheme.typography.headlineMedium,
        )
    }

    items(
        items = library,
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
