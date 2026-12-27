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

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class PodcastCardSizes(val discover: Dp, val firstFollowed: Dp, val followed: Dp, val gap: Dp) {
    Phone(discover = 148.dp, firstFollowed = 200.dp, followed = 164.dp, gap = 12.dp),
    WideWindow(discover = 180.dp, firstFollowed = 230.dp, followed = 190.dp, gap = 16.dp),
    BesidePodcastPane(discover = 180.dp, firstFollowed = 212.dp, followed = 190.dp, gap = 16.dp),
}
