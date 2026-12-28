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

package dev.lscythe.samples.galepod.core.data.network

import com.rometools.rome.io.SyndFeedInput
import com.sun.net.httpserver.HttpServer
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

private fun feed(cover: String, audio: String) = """
    <rss version="2.0" xmlns:itunes="http://www.itunes.com/dtds/podcast-1.0.dtd">
      <channel>
        <title>Field notes</title>
        <link>https://example.com</link>
        <description>Notes from the field</description>
        <itunes:author>Ona</itunes:author>
        <itunes:image href="$cover"/>
        <item>
          <title>One</title>
          <itunes:author>Bo</itunes:author>
          <guid>one</guid>
          <enclosure url="$audio" length="1" type="audio/mpeg"/>
        </item>
      </channel>
    </rss>
""".trimIndent()

private suspend fun fetch(rss: String): PodcastRssResponse.Success {
    val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            Response.Builder()
                .request(chain.request())
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .body(rss.toResponseBody())
                .build()
        }
        .build()
    return PodcastsFetcher(client, SyndFeedInput(), Dispatchers.Unconfined)(listOf("https://example.com/feed.xml"))
        .first()
        .shouldBeInstanceOf<PodcastRssResponse.Success>()
}

class PodcastsFetcherTest :
    FunSpec({
        test("asks for covers and audio over https when a feed offers http") {
            val response = fetch(feed(cover = "http://example.com/cover.png", audio = "HTTP://example.com/one.mp3"))

            response.podcast.imageUrl shouldBe "https://example.com/cover.png"
            response.episodes.single().mediaUrls shouldContainExactly listOf("https://example.com/one.mp3")
        }

        test("leaves other addresses as they are") {
            val response = fetch(feed(cover = "file:///android_asset/cover.png", audio = "asset:///one.flac"))

            response.podcast.imageUrl shouldBe "file:///android_asset/cover.png"
            response.episodes.single().mediaUrls shouldContainExactly listOf("asset:///one.flac")
        }

        test("names the author the podcast gives in its iTunes tags") {
            val response = fetch(feed(cover = "", audio = ""))

            response.podcast.author shouldBe "Ona"
            response.episodes.single().author shouldBe "Bo"
        }

        test("reports a feed it can no longer reach instead of answering from the cache") {
            var isOffline = false
            val client = OkHttpClient.Builder()
                .cache(Cache(tempdir(), 1024 * 1024))
                .addNetworkInterceptor { chain -> if (isOffline) throw IOException("offline") else chain.proceed(chain.request()) }
                .build()
            val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0)
            server.createContext("/") { exchange ->
                val body = feed(cover = "", audio = "").toByteArray()
                exchange.responseHeaders.add("Cache-Control", "max-age=3600")
                exchange.sendResponseHeaders(200, body.size.toLong())
                exchange.responseBody.use { it.write(body) }
            }
            server.start()
            autoClose(AutoCloseable { server.stop(0) })
            val fetch = PodcastsFetcher(client, SyndFeedInput(), Dispatchers.Unconfined)
            val address = listOf("http://localhost:${server.address.port}/")

            fetch(address).first().shouldBeInstanceOf<PodcastRssResponse.Success>()
            isOffline = true

            fetch(address).first().shouldBeInstanceOf<PodcastRssResponse.Error>()
        }
    })
