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

package dev.lscythe.samples.galepod.sample

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.ElementsIntoSet
import dev.lscythe.samples.galepod.BuildConfig
import dev.lscythe.samples.galepod.core.data.network.ReplacementFeeds
import java.io.FileNotFoundException
import java.io.InputStream
import java.net.HttpURLConnection.HTTP_NOT_FOUND
import java.net.HttpURLConnection.HTTP_OK
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

internal fun sampleFeedUrl(name: String) = "https://sample.invalid/$name.xml"

internal val SampleFeedUrls =
    listOf("volcano", "field", "moss", "umbrella", "ferry", "bridges", "pigeon", "lift", "tomato").map(::sampleFeedUrl)

/** Answers every request from the invented feeds, so nothing reaches the network. */
internal class SampleFeedInterceptor(private val openAsset: (String) -> InputStream) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val url = chain.request().url
        val feed = try {
            openAsset("sample-data/feeds/${url.pathSegments.last()}").use { it.readBytes() }
        } catch (_: FileNotFoundException) {
            null
        }
        return Response.Builder()
            .request(chain.request())
            .protocol(Protocol.HTTP_1_1)
            .code(if (feed == null) HTTP_NOT_FOUND else HTTP_OK)
            .message(if (feed == null) "Not Found" else "OK")
            .body((feed ?: ByteArray(0)).toResponseBody("application/rss+xml; charset=utf-8".toMediaType()))
            .build()
    }
}

@Module
@InstallIn(SingletonComponent::class)
internal object SampleFeedsModule {
    @Provides
    @ElementsIntoSet
    fun provideReplacementFeeds(@ApplicationContext context: Context): Set<ReplacementFeeds> = if (BuildConfig.SAMPLE_DATA) {
        setOf(ReplacementFeeds(SampleFeedUrls, SampleFeedInterceptor(context.assets::open)))
    } else {
        emptySet()
    }
}
