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

package dev.lscythe.samples.galepod.ui.home

import androidx.compose.material3.adaptive.Posture
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.window.core.layout.WindowSizeClass
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ScaffoldDirectiveTest :
    FunSpec({
        fun panes(width: Int, height: Int, posture: Posture = Posture()) =
            calculateScaffoldDirective(WindowAdaptiveInfo(WindowSizeClass(width, height), posture))

        test("the podcast page opens beside the list from 840 wide") {
            panes(839, 800).maxHorizontalPartitions shouldBe 1
            panes(840, 800).maxHorizontalPartitions shouldBe 2
        }

        test("a phone on its side has one pane however wide it is") {
            panes(900, 390).maxHorizontalPartitions shouldBe 1
        }

        test("a half-folded window keeps one pane") {
            panes(673, 841, Posture(isTabletop = true)).maxVerticalPartitions shouldBe 1
        }
    })
