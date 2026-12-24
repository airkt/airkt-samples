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

package dev.lscythe.samples.midrow.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.lscythe.samples.midrow.BuildConfig
import dev.lscythe.samples.midrow.core.database.MidrowDatabase
import dev.lscythe.samples.midrow.core.database.util.MidrowVersionProvider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideMidrowDatabase(@ApplicationContext context: Context) = Room.databaseBuilder(
        context,
        MidrowDatabase::class.java,
        MidrowDatabase.MIDROW_DATABASE
    ).build()

    @Provides
    fun provideMidrowVersionProvider() = object : MidrowVersionProvider {
        override val version: String = BuildConfig.VERSION_NAME
    }

    @Provides
    fun provideMovieDao(database: MidrowDatabase) = database.movieDao

    @Provides
    fun provideTvShowDao(database: MidrowDatabase) = database.tvShowDao

    @Provides
    fun provideMovieRemoteKeyDao(database: MidrowDatabase) = database.movieRemoteKeyDao

    @Provides
    fun provideTvShowRemoteKeyDao(database: MidrowDatabase) = database.tvShowRemoteKeyDao

    @Provides
    fun provideMovieDetailsDao(database: MidrowDatabase) = database.movieDetailsDao

    @Provides
    fun provideTvShowDetailsDao(database: MidrowDatabase) = database.tvShowDetailsDao

    @Provides
    fun provideWishlistDao(database: MidrowDatabase) = database.wishlistDao
}
