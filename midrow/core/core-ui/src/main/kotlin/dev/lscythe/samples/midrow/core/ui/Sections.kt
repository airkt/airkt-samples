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

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowIconButton
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme

@Composable
fun MidrowSection(
    @StringRes titleResourceId: Int,
    modifier: Modifier = Modifier,
    onSeeAllClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        MidrowSectionHeader(titleResourceId = titleResourceId, onSeeAllClick = onSeeAllClick)
        content()
    }
}

@Composable
fun MidrowSectionHeader(
    @StringRes titleResourceId: Int,
    modifier: Modifier = Modifier,
    onSeeAllClick: (() -> Unit)? = null
) {
    val title = stringResource(id = titleResourceId)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(start = 20.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
            text = title,
            style = MidrowTheme.typography.sectionTitle
        )
        if (onSeeAllClick != null) {
            MidrowIconButton(
                iconResourceId = R.drawable.ic_arrow_forward,
                contentDescription = stringResource(id = R.string.see_all, title),
                onClick = onSeeAllClick,
                containerColor = Color.Transparent,
                tint = MidrowTheme.colors.accent
            )
        }
    }
}

@Composable
fun <T> MidrowPosterRail(
    items: List<T>,
    modifier: Modifier = Modifier,
    itemContent: @Composable (T) -> Unit
) {
    MidrowRail(
        items = items,
        modifier = modifier,
        gap = if (currentWindowWidth() == WindowWidth.Compact) 12.dp else 16.dp,
        itemContent = itemContent
    )
}

@Composable
fun <T> MidrowRail(
    items: List<T>,
    modifier: Modifier = Modifier,
    gap: Dp = 12.dp,
    itemContent: @Composable (T) -> Unit
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(gap),
        contentPadding = PaddingValues(horizontal = 20.dp)
    ) {
        items(items = items) { itemContent(it) }
    }
}

@Composable
fun MidrowRankedList(
    items: List<MediaItem>,
    onClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(start = 14.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(rankedRowGap())
    ) {
        items.forEachIndexed { index, item ->
            MidrowRankedRow(rank = index + 1, item = item, onClick = { onClick(item.id) })
        }
    }
}

@Composable
fun MidrowRankedListSkeleton(count: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(rankedRowGap())
    ) { repeat(count) { MidrowRankedRowSkeleton() } }
}

@Composable
private fun rankedRowGap() = if (currentWindowWidth() == WindowWidth.Compact) 14.dp else 17.dp
