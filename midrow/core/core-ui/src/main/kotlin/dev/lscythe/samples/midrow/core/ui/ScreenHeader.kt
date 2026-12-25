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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowIcon
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme

/** Puts the title over [mediaSwitch] in a narrow window and beside it in a wider one. */
@Composable
fun MidrowScreenHeader(
    @StringRes titleResourceId: Int,
    modifier: Modifier = Modifier,
    style: TextStyle = MidrowTheme.typography.heading,
    hasMark: Boolean = false,
    gap: Dp = 20.dp,
    onBackClick: (() -> Unit)? = null,
    mediaSwitch: @Composable ((Modifier) -> Unit)? = null
) {
    val padded = modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
    val windowWidth = currentWindowWidth()
    val isCompact = windowWidth == WindowWidth.Compact
    val title: @Composable (Modifier) -> Unit = {
        Title(
            modifier = it,
            titleResourceId = titleResourceId,
            style = if (isCompact) {
                style
            } else {
                MidrowTheme.typography.brand.copy(fontSize = 34.sp, lineHeight = 36.sp)
            },
            hasMark = hasMark && isCompact,
            onBackClick = onBackClick
        )
    }
    // The back button leaves too little room for a long title beside the switch.
    if (isCompact || (windowWidth == WindowWidth.Medium && onBackClick != null)) {
        Column(modifier = padded, verticalArrangement = Arrangement.spacedBy(gap)) {
            title(Modifier)
            mediaSwitch?.invoke(Modifier)
        }
    } else {
        Row(
            modifier = padded,
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            title(Modifier.weight(1f))
            mediaSwitch?.invoke(Modifier.width(260.dp))
        }
    }
}

@Composable
fun screenTopPadding() = if (currentWindowWidth() == WindowWidth.Compact) 16.dp else 28.dp

@Composable
private fun Title(
    @StringRes titleResourceId: Int,
    style: TextStyle,
    hasMark: Boolean,
    onBackClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(if (hasMark) 10.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBackClick != null) {
            MidrowBackButton(onClick = onBackClick)
        }
        if (hasMark) {
            MidrowIcon(
                modifier = Modifier.size(34.dp),
                iconResourceId = R.drawable.ic_mark,
                contentDescription = null,
                tint = Color.Unspecified
            )
        }
        Text(
            modifier = Modifier.semantics { heading() },
            text = stringResource(id = titleResourceId),
            style = style,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
