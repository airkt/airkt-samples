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

import dev.lscythe.samples.midrow.core.ui.mapper.NoMovieRuntimeValue

internal data class WatchTime(val hours: Int, val minutes: Int, val isAtLeast: Boolean)

internal fun watchTime(runtimes: List<Int>): WatchTime? {
    val known = runtimes.filter { it != NoMovieRuntimeValue }
    if (known.isEmpty()) return null
    val total = known.sum()
    return WatchTime(
        hours = total / MinutesPerHour,
        minutes = total % MinutesPerHour,
        isAtLeast = known.size < runtimes.size
    )
}

private const val MinutesPerHour = 60
