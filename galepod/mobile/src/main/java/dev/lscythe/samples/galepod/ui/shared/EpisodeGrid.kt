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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import dev.lscythe.samples.galepod.util.fullWidthItem

private val MinColumnWidth = 362.dp
private val ColumnGap = 12.dp

internal fun episodeColumns(width: Dp): Int = ((width + ColumnGap) / (MinColumnWidth + ColumnGap)).toInt().coerceAtLeast(1)

/** A scrolling page that shows its episodes in as many columns as fit. */
@Composable
fun EpisodeGrid(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    state: LazyGridState = rememberLazyGridState(),
    content: LazyGridScope.(columns: Int) -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val columns = episodeColumns(maxWidth)
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            state = state,
            horizontalArrangement = Arrangement.spacedBy(ColumnGap),
            contentPadding = contentPadding,
            modifier = Modifier.fillMaxSize(),
        ) {
            content(columns)
        }
    }
}

/**
 * Episodes with a rule under every row. A rule is drawn at the top of the next row, because episodes next to each other
 * can differ in height.
 */
fun <T> LazyGridScope.episodeRows(items: List<T>, columns: Int, key: (T) -> Any, row: @Composable (T) -> Unit) {
    if (items.isEmpty()) return

    itemsIndexed(
        items = items,
        key = { _, item -> key(item) },
        contentType = { _, _ -> "episode" },
    ) { index, item ->
        Column(Modifier.animateItem()) {
            if (index >= columns) EpisodeRule(columns)
            row(item)
        }
    }

    val inLastRow = (items.size - 1) % columns + 1
    if (items.size > columns) {
        items(columns - inLastRow, contentType = { "episode_rule" }) { EpisodeRule(columns) }
    }
    fullWidthItem(key = "last_episode_rule", contentType = "episode_rule") {
        Row(horizontalArrangement = Arrangement.spacedBy(ColumnGap)) {
            repeat(columns) { column ->
                if (column < inLastRow) EpisodeRule(columns, Modifier.weight(1f)) else Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun EpisodeRule(columns: Int, modifier: Modifier = Modifier) {
    HorizontalDivider(
        thickness = 1.dp,
        color = GalepodTheme.colors.fill,
        modifier = modifier.padding(horizontal = if (columns == 1) 20.dp else 0.dp),
    )
}
