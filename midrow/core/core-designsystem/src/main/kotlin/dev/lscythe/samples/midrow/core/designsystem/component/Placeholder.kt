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

import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme

@Composable
fun MidrowImagePlaceholder(
    modifier: Modifier = Modifier,
    color: Color = MidrowTheme.colors.primarySoft
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .midrowPlaceholder(color = color)
    )
}

fun Modifier.midrowPlaceholder() = composed {
    midrowPlaceholder(color = MidrowTheme.colors.primarySoft)
}

fun Modifier.midrowPlaceholder(
    color: Color,
    shape: Shape? = null
) = composed {
    // The pulse ends on its target when animations are turned off, so the target is full strength.
    val pulse = rememberInfiniteTransition(label = "placeholder").animateFloat(
        initialValue = FaintAlpha,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = HalfPulseMillis, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )
    graphicsLayer { alpha = pulse.value }
        .background(color = color, shape = shape ?: MidrowTheme.shapes.medium)
}

private const val FaintAlpha = 0.55f
private const val HalfPulseMillis = 800
