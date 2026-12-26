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

package dev.lscythe.samples.galepod.core.data.repository

import dev.lscythe.samples.galepod.core.data.Dispatcher
import dev.lscythe.samples.galepod.core.data.GalepodDispatchers
import dev.lscythe.samples.galepod.core.data.database.dao.TransactionRunner
import dev.lscythe.samples.galepod.core.data.network.PodcastFeedUrls
import dev.lscythe.samples.galepod.core.data.network.PodcastRssResponse
import dev.lscythe.samples.galepod.core.data.network.PodcastsFetcher
import dev.lscythe.samples.galepod.core.data.network.ReplacementFeeds
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Data repository for synchronizing podcast RSS feeds into local storage.
 */
class PodcastsRepository @Inject constructor(
    private val podcastsFetcher: PodcastsFetcher,
    private val podcastStore: PodcastStore,
    private val episodeStore: EpisodeStore,
    private val categoryStore: CategoryStore,
    private val transactionRunner: TransactionRunner,
    @Dispatcher(GalepodDispatchers.Main) mainDispatcher: CoroutineDispatcher,
    replacementFeeds: Set<@JvmSuppressWildcards ReplacementFeeds>,
) {
    private val feedUrls = replacementFeeds.singleOrNull()?.urls ?: PodcastFeedUrls
    private var refreshingJob: Job? = null
    private val scope = CoroutineScope(mainDispatcher)

    suspend fun updatePodcasts(force: Boolean) {
        if (refreshingJob?.isActive == true) {
            refreshingJob?.join()
            return
        }
        if (!force && !podcastStore.isEmpty()) {
            return
        }

        var successCount = 0
        var errorCount = 0
        val job = scope.launch {
            podcastsFetcher(feedUrls).collect { response ->
                when (response) {
                    is PodcastRssResponse.Success -> {
                        successCount++
                        val (podcast, episodes, categories) = response
                        transactionRunner {
                            podcastStore.addPodcast(podcast)
                            episodeStore.addEpisodes(episodes)
                            categories.forEach { category ->
                                val categoryId = categoryStore.addCategory(category)
                                categoryStore.addPodcastToCategory(
                                    podcastUri = podcast.uri,
                                    categoryId = categoryId,
                                )
                            }
                        }
                    }

                    is PodcastRssResponse.Error -> {
                        errorCount++
                    }
                }
            }
        }
        refreshingJob = job
        job.join()

        if (successCount == 0 && errorCount > 0) {
            throw IOException("Unable to refresh podcast feeds. Check your internet connection.")
        }
    }
}
