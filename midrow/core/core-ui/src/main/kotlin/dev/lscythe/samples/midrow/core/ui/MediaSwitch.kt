/*
 * Copyright 2022 Afig Aliyev
 * Modified by AirKt for Midrow, 2026.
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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme
import dev.lscythe.samples.midrow.core.ui.common.MediaTab
import kotlinx.coroutines.launch

@Composable
fun MidrowMediaSwitch(
    selected: MediaTab,
    onSelect: (MediaTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MidrowTheme.colors.surface,
                shape = MidrowTheme.shapes.segmentedSwitch
            )
            .padding(4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        MediaTab.entries.forEach { tab ->
            Segment(
                modifier = Modifier.weight(1f),
                tab = tab,
                selected = tab == selected,
                onClick = { onSelect(tab) }
            )
        }
    }
}

@Composable
private fun Segment(
    tab: MediaTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(MidrowTheme.shapes.control)
            .background(if (selected) MidrowTheme.colors.accent else Color.Transparent)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(id = tab.titleResourceId),
            color = if (selected) MidrowTheme.colors.onAccent else MidrowTheme.colors.quietText,
            style = MidrowTheme.typography.label
        )
    }
}

@Composable
fun MediaTabPager(
    moviesTabContent: @Composable () -> Unit,
    tvShowsTabContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = MediaTab.entries::size)

    Column(modifier = modifier.fillMaxSize()) {
        MidrowMediaSwitch(
            modifier = Modifier.padding(horizontal = 20.dp),
            selected = MediaTab.entries[pagerState.currentPage],
            onSelect = { tab ->
                coroutineScope.launch { pagerState.animateScrollToPage(tab.ordinal) }
            }
        )
        HorizontalPager(
            modifier = Modifier.fillMaxSize(),
            state = pagerState
        ) { page ->
            when (MediaTab.entries[page]) {
                MediaTab.Movies -> moviesTabContent()
                MediaTab.TvShows -> tvShowsTabContent()
            }
        }
    }
}
