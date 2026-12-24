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

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowSwipeRefresh
import dev.lscythe.samples.midrow.core.ui.mapper.asUserMessage
import dev.lscythe.samples.midrow.core.ui.util.isEmpty
import dev.lscythe.samples.midrow.core.ui.util.isLoading

/** Shows what is cached first, then loads more as the reader scrolls. */
@Composable
fun <T : Any> MidrowPagedList(
    items: LazyPagingItems<T>,
    asMediaItem: (T) -> MediaItem,
    onClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    emptyContent: @Composable () -> Unit = {}
) {
    val refresh = items.loadState.refresh
    MidrowSwipeRefresh(
        modifier = modifier,
        isRefreshing = refresh.isLoading,
        onRefresh = items::refresh
    ) {
        val shown = when {
            items.itemCount > 0 -> Shown.Rows
            refresh is LoadState.Error -> Shown.Error
            items.isEmpty() && !refresh.isLoading -> Shown.Nothing
            else -> Shown.Skeleton
        }
        Crossfade(targetState = shown, label = "list") {
            when (it) {
                Shown.Rows -> Rows(items = items, asMediaItem = asMediaItem, onClick = onClick)

                Shown.Error -> (refresh as? LoadState.Error)?.let { failure ->
                    MidrowErrorView(
                        modifier = Modifier.fillMaxSize(),
                        message = failure.error.asUserMessage(),
                        onRetry = items::retry
                    )
                }

                Shown.Nothing -> emptyContent()

                Shown.Skeleton -> Skeleton()
            }
        }
    }
}

private enum class Shown { Rows, Error, Nothing, Skeleton }

@Composable
private fun <T : Any> Rows(
    items: LazyPagingItems<T>,
    asMediaItem: (T) -> MediaItem,
    onClick: (Int) -> Unit
) {
    val append = items.loadState.append
    val failure = listOf(append, items.loadState.refresh).firstNotNullOfOrNull { it as? LoadState.Error }
    ListGrid {
        items(count = items.itemCount) { index ->
            val item = items[index]?.let(asMediaItem)
            if (item == null) {
                MidrowListRowSkeleton()
            } else {
                MidrowListRow(item = item, onClick = { onClick(item.id) })
            }
        }
        if (append.isLoading) {
            item { MidrowListRowSkeleton() }
        }
        if (failure != null) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                MidrowErrorCard(message = failure.error.asUserMessage(), onRetry = items::retry)
            }
        }
    }
}

@Composable
private fun Skeleton() {
    ListGrid {
        items(count = 10) { MidrowListRowSkeleton() }
    }
}

@Composable
private fun ListGrid(content: LazyGridScope.() -> Unit) {
    val columns = if (currentWindowWidth() == WindowWidth.Expanded) 2 else 1
    LazyVerticalGrid(
        modifier = Modifier.fillMaxSize(),
        columns = GridCells.Fixed(columns),
        contentPadding = PaddingValues(start = 20.dp, top = 22.dp, end = 20.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        content()
        item(span = { GridItemSpan(maxLineSpan) }) {
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.safeDrawing))
        }
    }
}
