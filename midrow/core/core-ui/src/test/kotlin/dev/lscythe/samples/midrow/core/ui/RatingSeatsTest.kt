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
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe

class RatingSeatsTest : FunSpec({
    test("no seat is lit without a rating") {
        seatFills(0.0) shouldBe List(10) { 0f }
    }

    test("a rating below one lights part of the first seat") {
        val fills = seatFills(0.4)

        fills.first() shouldBe (0.4f plusOrMinus Tolerance)
        fills.drop(1) shouldBe List(9) { 0f }
    }

    test("8.4 lights eight seats and 40% of the ninth") {
        val fills = seatFills(8.4)

        fills shouldHaveSize 10
        fills.take(8) shouldBe List(8) { 1f }
        fills[8] shouldBe (0.4f plusOrMinus Tolerance)
        fills[9] shouldBe 0f
    }

    test("a full rating lights every seat") {
        seatFills(10.0) shouldBe List(10) { 1f }
    }
})

private const val Tolerance = 0.001f
