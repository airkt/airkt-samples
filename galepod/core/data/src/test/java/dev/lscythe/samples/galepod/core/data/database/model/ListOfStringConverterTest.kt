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

package dev.lscythe.samples.galepod.core.data.database.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ListOfStringConverterTest {

    private val converter = ListOfStringConverter()

    @Test
    fun emptyString_returnsEmptyList() {
        assertEquals(emptyList<String>(), converter.fromString(""))
        assertEquals(emptyList<String>(), converter.fromString("   "))
    }

    @Test
    fun singleUrl_roundTrips() {
        val urls = listOf("https://cdn.example.com/episode-1.mp3")
        val encoded = converter.fromList(urls)
        assertEquals(urls, converter.fromString(encoded))
    }

    @Test
    fun multipleUrlsWithCommas_roundTripsWithoutSplitting() {
        val urls = listOf(
            "https://cdn.example.com/audio,v1.mp3?token=a,b",
            "https://backup.example.com/audio2.mp3",
        )
        val encoded = converter.fromList(urls)
        assertEquals(urls, converter.fromString(encoded))
    }

    @Test
    fun blankEntries_areFilteredOut() {
        val encoded = converter.fromList(listOf("", "https://cdn.example.com/ep.mp3", "  "))
        assertEquals(listOf("https://cdn.example.com/ep.mp3"), converter.fromString(encoded))
    }
}
