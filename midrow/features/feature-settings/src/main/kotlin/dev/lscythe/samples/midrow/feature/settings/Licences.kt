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

package dev.lscythe.samples.midrow.feature.settings

import android.content.Context
import androidx.annotation.RawRes
import com.mikepenz.aboutlibraries.Libs
import com.mikepenz.aboutlibraries.entity.Library
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal suspend fun Context.readLibraries(@RawRes resourceId: Int): List<Library> =
    withContext(Dispatchers.IO) {
        val json = resources.openRawResource(resourceId).bufferedReader().use { it.readText() }
        Libs.Builder().withJson(json).build().libraries.inReadingOrder()
    }

internal fun List<Library>.inReadingOrder(): List<Library> = sortedWith(
    compareBy<Library> { ShownFirst.indexOf(it.uniqueId).takeIf { index -> index >= 0 } ?: ShownFirst.size }
        .thenBy(String.CASE_INSENSITIVE_ORDER, Library::name)
)

private val ShownFirst = listOf("com.maximillianleonov:cinemax", "font:gabarito", "font:figtree")
