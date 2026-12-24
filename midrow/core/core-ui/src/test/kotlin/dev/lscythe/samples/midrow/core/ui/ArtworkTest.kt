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

package dev.lscythe.samples.midrow.core.ui

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ArtworkTest : FunSpec({
    test("wide art uses the backdrop") {
        wideArtwork(backdropPath = "/backdrop.jpg", posterPath = "/poster.jpg") shouldBe
            Artwork("/backdrop.jpg", ArtworkSize.Wide)
    }

    test("wide art falls back to a tall poster") {
        wideArtwork(backdropPath = null, posterPath = "/poster.jpg") shouldBe
            Artwork("/poster.jpg", ArtworkSize.TallPoster)
    }

    test("there is no art without a backdrop and a poster") {
        wideArtwork(backdropPath = null, posterPath = null) shouldBe null
    }

    test("the address holds the size and the path") {
        Artwork("/poster.jpg", ArtworkSize.SmallPoster).url shouldBe
            "https://image.tmdb.org/t/p/w342/poster.jpg"
    }
})
