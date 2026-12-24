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

package dev.lscythe.samples.midrow.core.network.model.common

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class NetworkGenreWithIdTest : FunSpec({
    test("finds a genre by its TMDB id") {
        NetworkGenreWithId[18] shouldBe NetworkGenreWithId.DRAMA
    }

    test("has no genre for an id the app doesn't know") {
        NetworkGenreWithId[424242] shouldBe null
    }
})
