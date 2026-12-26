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

package dev.lscythe.samples.galepod.sample

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.net.Uri
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import dev.lscythe.samples.galepod.BuildConfig
import dev.lscythe.samples.galepod.core.data.database.dao.TransactionRunner
import dev.lscythe.samples.galepod.core.data.network.PodcastsFetcher
import dev.lscythe.samples.galepod.core.data.network.ReplacementFeeds
import dev.lscythe.samples.galepod.core.data.repository.CategoryStore
import dev.lscythe.samples.galepod.core.data.repository.EpisodeStore
import dev.lscythe.samples.galepod.core.data.repository.PodcastStore
import dev.lscythe.samples.galepod.core.data.repository.PodcastsRepository
import dev.lscythe.samples.galepod.player.PlaybackStateStore
import dev.lscythe.samples.galepod.player.SavedPlayback
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject

/** Fills followed podcasts, positions, queue and speed on the first start. A provider runs before the player reads them. */
internal class SampleStateProvider : ContentProvider() {
    override fun onCreate(): Boolean {
        if (!BuildConfig.SAMPLE_DATA) return false
        val context = context!!
        val stores = EntryPointAccessors.fromApplication(context, Stores::class.java)
        runBlocking { if (stores.podcastStore().isEmpty()) stores.fill(context) }
        return true
    }

    private suspend fun Stores.fill(context: Context) {
        val state = JSONObject(context.assets.open("sample-data/state.json").use { it.readBytes().decodeToString() })

        // The injected repository works on the main thread, which is blocked here.
        PodcastsRepository(
            podcastsFetcher(),
            podcastStore(),
            episodeStore(),
            categoryStore(),
            transactionRunner(),
            Dispatchers.IO,
            replacementFeeds(),
        ).updatePodcasts(force = true)
        state.getJSONArray("followed_podcasts").strings().forEach { podcastStore().followPodcast(sampleFeedUrl(it)) }

        with(playbackStateStore()) {
            val progress = state.getJSONObject("progress")
            progress.keys().forEach { episode ->
                val saved = progress.getJSONObject(episode)
                saveEpisodeProgress(
                    episode,
                    saved.getLong("positionMs"),
                    saved.getLong("durationMs"),
                    saved.getBoolean("played"),
                )
            }
            val speeds = state.getJSONObject("podcast_speed")
            speeds.keys().forEach { savePodcastSpeed(sampleFeedUrl(it), speeds.getDouble(it).toFloat()) }
            saveQueue(state.getJSONArray("queue").strings())
            setSkipSilenceEnabled(state.getBoolean("skip_silence"))
            val nowPlaying = state.getJSONObject("now_playing")
            savePlayback(
                SavedPlayback(
                    episodeUri = nowPlaying.getString("episode"),
                    positionMs = nowPlaying.getLong("positionMs"),
                    playbackSpeed = nowPlaying.getDouble("speed").toFloat(),
                ),
            )
        }
    }

    private fun JSONArray.strings(): List<String> = List(length()) { getString(it) }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor? = null

    override fun getType(uri: Uri): String? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    internal interface Stores {
        fun podcastsFetcher(): PodcastsFetcher
        fun podcastStore(): PodcastStore
        fun episodeStore(): EpisodeStore
        fun categoryStore(): CategoryStore
        fun transactionRunner(): TransactionRunner
        fun replacementFeeds(): Set<@JvmSuppressWildcards ReplacementFeeds>
        fun playbackStateStore(): PlaybackStateStore
    }
}
