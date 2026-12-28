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

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val MinGap = 16.dp
private val MinCover = 80.dp

internal data class PlayerSpacing(val cover: Int, val gap: Int)

internal fun playerSpacing(
    height: Int,
    others: Int,
    gaps: Int,
    minGap: Int,
    maxCover: Int,
    minCover: Int,
    maxGap: Int = Int.MAX_VALUE,
): PlayerSpacing {
    val free = height - others
    val room = (free - gaps * minGap).coerceAtMost(maxCover)
    val cover = if (room < minCover) 0 else room
    val gapCount = if (cover == 0) gaps - 1 else gaps
    return PlayerSpacing(cover, ((free - cover) / gapCount).coerceIn(minGap, maxGap))
}

/** Fills at least the height it gets. The cover gives way first; whatever is left over goes above and below it. */
@Composable
internal fun PlayerColumn(
    maxCover: Dp,
    maxGap: Dp,
    top: @Composable () -> Unit,
    cover: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(contents = listOf(top, cover, content), modifier = modifier) { (tops, covers, others), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0, maxHeight = Constraints.Infinity)
        val topPlaceables = tops.map { it.measure(loose) }
        val otherPlaceables = others.map { it.measure(loose) }
        val otherHeight = topPlaceables.sumOf { it.height } + otherPlaceables.sumOf { it.height }
        val itemCount = topPlaceables.size + otherPlaceables.size
        val width = constraints.maxWidth
        val spacing = playerSpacing(
            height = constraints.minHeight,
            others = otherHeight,
            gaps = itemCount + 1,
            minGap = MinGap.roundToPx(),
            maxCover = minOf(maxCover.roundToPx(), width),
            minCover = MinCover.roundToPx(),
            maxGap = if (maxGap == Dp.Infinity) Int.MAX_VALUE else maxGap.roundToPx(),
        )
        val coverPlaceable = covers
            .takeIf { spacing.cover > 0 }
            ?.map { it.measure(Constraints.fixed(spacing.cover, spacing.cover)) }
            .orEmpty()
        val gapCount = itemCount + if (spacing.cover > 0) 1 else 0
        val height = maxOf(constraints.minHeight, otherHeight + spacing.cover + gapCount * spacing.gap)
        val leftOver = height - otherHeight - spacing.cover - gapCount * spacing.gap

        layout(width, height) {
            var y = 0
            topPlaceables.forEach { placeable ->
                y += spacing.gap
                placeable.placeRelative((width - placeable.width) / 2, y)
                y += placeable.height
            }
            y += leftOver / 2
            coverPlaceable.forEach { placeable ->
                y += spacing.gap
                placeable.placeRelative((width - placeable.width) / 2, y)
                y += placeable.height
            }
            y += leftOver - leftOver / 2
            otherPlaceables.forEach { placeable ->
                y += spacing.gap
                placeable.placeRelative((width - placeable.width) / 2, y)
                y += placeable.height
            }
        }
    }
}
