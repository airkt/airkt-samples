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

package dev.lscythe.samples.galepod.core.player.model

import androidx.compose.runtime.Immutable
import dev.lscythe.samples.galepod.core.data.database.model.EpisodeToPodcast
import dev.lscythe.samples.galepod.core.model.EpisodeInfo
import dev.lscythe.samples.galepod.core.model.PodcastInfo
import java.time.Duration
import java.time.OffsetDateTime

/**
 * Episode data with necessary information to be used within a player.
 */

@Immutable
data class PlayerEpisode(
    val uri: String = "",
    val title: String = "",
    val subTitle: String = "",
    val published: OffsetDateTime = OffsetDateTime.MIN,
    val duration: Duration? = null,
    val podcastUri: String = "",
    val podcastName: String = "",
    val author: String = "",
    val summary: String = "",
    val podcastImageUrl: String = "",
    val mediaUrls: List<String> = emptyList<String>(),
) {
    constructor(podcastInfo: PodcastInfo, episodeInfo: EpisodeInfo) : this(
        title = episodeInfo.title,
        subTitle = episodeInfo.subTitle,
        published = episodeInfo.published,
        duration = episodeInfo.duration,
        podcastUri = podcastInfo.uri,
        podcastName = podcastInfo.title,
        author = episodeInfo.author,
        summary = episodeInfo.summary,
        podcastImageUrl = podcastInfo.imageUrl,
        uri = episodeInfo.uri,
        mediaUrls = episodeInfo.mediaUrls,
    )
}

fun EpisodeToPodcast.toPlayerEpisode(): PlayerEpisode = PlayerEpisode(
    uri = episode.uri,
    title = episode.title,
    subTitle = episode.subtitle ?: "",
    published = episode.published,
    duration = episode.duration,
    podcastUri = podcast.uri,
    podcastName = podcast.title,
    author = episode.author ?: podcast.author ?: "",
    summary = episode.summary ?: "",
    podcastImageUrl = podcast.imageUrl ?: "",
    mediaUrls = episode.mediaUrls,
)
