/*
 * Copyright 2026 AirKt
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

package dev.lscythe.samples.midrow.sample

import dev.lscythe.samples.midrow.core.common.result.MidrowResult
import dev.lscythe.samples.midrow.core.network.api.MidrowApi
import dev.lscythe.samples.midrow.core.network.api.MidrowApiKeyProvider
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.net.HttpURLConnection.HTTP_NOT_FOUND
import java.net.HttpURLConnection.HTTP_OK

class SampleDataInterceptorTest : FunSpec({
    val interceptor = SampleDataInterceptor { path -> File("src/debug/assets", path).inputStream() }
    val withoutKey = object : MidrowApiKeyProvider {
        override val apiKey: String? = null
    }
    val api = MidrowApi(withoutKey, setOf(interceptor))
    val movies = api.movieService
    val tvShows = api.tvShowService

    test("every movie list is filled and every movie in it opens") {
        val lists = listOf(
            movies.getUpcoming(),
            movies.getTopRated(),
            movies.getPopular(),
            movies.getNowPlaying(),
            movies.getDiscover(),
            movies.getTrending()
        ).map { it.success().results }

        lists.forEach { it.shouldNotBeEmpty() }
        lists.flatten().distinct().forEach { movie ->
            withClue(movie.title) {
                movies.getDetailsById(movie.id).success().title shouldBe movie.title
            }
        }
    }

    test("every TV list is filled and every show in it opens") {
        val lists = listOf(
            tvShows.getTopRated(),
            tvShows.getPopular(),
            tvShows.getOnTheAir(),
            tvShows.getDiscover(),
            tvShows.getTrending()
        ).map { it.success().results }

        lists.forEach { it.shouldNotBeEmpty() }
        lists.flatten().distinct().forEach { show ->
            withClue(show.name) {
                tvShows.getDetailsById(show.id).success().name shouldBe show.name
            }
        }
    }

    test("a list has one page") {
        val secondPage = movies.getPopular(page = 2).success()

        secondPage.results shouldBe emptyList()
        secondPage.totalPages shouldBe 1
    }

    test("search matches part of a title in any case") {
        movies.search("LA").success().results.map { it.title }
            .shouldContainExactly("Last Bus to Lembah", "Low Orbit Laundry", "Nine Lanterns")
    }

    test("every picture named by a title exists") {
        val client = OkHttpClient.Builder().addInterceptor(interceptor).build()
        val paths = Regex("\"/([^\"]+\\.webp)\"")
            .findAll(File("src/debug/assets/sample-data/titles.json").readText())
            .map { it.groupValues[1] }
            .toSet()

        paths.shouldNotBeEmpty()
        paths.forEach { path ->
            val request = Request.Builder().url("https://image.tmdb.org/t/p/w780/$path").build()
            withClue(path) {
                client.newCall(request).execute().use { it.code shouldBe HTTP_OK }
            }
        }
    }

    test("an unknown path is not found instead of reaching the network") {
        val client = OkHttpClient.Builder().addInterceptor(interceptor).build()

        listOf("https://api.themoviedb.org/3/movie/999", "https://image.tmdb.org/t/p/w780/none.webp")
            .forEach { url ->
                client.newCall(Request.Builder().url(url).build()).execute()
                    .use { it.code shouldBe HTTP_NOT_FOUND }
            }
    }
})

private fun <T> MidrowResult<T>.success(): T {
    shouldBeInstanceOf<MidrowResult.Success<T>>()
    return value
}
