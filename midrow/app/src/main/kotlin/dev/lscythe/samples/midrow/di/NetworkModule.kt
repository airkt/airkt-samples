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

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.lscythe.samples.midrow.BuildConfig
import dev.lscythe.samples.midrow.core.network.api.MidrowApi
import dev.lscythe.samples.midrow.core.network.api.MidrowApiKeyProvider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideMidrowApi(apiKeyProvider: MidrowApiKeyProvider) = MidrowApi(apiKeyProvider)

    @Provides
    fun provideMidrowApiKeyProvider() = object : MidrowApiKeyProvider {
        override val apiKey: String = BuildConfig.MIDROW_TMDB_API_KEY
    }

    @Provides
    fun provideMovieService(api: MidrowApi) = api.movieService

    @Provides
    fun provideTvShowService(api: MidrowApi) = api.tvShowService
}
