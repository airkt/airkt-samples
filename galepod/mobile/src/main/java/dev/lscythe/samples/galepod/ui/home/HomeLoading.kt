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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.galepod.ui.shared.LoadingShape
import dev.lscythe.samples.galepod.ui.shared.loadingPulse

private val ChipWidths = listOf(104.dp, 92.dp, 150.dp)
private val TitleWidths = listOf(250.dp, 212.dp, 234.dp, 190.dp)

@Composable
fun HomeLoading(modifier: Modifier = Modifier) {
    Column(modifier.loadingPulse()) {
        ShapeRail(spacing = 8.dp) {
            items(ChipWidths) { LoadingShape(Modifier.size(width = it, height = 44.dp)) }
        }
        ShapeRail(spacing = 12.dp, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)) {
            items(3) { LoadingShape(Modifier.size(136.dp), MaterialTheme.shapes.medium) }
        }
        TitleWidths.forEach { EpisodeLoadingRow(titleWidth = it) }
    }
}

@Composable
private fun ShapeRail(spacing: Dp, modifier: Modifier = Modifier, shapes: LazyListScope.() -> Unit) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(spacing),
        contentPadding = PaddingValues(horizontal = 20.dp),
        userScrollEnabled = false,
        modifier = modifier,
        content = shapes,
    )
}

@Composable
private fun EpisodeLoadingRow(titleWidth: Dp) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        LoadingShape(Modifier.size(64.dp), MaterialTheme.shapes.small)
        Column(verticalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.weight(1f)) {
            LoadingShape(Modifier.widthIn(max = 163.dp).fillMaxWidth().height(12.dp))
            LoadingShape(Modifier.widthIn(max = titleWidth).fillMaxWidth().height(18.dp))
            LoadingShape(Modifier.size(width = 104.dp, height = 44.dp))
        }
    }
}
