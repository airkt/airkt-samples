/*
 * Copyright 2022 Afig Aliyev
 * Modified by AirKt for Midrow, 2026.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.lscythe.samples.midrow.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import dev.lscythe.samples.midrow.core.database.converter.CreditsConverter
import dev.lscythe.samples.midrow.core.database.converter.ListConverter
import dev.lscythe.samples.midrow.core.database.converter.LocalDateConverter
import dev.lscythe.samples.midrow.core.database.dao.movie.MovieDao
import dev.lscythe.samples.midrow.core.database.dao.movie.MovieDetailsDao
import dev.lscythe.samples.midrow.core.database.dao.movie.MovieRemoteKeyDao
import dev.lscythe.samples.midrow.core.database.dao.tvshow.TvShowDao
import dev.lscythe.samples.midrow.core.database.dao.tvshow.TvShowDetailsDao
import dev.lscythe.samples.midrow.core.database.dao.tvshow.TvShowRemoteKeyDao
import dev.lscythe.samples.midrow.core.database.dao.wishlist.WishlistDao
import dev.lscythe.samples.midrow.core.database.model.movie.MovieDetailsEntity
import dev.lscythe.samples.midrow.core.database.model.movie.MovieEntity
import dev.lscythe.samples.midrow.core.database.model.movie.MovieRemoteKeyEntity
import dev.lscythe.samples.midrow.core.database.model.tvshow.TvShowDetailsEntity
import dev.lscythe.samples.midrow.core.database.model.tvshow.TvShowEntity
import dev.lscythe.samples.midrow.core.database.model.tvshow.TvShowRemoteKeyEntity
import dev.lscythe.samples.midrow.core.database.model.wishlist.WishlistEntity

@Database(
    entities = [
        MovieEntity::class, MovieRemoteKeyEntity::class,
        TvShowEntity::class, TvShowRemoteKeyEntity::class,
        MovieDetailsEntity::class, TvShowDetailsEntity::class,
        WishlistEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(ListConverter::class, LocalDateConverter::class, CreditsConverter::class)
abstract class MidrowDatabase : RoomDatabase() {
    abstract val movieDao: MovieDao
    abstract val tvShowDao: TvShowDao

    abstract val movieRemoteKeyDao: MovieRemoteKeyDao
    abstract val tvShowRemoteKeyDao: TvShowRemoteKeyDao

    abstract val movieDetailsDao: MovieDetailsDao
    abstract val tvShowDetailsDao: TvShowDetailsDao

    abstract val wishlistDao: WishlistDao

    companion object {
        const val MIDROW_DATABASE = "midrow.db"
    }
}
