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

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody
import okhttp3.ResponseBody.Companion.toResponseBody
import java.io.FileNotFoundException
import java.io.InputStream
import java.net.HttpURLConnection.HTTP_NOT_FOUND
import java.net.HttpURLConnection.HTTP_OK

/** Answers every TMDB request with the invented titles, so nothing reaches the network. */
internal class SampleDataInterceptor(private val openAsset: (String) -> InputStream) :
    Interceptor {
    private val data by lazy {
        val text = openAsset("sample-data/titles.json").use { it.readBytes().decodeToString() }
        Json.parseToJsonElement(text).jsonObject
    }
    private val movies by lazy { titles("movie") }
    private val tvShows by lazy { titles("tv") }

    override fun intercept(chain: Interceptor.Chain): Response {
        val url = chain.request().url
        val body = if (url.host == "image.tmdb.org") picture(url) else answer(url)

        return Response.Builder()
            .request(chain.request())
            .protocol(Protocol.HTTP_1_1)
            .code(if (body == null) HTTP_NOT_FOUND else HTTP_OK)
            .message(if (body == null) "Not Found" else "OK")
            .body(body ?: "{}".toResponseBody(JsonType))
            .build()
    }

    private fun picture(url: HttpUrl): ResponseBody? = try {
        openAsset("sample-data/art/${url.pathSegments.last()}")
            .use { it.readBytes() }
            .toResponseBody("image/webp".toMediaType())
    } catch (_: FileNotFoundException) {
        null
    }

    private fun answer(url: HttpUrl): ResponseBody? {
        val path = url.encodedPath.removePrefix("/3/")
        val titles = if ("tv" in path.split('/')) tvShows else movies
        val list = data.getValue("lists").jsonObject[path]

        val answer = when {
            list != null -> page(url, list.jsonArray.mapNotNull { titles[it.jsonPrimitive.int] })
            path.startsWith("search/") -> page(url, titles.values.filter { it.matches(url) })
            else -> url.pathSegments.last().toIntOrNull()?.let(titles::get)
        }
        return answer?.toString()?.toResponseBody(JsonType)
    }

    private fun titles(kind: String): Map<Int, JsonObject> {
        val defaults = data.getValue("defaults").jsonObject.getValue(kind).jsonObject
        return data.getValue(kind).jsonArray
            .map { JsonObject(defaults + it.jsonObject + genreIds(it.jsonObject)) }
            .associateBy { it.getValue("id").jsonPrimitive.int }
    }

    private fun genreIds(title: JsonObject): Pair<String, JsonElement> =
        "genre_ids" to JsonArray(
            title.getValue("genres").jsonArray.map { it.jsonObject.getValue("id") }
        )

    private fun JsonObject.matches(url: HttpUrl): Boolean {
        val name = (this["title"] ?: getValue("name")) as JsonPrimitive
        return name.content.contains(url.queryParameter("query").orEmpty(), ignoreCase = true)
    }

    private fun page(url: HttpUrl, titles: List<JsonObject>): JsonObject {
        val page = url.queryParameter("page")?.toIntOrNull() ?: 1
        return buildJsonObject {
            put("page", page)
            put("results", JsonArray(if (page == 1) titles else emptyList()))
            put("total_pages", 1)
            put("total_results", titles.size)
        }
    }
}

private val JsonType = "application/json".toMediaType()
