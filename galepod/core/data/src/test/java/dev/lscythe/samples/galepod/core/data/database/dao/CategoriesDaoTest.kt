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

package dev.lscythe.samples.galepod.core.data.database.dao

import androidx.room.Room
import dev.lscythe.samples.galepod.core.data.database.GalepodDatabase
import dev.lscythe.samples.galepod.core.data.database.model.Category
import dev.lscythe.samples.galepod.core.data.database.model.Podcast
import dev.lscythe.samples.galepod.core.data.database.model.PodcastCategoryEntry
import io.kotest.matchers.collections.shouldContainExactly
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class CategoriesDaoTest {

    private val database = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), GalepodDatabase::class.java).build()

    @After
    fun closeDatabase() = database.close()

    @Test
    fun `topics with the same number of podcasts are in the order of their names`() = runTest {
        addPodcast("a", topics = listOf("Technology", "History"))
        addPodcast("b", topics = listOf("News", "Business"))
        addPodcast("c", topics = listOf("News"))

        val topics = database.categoriesDao().categoriesSortedByPodcastCount(limit = 10).first()

        topics.map { it.name } shouldContainExactly listOf("News", "Business", "History", "Technology")
    }

    private suspend fun addPodcast(uri: String, topics: List<String>) {
        database.podcastsDao().insert(Podcast(uri = uri, title = uri))
        topics.forEach { name ->
            val topic = database.categoriesDao().getCategoryWithName(name)?.id
                ?: database.categoriesDao().insert(Category(name = name))
            database.podcastCategoryEntryDao().insert(PodcastCategoryEntry(podcastUri = uri, categoryId = topic))
        }
    }
}
