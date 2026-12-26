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

import dev.lscythe.samples.galepod.ui.player.computeSliderFractions
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe

class SockPiecesTest :
    FunSpec({
        test("a phone wide bar has 12 stripes") {
            sockPieces(width = 350f, played = 0f, loaded = 0f) shouldHaveSize 12
        }

        test("a bar of 520 has 18 stripes") {
            sockPieces(width = 520f, played = 0f, loaded = 0f) shouldHaveSize 18
        }

        test("a narrow bar keeps 8 stripes") {
            sockPieces(width = 100f, played = 0f, loaded = 0f) shouldHaveSize 8
        }

        test("a bar without room has no pieces") {
            sockPieces(width = 0f, played = 0.5f, loaded = 0.5f) shouldHaveSize 0
        }

        test("a stripe changes color at the played position") {
            val pieces = sockPieces(width = 240f, played = 0.3125f, loaded = 0.3125f)

            pieces.filter { it.stripe == 2 } shouldContainExactly listOf(
                SockPiece(stripe = 2, start = 60f, end = 75f, part = SockPart.Played),
                SockPiece(stripe = 2, start = 75f, end = 90f, part = SockPart.ToCome),
            )
        }

        test("one stripe can hold played, loaded and to come") {
            sockPieces(width = 240f, played = 0.03125f, loaded = 0.0625f)
                .filter { it.stripe == 0 }
                .map { it.part } shouldContainExactly
                listOf(SockPart.Played, SockPart.Loaded, SockPart.ToCome)
        }

        test("the pieces fill the bar without gaps") {
            val pieces = sockPieces(width = 350f, played = 0.675f, loaded = 0.82f)

            pieces.first().start shouldBe 0f
            pieces.last().end shouldBe (350f plusOrMinus 0.01f)
            pieces.zipWithNext().forEach { (left, right) -> right.start shouldBe left.end }
        }

        test("loaded behind played doesn't hide what was played") {
            sockPieces(width = 240f, played = 0.5f, loaded = 0.25f).map { it.part }.toSet() shouldBe
                setOf(SockPart.Played, SockPart.ToCome)
        }

        test("nothing is played or loaded while the length is unknown") {
            val (played, loaded) = computeSliderFractions(positionMs = 5_000L, bufferedMs = 9_000L, durationMs = 0L)

            sockPieces(width = 350f, played = played, loaded = loaded).map { it.part }.toSet() shouldBe
                setOf(SockPart.ToCome)
        }
    })
