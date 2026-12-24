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
import dagger.multibindings.Multibinds
import dev.lscythe.samples.midrow.BuildConfig
import dev.lscythe.samples.midrow.core.network.api.MidrowApi
import dev.lscythe.samples.midrow.core.network.api.MidrowApiKeyProvider
import okhttp3.Interceptor
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideMidrowApi(
        apiKeyProvider: MidrowApiKeyProvider,
        interceptors: Set<@JvmSuppressWildcards Interceptor>
    ) = MidrowApi(apiKeyProvider, interceptors)

    @Provides
    fun provideMidrowApiKeyProvider() = object : MidrowApiKeyProvider {
        override val apiKey: String = BuildConfig.MIDROW_TMDB_API_KEY
    }

    @Provides
    fun provideMovieService(api: MidrowApi) = api.movieService

    @Provides
    fun provideTvShowService(api: MidrowApi) = api.tvShowService
}

@Module
@InstallIn(SingletonComponent::class)
interface InterceptorModule {
    // Empty in a release. The debug build can add the interceptor that answers with sample data.
    @Multibinds
    fun interceptors(): Set<Interceptor>
}
