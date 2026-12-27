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

import androidx.compose.ui.unit.dp
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class EpisodeGridTest :
    FunSpec({
        listOf(
            200 to 1,
            390 to 1,
            612 to 1,
            735 to 1,
            736 to 2,
            800 to 2,
            884 to 2,
            1110 to 3,
        ).forEach { (width, columns) ->
            test("a list $width wide has $columns columns") {
                episodeColumns(width.dp) shouldBe columns
            }
        }
    })
