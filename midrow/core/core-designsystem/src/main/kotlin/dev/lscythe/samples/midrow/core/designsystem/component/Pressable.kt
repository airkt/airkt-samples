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

package dev.lscythe.samples.midrow.core.designsystem.component

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme

/** Clips to [shape] and shrinks a little while a finger is down. */
fun Modifier.midrowPressable(
    shape: Shape,
    onClick: () -> Unit,
    role: Role = Role.Button
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    shrinkOnPress(interactionSource)
        .midrowFocusOutline(interactionSource, shape)
        .clip(shape)
        .clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            role = role,
            onClick = onClick
        )
}

fun Modifier.midrowFocusOutline(
    interactionSource: InteractionSource,
    shape: Shape
): Modifier = composed {
    val isFocused by interactionSource.collectIsFocusedAsState()
    val color = MidrowTheme.colors.accent
    if (!isFocused) return@composed this
    drawWithContent {
        drawContent()
        val outset = (FocusOutlineGap + FocusOutlineWidth / 2).toPx()
        val outlined = Size(width = size.width + 2 * outset, height = size.height + 2 * outset)
        translate(left = -outset, top = -outset) {
            drawOutline(
                outline = shape.createOutline(outlined, layoutDirection, this),
                color = color,
                style = Stroke(width = FocusOutlineWidth.toPx())
            )
        }
    }
}

internal fun Modifier.shrinkOnPress(interactionSource: InteractionSource): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) PressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "press"
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

private const val PressedScale = 0.96f
private val FocusOutlineGap = 2.dp
private val FocusOutlineWidth = 3.dp
