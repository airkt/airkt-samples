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

package dev.lscythe.samples.galepod.core.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import dev.lscythe.samples.galepod.core.data.database.dao.CategoriesDao
import dev.lscythe.samples.galepod.core.data.database.dao.EpisodesDao
import dev.lscythe.samples.galepod.core.data.database.dao.PodcastCategoryEntryDao
import dev.lscythe.samples.galepod.core.data.database.dao.PodcastFollowedEntryDao
import dev.lscythe.samples.galepod.core.data.database.dao.PodcastsDao
import dev.lscythe.samples.galepod.core.data.database.dao.TransactionRunnerDao
import dev.lscythe.samples.galepod.core.data.database.model.Category
import dev.lscythe.samples.galepod.core.data.database.model.Episode
import dev.lscythe.samples.galepod.core.data.database.model.Podcast
import dev.lscythe.samples.galepod.core.data.database.model.PodcastCategoryEntry
import dev.lscythe.samples.galepod.core.data.database.model.PodcastFollowedEntry

/**
 * The [RoomDatabase] we use in this app.
 */
@Database(
    entities = [
        Podcast::class,
        Episode::class,
        PodcastCategoryEntry::class,
        Category::class,
        PodcastFollowedEntry::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(DateTimeTypeConverters::class)
abstract class GalepodDatabase : RoomDatabase() {
    abstract fun podcastsDao(): PodcastsDao
    abstract fun episodesDao(): EpisodesDao
    abstract fun categoriesDao(): CategoriesDao
    abstract fun podcastCategoryEntryDao(): PodcastCategoryEntryDao
    abstract fun transactionRunnerDao(): TransactionRunnerDao
    abstract fun podcastFollowedEntryDao(): PodcastFollowedEntryDao
}
