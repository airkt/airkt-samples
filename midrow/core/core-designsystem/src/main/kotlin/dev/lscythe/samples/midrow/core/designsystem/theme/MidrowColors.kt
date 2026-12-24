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

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class MidrowColors(
    val ground: Color,
    val surface: Color,
    val raised: Color,
    val accent: Color,
    val onAccent: Color,
    val text: Color,
    val quietText: Color,
    val star: Color,
    val divider: Color,
    val error: Color,
    val status: Color,
    val onStatus: Color
) {
    val primaryDark get() = ground
    val primarySoft get() = surface
    val primaryBlue get() = accent
    val secondaryGreen get() = accent
    val secondaryOrange get() = star
    val secondaryRed get() = error
    val white get() = text
    val whiteGrey get() = quietText
    val grey get() = quietText
}

internal val DarkMidrowColors = MidrowColors(
    ground = Color(0xFF0E211C),
    surface = Color(0xFF17332B),
    raised = Color(0xFF234A3F),
    accent = Color(0xFFFF9FBE),
    onAccent = Color(0xFF0E211C),
    text = Color(0xFFFFF0F3),
    quietText = Color(0xFFA9C4BA),
    star = Color(0xFFFFE08A),
    divider = Color(0xFF2F5F52),
    error = Color(0xFFFFB59E),
    status = Color(0xFFFFF0F3),
    onStatus = Color(0xFF0E211C)
)

internal val LightMidrowColors = MidrowColors(
    ground = Color(0xFFFFF0F3),
    surface = Color(0xFFFFFFFF),
    raised = Color(0xFFFFDAE4),
    accent = Color(0xFF12483B),
    onAccent = Color(0xFFFFF0F3),
    text = Color(0xFF10261F),
    quietText = Color(0xFF4F665D),
    star = Color(0xFF8A5200),
    divider = Color(0xFFF0BFCD),
    error = Color(0xFFA3301A),
    status = Color(0xFF10261F),
    onStatus = Color(0xFFFFF0F3)
)

internal val DarkColorScheme = darkColorScheme().withMidrowColors(DarkMidrowColors)
internal val LightColorScheme = lightColorScheme().withMidrowColors(LightMidrowColors)

private fun ColorScheme.withMidrowColors(colors: MidrowColors) = copy(
    primary = colors.accent,
    onPrimary = colors.onAccent,
    primaryContainer = colors.raised,
    onPrimaryContainer = colors.text,
    inversePrimary = colors.accent,
    secondary = colors.accent,
    onSecondary = colors.onAccent,
    secondaryContainer = colors.raised,
    onSecondaryContainer = colors.text,
    tertiary = colors.star,
    onTertiary = colors.ground,
    tertiaryContainer = colors.raised,
    onTertiaryContainer = colors.text,
    background = colors.ground,
    onBackground = colors.text,
    surface = colors.surface,
    onSurface = colors.text,
    surfaceVariant = colors.raised,
    onSurfaceVariant = colors.quietText,
    surfaceTint = colors.surface,
    inverseSurface = colors.status,
    inverseOnSurface = colors.onStatus,
    error = colors.error,
    onError = colors.ground,
    errorContainer = colors.surface,
    onErrorContainer = colors.error,
    outline = colors.divider,
    outlineVariant = colors.divider,
    surfaceBright = colors.raised,
    surfaceDim = colors.ground,
    surfaceContainerLowest = colors.ground,
    surfaceContainerLow = colors.surface,
    surfaceContainer = colors.surface,
    surfaceContainerHigh = colors.raised,
    surfaceContainerHighest = colors.raised
)

internal val LocalMidrowColors = staticCompositionLocalOf { DarkMidrowColors }
