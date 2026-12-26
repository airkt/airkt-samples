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

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import dev.lscythe.samples.galepod.designsystem.theme.GalepodType
import dev.lscythe.samples.galepod.ui.home.HomeCategory

/** The free space between the end of a scrolling page and the dock. */
val DockContentGap = 24.dp

/** The free space between a snackbar and the dock. */
val DockSnackbarGap = 14.dp

private val ShadowHeight = 12.dp

/**
 * The surface over the bottom of a page, for the mini player and the tabs. Without either it is only as tall as the
 * navigation bar, so [onHeightChange] is always what the page has to keep free.
 */
@Composable
fun Dock(
    hasMiniPlayer: Boolean,
    miniPlayer: @Composable () -> Unit,
    onHeightChange: (Dp) -> Unit,
    modifier: Modifier = Modifier,
    tabs: (@Composable () -> Unit)? = null,
) {
    val density = LocalDensity.current
    val isEmpty = !hasMiniPlayer && tabs == null
    val minBottomSpace = when {
        isEmpty -> 0.dp
        tabs != null -> 20.dp
        else -> 22.dp
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { onHeightChange(with(density) { it.height.toDp() }) }
            .then(if (isEmpty) Modifier else Modifier.dockSurface()),
    ) {
        AnimatedVisibility(
            visible = hasMiniPlayer,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            miniPlayer()
        }
        tabs?.invoke()
        Spacer(
            Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars.union(WindowInsets(bottom = minBottomSpace))),
        )
    }
}

@Composable
private fun Modifier.dockSurface(): Modifier {
    val shadow = Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.12f)))
    return drawBehind {
        val height = ShadowHeight.toPx()
        drawContext.transform.translate(0f, -height)
        drawRect(shadow, topLeft = Offset.Zero, size = Size(size.width, height))
        drawContext.transform.translate(0f, height)
    }
        .background(GalepodTheme.colors.card)
        // Without this a tap between the tabs would reach the list below the dock.
        .pointerInput(Unit) {}
}

@Composable
fun HomeTabs(selected: HomeCategory, onSelect: (HomeCategory) -> Unit, modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup()
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        HomeTab(
            text = stringResource(R.string.library_toolbar),
            icon = R.drawable.ic_library,
            isSelected = selected == HomeCategory.Library,
            onClick = { onSelect(HomeCategory.Library) },
        )
        HomeTab(
            text = stringResource(R.string.discover_toolbar),
            icon = R.drawable.ic_discover,
            isSelected = selected == HomeCategory.Discover,
            onClick = { onSelect(HomeCategory.Discover) },
        )
    }
}

@Composable
private fun RowScope.HomeTab(text: String, @DrawableRes icon: Int, isSelected: Boolean, onClick: () -> Unit) {
    val colors = GalepodTheme.colors
    val contentColor = if (isSelected) colors.text else colors.textQuiet
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .pressable(CircleShape, if (isSelected) colors.fill else Color.Transparent, onClick, role = Role.Tab)
            .semantics { this.selected = isSelected }
            .padding(horizontal = 8.dp),
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = contentColor, modifier = Modifier.size(21.dp))
        Text(text, style = GalepodType.tab, color = contentColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
