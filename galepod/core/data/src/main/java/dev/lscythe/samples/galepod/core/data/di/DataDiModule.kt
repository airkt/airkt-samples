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

package dev.lscythe.samples.galepod.core.data.di

import android.content.Context
import androidx.room.Room
import coil.ImageLoader
import com.rometools.rome.io.SyndFeedInput
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds
import dev.lscythe.samples.galepod.core.data.BuildConfig
import dev.lscythe.samples.galepod.core.data.Dispatcher
import dev.lscythe.samples.galepod.core.data.GalepodDispatchers
import dev.lscythe.samples.galepod.core.data.database.GalepodDatabase
import dev.lscythe.samples.galepod.core.data.database.dao.CategoriesDao
import dev.lscythe.samples.galepod.core.data.database.dao.EpisodesDao
import dev.lscythe.samples.galepod.core.data.database.dao.PodcastCategoryEntryDao
import dev.lscythe.samples.galepod.core.data.database.dao.PodcastFollowedEntryDao
import dev.lscythe.samples.galepod.core.data.database.dao.PodcastsDao
import dev.lscythe.samples.galepod.core.data.database.dao.TransactionRunner
import dev.lscythe.samples.galepod.core.data.network.ReplacementFeeds
import dev.lscythe.samples.galepod.core.data.repository.CategoryStore
import dev.lscythe.samples.galepod.core.data.repository.EpisodeStore
import dev.lscythe.samples.galepod.core.data.repository.LocalCategoryStore
import dev.lscythe.samples.galepod.core.data.repository.LocalEpisodeStore
import dev.lscythe.samples.galepod.core.data.repository.LocalPodcastStore
import dev.lscythe.samples.galepod.core.data.repository.PodcastStore
import java.io.File
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.logging.LoggingEventListener

@Module
@InstallIn(SingletonComponent::class)
internal interface ReplacementFeedsModule {
    @Multibinds
    fun replacementFeeds(): Set<ReplacementFeeds>
}

@Module
@InstallIn(SingletonComponent::class)
object DataDiModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(
        @ApplicationContext context: Context,
        replacementFeeds: Set<@JvmSuppressWildcards ReplacementFeeds>,
    ): OkHttpClient = OkHttpClient.Builder()
        .cache(Cache(File(context.cacheDir, "http_cache"), (20 * 1024 * 1024).toLong()))
        .apply {
            if (BuildConfig.DEBUG) eventListenerFactory(LoggingEventListener.Factory())
            replacementFeeds.forEach { addInterceptor(it.interceptor) }
        }
        .build()

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): GalepodDatabase =
        Room.databaseBuilder(context, GalepodDatabase::class.java, "data.db").build()

    @Provides
    @Singleton
    fun provideImageLoader(@ApplicationContext context: Context): ImageLoader = ImageLoader.Builder(context)
        // Disable `Cache-Control` header support as some podcast images disable disk caching.
        .respectCacheHeaders(false)
        .build()

    @Provides
    @Singleton
    fun provideCategoriesDao(database: GalepodDatabase): CategoriesDao = database.categoriesDao()

    @Provides
    @Singleton
    fun providePodcastCategoryEntryDao(database: GalepodDatabase): PodcastCategoryEntryDao = database.podcastCategoryEntryDao()

    @Provides
    @Singleton
    fun providePodcastsDao(database: GalepodDatabase): PodcastsDao = database.podcastsDao()

    @Provides
    @Singleton
    fun provideEpisodesDao(database: GalepodDatabase): EpisodesDao = database.episodesDao()

    @Provides
    @Singleton
    fun providePodcastFollowedEntryDao(database: GalepodDatabase): PodcastFollowedEntryDao = database.podcastFollowedEntryDao()

    @Provides
    @Singleton
    fun provideTransactionRunner(database: GalepodDatabase): TransactionRunner = database.transactionRunnerDao()

    @Provides
    @Singleton
    fun provideSyndFeedInput() = SyndFeedInput()

    @Provides
    @Dispatcher(GalepodDispatchers.IO)
    @Singleton
    fun provideIODispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Provides
    @Dispatcher(GalepodDispatchers.Main)
    @Singleton
    fun provideMainDispatcher(): CoroutineDispatcher = Dispatchers.Main

    @Provides
    @Singleton
    fun provideEpisodeStore(episodeDao: EpisodesDao): EpisodeStore = LocalEpisodeStore(episodeDao)

    @Provides
    @Singleton
    fun providePodcastStore(
        podcastDao: PodcastsDao,
        podcastFollowedEntryDao: PodcastFollowedEntryDao,
        transactionRunner: TransactionRunner,
    ): PodcastStore = LocalPodcastStore(
        podcastDao = podcastDao,
        podcastFollowedEntryDao = podcastFollowedEntryDao,
        transactionRunner = transactionRunner,
    )

    @Provides
    @Singleton
    fun provideCategoryStore(
        categoriesDao: CategoriesDao,
        podcastCategoryEntryDao: PodcastCategoryEntryDao,
        podcastDao: PodcastsDao,
        episodeDao: EpisodesDao,
    ): CategoryStore = LocalCategoryStore(
        episodesDao = episodeDao,
        podcastsDao = podcastDao,
        categoriesDao = categoriesDao,
        categoryEntryDao = podcastCategoryEntryDao,
    )
}
