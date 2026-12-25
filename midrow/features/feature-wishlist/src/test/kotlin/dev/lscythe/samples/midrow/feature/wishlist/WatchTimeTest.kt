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

package dev.lscythe.samples.midrow.feature.wishlist

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class WatchTimeTest : FunSpec({
    test("runtimes add up to hours and minutes") {
        watchTime(listOf(112, 118, 124, 101)) shouldBe
            WatchTime(hours = 7, minutes = 35, isAtLeast = false)
    }

    test("a movie without a runtime makes the total a minimum") {
        watchTime(listOf(112, 0, 231)) shouldBe
            WatchTime(hours = 5, minutes = 43, isAtLeast = true)
    }

    test("there is no total when no movie has a runtime") {
        watchTime(listOf(0, 0)) shouldBe null
        watchTime(emptyList()) shouldBe null
    }

    test("a total under an hour has no hours, a round one has no minutes") {
        watchTime(listOf(52)) shouldBe WatchTime(hours = 0, minutes = 52, isAtLeast = false)
        watchTime(listOf(60, 60)) shouldBe WatchTime(hours = 2, minutes = 0, isAtLeast = false)
    }
})
