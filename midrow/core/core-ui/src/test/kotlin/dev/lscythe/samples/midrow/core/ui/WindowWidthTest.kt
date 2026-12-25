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

import androidx.compose.ui.unit.dp
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class WindowWidthTest : FunSpec({
    test("changes at 600 and 840 dp") {
        listOf(599, 600, 839, 840).map { WindowWidth.of(it.dp) } shouldBe listOf(
            WindowWidth.Compact,
            WindowWidth.Medium,
            WindowWidth.Medium,
            WindowWidth.Expanded
        )
    }
})
