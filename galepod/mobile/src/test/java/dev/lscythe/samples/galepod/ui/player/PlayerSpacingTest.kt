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

package dev.lscythe.samples.galepod.ui.player

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class PlayerSpacingTest :
    FunSpec({
        test("a tall page shows the whole cover and shares the rest between the gaps") {
            playerSpacing(height = 800, others = 400, gaps = 4, minGap = 16, maxCover = 272, minCover = 80) shouldBe
                PlayerSpacing(cover = 272, gap = 32)
        }

        test("a lower page shrinks the cover before it scrolls") {
            playerSpacing(height = 600, others = 400, gaps = 4, minGap = 16, maxCover = 272, minCover = 80) shouldBe
                PlayerSpacing(cover = 136, gap = 16)
        }

        test("a cover too small to read is left out, and its gap with it") {
            playerSpacing(height = 530, others = 400, gaps = 4, minGap = 16, maxCover = 272, minCover = 80) shouldBe
                PlayerSpacing(cover = 0, gap = 43)
        }

        test("a very tall page stops growing its gaps") {
            playerSpacing(height = 1000, others = 400, gaps = 4, minGap = 16, maxCover = 400, minCover = 80, maxGap = 28) shouldBe
                PlayerSpacing(cover = 400, gap = 28)
        }

        test("a page too low for its controls keeps the smallest gap") {
            playerSpacing(height = 300, others = 400, gaps = 4, minGap = 16, maxCover = 272, minCover = 80) shouldBe
                PlayerSpacing(cover = 0, gap = 16)
        }
    })
