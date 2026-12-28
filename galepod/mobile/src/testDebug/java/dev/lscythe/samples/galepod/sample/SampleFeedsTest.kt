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

import com.rometools.rome.io.SyndFeedInput
import dev.lscythe.samples.galepod.core.data.network.PodcastRssResponse
import dev.lscythe.samples.galepod.core.data.network.PodcastsFetcher
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.toList
import okhttp3.OkHttpClient
import okhttp3.Request

class SampleFeedsTest :
    FunSpec({
        val client = OkHttpClient.Builder()
            .addInterceptor(SampleFeedInterceptor { File("src/debug/assets", it).inputStream() })
            .build()

        test("every invented podcast loads with covers and audio that come with the app") {
            val podcasts = PodcastsFetcher(client, SyndFeedInput(), Dispatchers.IO)(SampleFeedUrls)
                .toList()
                .filterIsInstance<PodcastRssResponse.Success>()

            podcasts shouldHaveSize 9
            val assets = podcasts.map { it.podcast.imageUrl!!.substringAfter("/android_asset/") } +
                podcasts.flatMap { it.episodes }.map { it.mediaUrls.single().substringAfter("asset:///") }
            assets.filterNot { File("src/debug/assets", it).exists() } shouldBe emptyList()
        }

        test("any other address is not found, so nothing reaches the network") {
            val request = Request.Builder().url("https://example.com/other.xml").build()

            client.newCall(request).execute().use { it.code shouldBe 404 }
        }
    })
