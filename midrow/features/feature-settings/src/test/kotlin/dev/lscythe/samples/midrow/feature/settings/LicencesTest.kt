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

import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.entity.License
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf

class LicencesTest : FunSpec({
    test("Cinemax and the fonts come before the libraries, which are sorted by name") {
        val libraries = listOf(
            library("com.squareup.okhttp3:okhttp", "okhttp"),
            library("font:figtree", "Figtree"),
            library("androidx.activity:activity", "Activity"),
            library("font:gabarito", "Gabarito"),
            library("com.maximillianleonov:cinemax", "Cinemax")
        )

        libraries.inReadingOrder().map(Library::name) shouldBe
            listOf("Cinemax", "Gabarito", "Figtree", "Activity", "okhttp")
    }

    test("a library without a version shows only its licence") {
        val apache = License(name = "Apache License 2.0", url = null, hash = "Apache-2.0")

        listOf(null, "", "2.1.5").map { version ->
            library("a:b", "B").copy(artifactVersion = version, licenses = persistentSetOf(apache)).detail
        } shouldBe listOf("Apache License 2.0", "Apache License 2.0", "2.1.5, Apache License 2.0")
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
    scm = null
)
