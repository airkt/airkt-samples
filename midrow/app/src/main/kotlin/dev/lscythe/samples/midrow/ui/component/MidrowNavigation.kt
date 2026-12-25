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

package dev.lscythe.samples.midrow.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowIcon
import dev.lscythe.samples.midrow.core.designsystem.component.midrowPressable
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme
import dev.lscythe.samples.midrow.core.ui.R
import dev.lscythe.samples.midrow.navigation.TopLevelDestination

@Composable
fun MidrowBottomBar(
    currentDestination: TopLevelDestination,
    onDestinationClick: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(color = MidrowTheme.colors.surface, shape = MidrowTheme.shapes.bottomBar)
            .windowInsetsPadding(
                BarInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                    .union(WindowInsets(bottom = 12.dp))
            )
            .padding(start = 14.dp, top = 8.dp, end = 14.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        TopLevelDestination.entries.forEach { destination ->
            NavigationItem(
                destination = destination,
                isSelected = destination == currentDestination,
                size = DpSize(width = 78.dp, height = 58.dp),
                iconSize = 22.dp,
                labelGap = 3.dp,
                onClick = { onDestinationClick(destination) }
            )
        }
    }
}

@Composable
fun MidrowSideRail(
    currentDestination: TopLevelDestination,
    onDestinationClick: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val windowHeight = with(LocalDensity.current) {
        LocalWindowInfo.current.containerSize.height.toDp()
    }
    val hasMark = windowHeight >= MinHeightWithMark
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(color = MidrowTheme.colors.surface, shape = RailShape)
            .windowInsetsPadding(
                BarInsets.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start)
            )
            .width(96.dp)
            .verticalScroll(rememberScrollState())
            .padding(vertical = if (hasMark) 28.dp else 12.dp)
            .selectableGroup(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (hasMark) {
            MidrowIcon(
                modifier = Modifier
                    .padding(bottom = 20.dp)
                    .size(44.dp),
                iconResourceId = R.drawable.ic_mark,
                contentDescription = null,
                tint = Color.Unspecified
            )
        }
        TopLevelDestination.entries.forEach { destination ->
            NavigationItem(
                destination = destination,
                isSelected = destination == currentDestination,
                size = DpSize(width = 72.dp, height = 64.dp),
                iconSize = 24.dp,
                labelGap = 4.dp,
                onClick = { onDestinationClick(destination) }
            )
        }
    }
}

@Composable
private fun NavigationItem(
    destination: TopLevelDestination,
    isSelected: Boolean,
    size: DpSize,
    iconSize: Dp,
    labelGap: Dp,
    onClick: () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) MidrowTheme.colors.accent else Color.Transparent,
        label = "container"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) MidrowTheme.colors.onAccent else MidrowTheme.colors.quietText,
        label = "content"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isSelected) SelectedIconScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "icon"
    )
    Column(
        modifier = Modifier
            .midrowPressable(
                shape = MidrowTheme.shapes.button,
                onClick = onClick,
                role = Role.Tab
            )
            .semantics { selected = isSelected }
            .background(containerColor)
            .width(size.width)
            .heightIn(min = size.height),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(labelGap, Alignment.CenterVertically)
    ) {
        MidrowIcon(
            modifier = Modifier
                .size(iconSize)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                },
            iconResourceId = destination.iconResourceId,
            contentDescription = null,
            tint = contentColor
        )
        val density = LocalDensity.current
        CompositionLocalProvider(
            LocalDensity provides Density(
                density = density.density,
                fontScale = density.fontScale.coerceAtMost(MaxLabelFontScale)
            )
        ) {
            Text(
                text = stringResource(id = destination.textResourceId),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MidrowTheme.typography.navigation
            )
        }
    }
}

/** The largest at which "Settings" and "Wishlist" still fit their fixed width. */
private const val MaxLabelFontScale = 1.3f
private val MinHeightWithMark = 480.dp

/** Leaves the keyboard out, so it covers the bar instead of lifting it. */
private val BarInsets: WindowInsets
    @Composable get() = WindowInsets.systemBars.union(WindowInsets.displayCutout)
private val RailShape = RoundedCornerShape(topEnd = 32.dp, bottomEnd = 32.dp)
private const val SelectedIconScale = 1.1f
