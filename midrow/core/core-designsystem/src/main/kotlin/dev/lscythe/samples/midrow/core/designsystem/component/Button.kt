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

package dev.lscythe.samples.midrow.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme

@Composable
fun MidrowButton(
    @StringRes textResourceId: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes iconResourceId: Int? = null,
    quiet: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val containerColor by animateColorAsState(
        targetValue = if (quiet) MidrowTheme.colors.raised else MidrowTheme.colors.accent,
        label = "container"
    )
    val contentColor by animateColorAsState(
        targetValue = if (quiet) MidrowTheme.colors.text else MidrowTheme.colors.onAccent,
        label = "content"
    )
    Button(
        onClick = onClick,
        modifier = modifier
            .shrinkOnPress(interactionSource)
            .midrowFocusOutline(interactionSource, MidrowTheme.shapes.button)
            .heightIn(min = 56.dp),
        interactionSource = interactionSource,
        shape = MidrowTheme.shapes.button,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
    ) {
        if (iconResourceId != null) {
            AnimatedContent(
                targetState = iconResourceId,
                transitionSpec = { (scaleIn(IconPop) + fadeIn()) togetherWith fadeOut() },
                label = "icon"
            ) {
                MidrowIcon(
                    iconResourceId = it,
                    contentDescription = null,
                    modifier = Modifier.size(IconSize)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
        }
        Text(
            text = stringResource(id = textResourceId),
            textAlign = TextAlign.Center,
            style = MidrowTheme.typography.button
        )
    }
}

@Composable
fun MidrowIconButton(
    @DrawableRes iconResourceId: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MidrowTheme.colors.raised,
    tint: Color = MidrowTheme.colors.text
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .midrowPressable(shape = MidrowTheme.shapes.control, onClick = onClick)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        MidrowIcon(
            iconResourceId = iconResourceId,
            contentDescription = contentDescription,
            modifier = Modifier.size(IconSize),
            tint = tint
        )
    }
}

private val IconSize = 22.dp
private val IconPop = spring<Float>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessMedium
)
