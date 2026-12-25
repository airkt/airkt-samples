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

package dev.lscythe.samples.midrow.core.network.util

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dev.lscythe.samples.midrow.core.network.api.MidrowApiKeyProvider
import dev.lscythe.samples.midrow.core.network.api.MidrowAuthInterceptor
import dev.lscythe.samples.midrow.core.network.retrofit.ResultAdapterFactory
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit

@OptIn(ExperimentalSerializationApi::class)
internal fun retrofit(
    apiKeyProvider: MidrowApiKeyProvider,
    interceptors: Set<Interceptor>,
    json: Json = defaultJson
): Retrofit = Retrofit.Builder()
    .baseUrl(Constants.API_URL)
    .client(authorizedOkHttpClient(apiKeyProvider, interceptors))
    .addConverterFactory(json.asConverterFactory(MIMETYPE_JSON))
    .addCallAdapterFactory(ResultAdapterFactory())
    .build()

private fun authorizedOkHttpClient(
    apiKeyProvider: MidrowApiKeyProvider,
    interceptors: Set<Interceptor>
): OkHttpClient = OkHttpClient.Builder()
    .apply { interceptors.forEach(::addInterceptor) }
    .addInterceptor(MidrowAuthInterceptor(apiKeyProvider))
    .build()
