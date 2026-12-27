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

package dev.lscythe.samples.galepod.core.data.repository

import androidx.room.Room
import dev.lscythe.samples.galepod.core.data.database.GalepodDatabase
import dev.lscythe.samples.galepod.core.data.database.model.Podcast
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class LocalPodcastStoreTest {

    private val database = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), GalepodDatabase::class.java).build()
    private val store = LocalPodcastStore(
        podcastDao = database.podcastsDao(),
        podcastFollowedEntryDao = database.podcastFollowedEntryDao(),
        transactionRunner = database.transactionRunnerDao(),
    )

    @After
    fun closeDatabase() = database.close()

    @Test
    fun `a followed podcast stays followed when its feed is loaded again`() = runTest {
        store.addPodcast(Podcast(uri = "a", title = "Old title"))
        store.followPodcast("a")

        store.addPodcast(Podcast(uri = "a", title = "New title"))

        store.podcastWithUri("a").first().title shouldBe "New title"
        database.podcastFollowedEntryDao().isPodcastFollowed("a") shouldBe true
    }
}
