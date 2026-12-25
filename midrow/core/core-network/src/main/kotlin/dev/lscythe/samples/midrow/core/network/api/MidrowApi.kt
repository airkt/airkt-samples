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

package dev.lscythe.samples.midrow.core.network.api

import dev.lscythe.samples.midrow.core.network.api.service.MovieService
import dev.lscythe.samples.midrow.core.network.api.service.TvShowService
import dev.lscythe.samples.midrow.core.network.util.retrofit
import okhttp3.Interceptor
import retrofit2.create
import javax.inject.Inject

class MidrowApi @Inject constructor(
    private val apiKeyProvider: MidrowApiKeyProvider,
    private val interceptors: Set<@JvmSuppressWildcards Interceptor>
) {
    val movieService: MovieService by lazy { retrofit(apiKeyProvider, interceptors).create() }
    val tvShowService: TvShowService by lazy { retrofit(apiKeyProvider, interceptors).create() }
}
