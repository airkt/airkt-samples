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

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.midrow.core.designsystem.component.midrowFocusOutline
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme
import dev.lscythe.samples.midrow.core.ui.common.MediaTab

@Composable
fun MidrowMediaSwitch(
    selected: MediaTab,
    onSelect: (MediaTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val position = animateFloatAsState(
        targetValue = selected.ordinal.toFloat(),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "switch"
    )
    val thumbColor = MidrowTheme.colors.accent
    val thumbShape = MidrowTheme.shapes.control
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MidrowTheme.colors.surface,
                shape = MidrowTheme.shapes.segmentedSwitch
            )
            .padding(4.dp)
            .drawBehind {
                val gap = SegmentGap.toPx()
                val thumb = Size((size.width - gap) / 2, size.height)
                val fromStart = position.value * (thumb.width + gap)
                val isRtl = layoutDirection == LayoutDirection.Rtl
                translate(left = if (isRtl) size.width - thumb.width - fromStart else fromStart) {
                    drawOutline(
                        outline = thumbShape.createOutline(thumb, layoutDirection, this),
                        color = thumbColor
                    )
                }
            }
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(SegmentGap)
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
    val color by animateColorAsState(
        targetValue = if (selected) MidrowTheme.colors.onAccent else MidrowTheme.colors.quietText,
        label = "segment"
    )
    val interactionSource = remember { MutableInteractionSource() }
    val shape = MidrowTheme.shapes.control
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .midrowFocusOutline(interactionSource, shape)
            .clip(shape)
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Tab,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(id = tab.titleResourceId),
            color = color,
            style = MidrowTheme.typography.label
        )
    }
}

private val SegmentGap = 4.dp
