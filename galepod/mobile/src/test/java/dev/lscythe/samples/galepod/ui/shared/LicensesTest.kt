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

package dev.lscythe.samples.galepod.ui.shared

import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.entity.License
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf

class LicensesTest :
    FunSpec({
        test("Jetcaster and the font come before the libraries, which are sorted by name") {
            val libraries = listOf(
                library("com.squareup.okhttp3:okhttp", "okhttp"),
                library("font:archivo", "Archivo"),
                library("androidx.activity:activity", "Activity"),
                library("com.example.jetcaster:jetcaster", "Jetcaster"),
            )

            libraries.inReadingOrder().map(Library::name) shouldBe listOf("Jetcaster", "Archivo", "Activity", "okhttp")
        }

        test("a library shows its version and license, or its copyright line when it has one") {
            val okhttp = library("com.squareup.okhttp3:okhttp", "okhttp")

            okhttp.copy(artifactVersion = "5.4.0").detail shouldBe "5.4.0, Apache License 2.0"
            okhttp.copy(artifactVersion = "").detail shouldBe "Apache License 2.0"
            okhttp.copy(description = "Copyright 2020 Someone").detail shouldBe "Copyright 2020 Someone\nApache License 2.0"
        }
    })

private fun library(uniqueId: String, name: String) = Library(
    uniqueId = uniqueId,
    artifactVersion = null,
    name = name,
    description = null,
    website = null,
    developers = persistentListOf(),
    organization = null,
    scm = null,
    licenses = persistentSetOf(License(name = "Apache License 2.0", url = null, hash = "Apache-2.0")),
)
