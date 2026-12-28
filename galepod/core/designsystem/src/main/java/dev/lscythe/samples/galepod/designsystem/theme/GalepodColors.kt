/*
 * Copyright 2026 AirKt
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.lscythe.samples.galepod.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class GalepodColors(
    val ground: Color,
    val card: Color,
    val fill: Color,
    val line: Color,
    val text: Color,
    val textQuiet: Color,
    val sky: Color,
    val skyFill: Color,
    val textQuietOnSky: Color,
    val signal: Color,
    val onSignal: Color,
    val signalText: Color,
    val barStripe: Color,
    val barLoaded: Color,
    val barLoadedAlt: Color,
    val barRest: Color,
    val barRestAlt: Color,
    val error: Color,
    val onError: Color,
    val scrim: Color,
    val menu: Color,
    val skeleton: Color,
    val textQuietOnFill: Color,
)

internal val DarkGalepodColors = GalepodColors(
    ground = Color(0xFF0D1A26),
    card = Color(0xFF172B3D),
    fill = Color(0xFF24405A),
    line = Color(0xFF5A86AE),
    text = Color(0xFFF0F7FD),
    textQuiet = Color(0xFFA9C1D6),
    sky = Color(0xFF143B5C),
    skyFill = Color(0xFF205079),
    textQuietOnSky = Color(0xFFBCD6EC),
    signal = Color(0xFFFF7A2E),
    onSignal = Color(0xFF0D1A26),
    signalText = Color(0xFFFFA069),
    barStripe = Color(0xFFFFE6D6),
    barLoaded = Color(0xFF4283B5),
    barLoadedAlt = Color(0xFF4C8EC1),
    barRest = Color(0xFF22557E),
    barRestAlt = Color(0xFF2A608C),
    error = Color(0xFF5A2014),
    onError = Color(0xFFFFDDD1),
    scrim = Color(0x9E040A10),
    menu = Color(0xFF24405A),
    skeleton = Color(0xFF172B3D),
    textQuietOnFill = Color(0xFFC2D5E6),
)

internal val LightGalepodColors = GalepodColors(
    ground = Color(0xFFDDEEFA),
    card = Color(0xFFFFFFFF),
    fill = Color(0xFFC0DDF2),
    line = Color(0xFF5486AA),
    text = Color(0xFF0C2133),
    textQuiet = Color(0xFF3D5A73),
    sky = Color(0xFF93CFF5),
    skyFill = Color(0xFFC3E4FA),
    textQuietOnSky = Color(0xFF1D4260),
    signal = Color(0xFFFF6F21),
    onSignal = Color(0xFF0C2133),
    signalText = Color(0xFFA33900),
    barStripe = Color(0xFFFFFFFF),
    barLoaded = Color(0xFF3C89C2),
    barLoadedAlt = Color(0xFF4A96CD),
    barRest = Color(0xFF62ABDD),
    barRestAlt = Color(0xFF70B6E5),
    error = Color(0xFFFFD5C6),
    onError = Color(0xFF681C00),
    scrim = Color(0x800C2133),
    menu = Color(0xFFFFFFFF),
    skeleton = Color(0xFFC0DDF2),
    textQuietOnFill = Color(0xFF3D5A73),
)

internal val DarkColorScheme = darkColorScheme().withGalepodColors(DarkGalepodColors)

internal val LightColorScheme = lightColorScheme().withGalepodColors(LightGalepodColors)

internal val LocalGalepodColors = staticCompositionLocalOf { DarkGalepodColors }

private fun ColorScheme.withGalepodColors(colors: GalepodColors) = copy(
    primary = colors.signal,
    onPrimary = colors.onSignal,
    primaryContainer = colors.signal,
    onPrimaryContainer = colors.onSignal,
    inversePrimary = colors.signalText,
    secondary = colors.text,
    onSecondary = colors.ground,
    secondaryContainer = colors.fill,
    onSecondaryContainer = colors.text,
    tertiary = colors.signal,
    onTertiary = colors.onSignal,
    tertiaryContainer = colors.fill,
    onTertiaryContainer = colors.text,
    background = colors.ground,
    onBackground = colors.text,
    surface = colors.ground,
    onSurface = colors.text,
    surfaceVariant = colors.fill,
    onSurfaceVariant = colors.textQuiet,
    surfaceTint = colors.signal,
    inverseSurface = colors.text,
    inverseOnSurface = colors.ground,
    error = colors.onError,
    onError = colors.error,
    errorContainer = colors.error,
    onErrorContainer = colors.onError,
    outline = colors.line,
    outlineVariant = colors.fill,
    scrim = colors.scrim,
    surfaceBright = colors.card,
    surfaceDim = colors.ground,
    surfaceContainerLowest = colors.card,
    surfaceContainerLow = colors.card,
    surfaceContainer = colors.card,
    surfaceContainerHigh = colors.card,
    surfaceContainerHighest = colors.fill,
)
