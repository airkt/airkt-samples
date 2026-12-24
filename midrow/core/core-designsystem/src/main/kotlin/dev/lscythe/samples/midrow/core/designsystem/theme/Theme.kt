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

package dev.lscythe.samples.midrow.core.designsystem.theme

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

@Composable
fun MidrowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkMidrowColors else LightMidrowColors
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        shapes = Shapes,
        typography = Typography
    ) {
        CompositionLocalProvider(
            LocalMidrowColors provides colors,
            LocalContentColor provides colors.text,
            LocalIndication provides midrowRipple(color = colors.accent)
        ) {
            ProvideTextStyle(value = MidrowTheme.typography.body, content = content)
        }
    }
}

object MidrowTheme {
    val colors: MidrowColors
        @Composable
        @ReadOnlyComposable
        get() = LocalMidrowColors.current

    val shapes: MidrowShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalMidrowShapes.current

    val typography: MidrowTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalMidrowTypography.current

    val spacing: MidrowSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalMidrowSpacing.current
}
