/*
 * Copyright 2020 The Android Open Source Project
 * Modified by AirKt for Galepod, 2026.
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

package dev.lscythe.samples.galepod.ui.theme

import android.os.Build
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import dev.lscythe.samples.galepod.designsystem.theme.GalepodShapes
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTypography
import dev.lscythe.samples.galepod.designsystem.theme.backgroundDark
import dev.lscythe.samples.galepod.designsystem.theme.backgroundDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.backgroundDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.backgroundLight
import dev.lscythe.samples.galepod.designsystem.theme.backgroundLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.backgroundLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.errorContainerDark
import dev.lscythe.samples.galepod.designsystem.theme.errorContainerDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.errorContainerDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.errorContainerLight
import dev.lscythe.samples.galepod.designsystem.theme.errorContainerLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.errorContainerLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.errorDark
import dev.lscythe.samples.galepod.designsystem.theme.errorDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.errorDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.errorLight
import dev.lscythe.samples.galepod.designsystem.theme.errorLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.errorLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.inverseOnSurfaceDark
import dev.lscythe.samples.galepod.designsystem.theme.inverseOnSurfaceDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.inverseOnSurfaceDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.inverseOnSurfaceLight
import dev.lscythe.samples.galepod.designsystem.theme.inverseOnSurfaceLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.inverseOnSurfaceLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.inversePrimaryDark
import dev.lscythe.samples.galepod.designsystem.theme.inversePrimaryDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.inversePrimaryDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.inversePrimaryLight
import dev.lscythe.samples.galepod.designsystem.theme.inversePrimaryLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.inversePrimaryLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.inverseSurfaceDark
import dev.lscythe.samples.galepod.designsystem.theme.inverseSurfaceDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.inverseSurfaceDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.inverseSurfaceLight
import dev.lscythe.samples.galepod.designsystem.theme.inverseSurfaceLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.inverseSurfaceLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.onBackgroundDark
import dev.lscythe.samples.galepod.designsystem.theme.onBackgroundDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.onBackgroundDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.onBackgroundLight
import dev.lscythe.samples.galepod.designsystem.theme.onBackgroundLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.onBackgroundLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.onErrorContainerDark
import dev.lscythe.samples.galepod.designsystem.theme.onErrorContainerDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.onErrorContainerDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.onErrorContainerLight
import dev.lscythe.samples.galepod.designsystem.theme.onErrorContainerLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.onErrorContainerLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.onErrorDark
import dev.lscythe.samples.galepod.designsystem.theme.onErrorDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.onErrorDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.onErrorLight
import dev.lscythe.samples.galepod.designsystem.theme.onErrorLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.onErrorLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.onPrimaryContainerDark
import dev.lscythe.samples.galepod.designsystem.theme.onPrimaryContainerDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.onPrimaryContainerDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.onPrimaryContainerLight
import dev.lscythe.samples.galepod.designsystem.theme.onPrimaryContainerLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.onPrimaryContainerLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.onPrimaryDark
import dev.lscythe.samples.galepod.designsystem.theme.onPrimaryDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.onPrimaryDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.onPrimaryLight
import dev.lscythe.samples.galepod.designsystem.theme.onPrimaryLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.onPrimaryLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.onSecondaryContainerDark
import dev.lscythe.samples.galepod.designsystem.theme.onSecondaryContainerDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.onSecondaryContainerDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.onSecondaryContainerLight
import dev.lscythe.samples.galepod.designsystem.theme.onSecondaryContainerLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.onSecondaryContainerLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.onSecondaryDark
import dev.lscythe.samples.galepod.designsystem.theme.onSecondaryDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.onSecondaryDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.onSecondaryLight
import dev.lscythe.samples.galepod.designsystem.theme.onSecondaryLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.onSecondaryLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.onSurfaceDark
import dev.lscythe.samples.galepod.designsystem.theme.onSurfaceDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.onSurfaceDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.onSurfaceLight
import dev.lscythe.samples.galepod.designsystem.theme.onSurfaceLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.onSurfaceLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.onSurfaceVariantDark
import dev.lscythe.samples.galepod.designsystem.theme.onSurfaceVariantDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.onSurfaceVariantDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.onSurfaceVariantLight
import dev.lscythe.samples.galepod.designsystem.theme.onSurfaceVariantLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.onSurfaceVariantLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.onTertiaryContainerDark
import dev.lscythe.samples.galepod.designsystem.theme.onTertiaryContainerDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.onTertiaryContainerDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.onTertiaryContainerLight
import dev.lscythe.samples.galepod.designsystem.theme.onTertiaryContainerLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.onTertiaryContainerLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.onTertiaryDark
import dev.lscythe.samples.galepod.designsystem.theme.onTertiaryDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.onTertiaryDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.onTertiaryLight
import dev.lscythe.samples.galepod.designsystem.theme.onTertiaryLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.onTertiaryLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.outlineDark
import dev.lscythe.samples.galepod.designsystem.theme.outlineDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.outlineDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.outlineLight
import dev.lscythe.samples.galepod.designsystem.theme.outlineLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.outlineLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.outlineVariantDark
import dev.lscythe.samples.galepod.designsystem.theme.outlineVariantDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.outlineVariantDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.outlineVariantLight
import dev.lscythe.samples.galepod.designsystem.theme.outlineVariantLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.outlineVariantLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.primaryContainerDark
import dev.lscythe.samples.galepod.designsystem.theme.primaryContainerDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.primaryContainerDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.primaryContainerLight
import dev.lscythe.samples.galepod.designsystem.theme.primaryContainerLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.primaryContainerLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.primaryDark
import dev.lscythe.samples.galepod.designsystem.theme.primaryDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.primaryDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.primaryLight
import dev.lscythe.samples.galepod.designsystem.theme.primaryLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.primaryLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.scrimDark
import dev.lscythe.samples.galepod.designsystem.theme.scrimDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.scrimDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.scrimLight
import dev.lscythe.samples.galepod.designsystem.theme.scrimLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.scrimLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.secondaryContainerDark
import dev.lscythe.samples.galepod.designsystem.theme.secondaryContainerDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.secondaryContainerDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.secondaryContainerLight
import dev.lscythe.samples.galepod.designsystem.theme.secondaryContainerLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.secondaryContainerLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.secondaryDark
import dev.lscythe.samples.galepod.designsystem.theme.secondaryDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.secondaryDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.secondaryLight
import dev.lscythe.samples.galepod.designsystem.theme.secondaryLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.secondaryLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceBrightDark
import dev.lscythe.samples.galepod.designsystem.theme.surfaceBrightDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceBrightDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceBrightLight
import dev.lscythe.samples.galepod.designsystem.theme.surfaceBrightLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceBrightLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerDark
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerHighDark
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerHighDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerHighDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerHighLight
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerHighLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerHighLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerHighestDark
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerHighestDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerHighestDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerHighestLight
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerHighestLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerHighestLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerLight
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerLowDark
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerLowDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerLowDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerLowLight
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerLowLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerLowLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerLowestDark
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerLowestDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerLowestDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerLowestLight
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerLowestLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceContainerLowestLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceDark
import dev.lscythe.samples.galepod.designsystem.theme.surfaceDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceDimDark
import dev.lscythe.samples.galepod.designsystem.theme.surfaceDimDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceDimDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceDimLight
import dev.lscythe.samples.galepod.designsystem.theme.surfaceDimLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceDimLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceLight
import dev.lscythe.samples.galepod.designsystem.theme.surfaceLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceVariantDark
import dev.lscythe.samples.galepod.designsystem.theme.surfaceVariantDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceVariantDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceVariantLight
import dev.lscythe.samples.galepod.designsystem.theme.surfaceVariantLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.surfaceVariantLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.tertiaryContainerDark
import dev.lscythe.samples.galepod.designsystem.theme.tertiaryContainerDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.tertiaryContainerDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.tertiaryContainerLight
import dev.lscythe.samples.galepod.designsystem.theme.tertiaryContainerLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.tertiaryContainerLightMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.tertiaryDark
import dev.lscythe.samples.galepod.designsystem.theme.tertiaryDarkHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.tertiaryDarkMediumContrast
import dev.lscythe.samples.galepod.designsystem.theme.tertiaryLight
import dev.lscythe.samples.galepod.designsystem.theme.tertiaryLightHighContrast
import dev.lscythe.samples.galepod.designsystem.theme.tertiaryLightMediumContrast

private val lightScheme = lightColorScheme(
    primary = primaryLight,
    onPrimary = onPrimaryLight,
    primaryContainer = primaryContainerLight,
    onPrimaryContainer = onPrimaryContainerLight,
    secondary = secondaryLight,
    onSecondary = onSecondaryLight,
    secondaryContainer = secondaryContainerLight,
    onSecondaryContainer = onSecondaryContainerLight,
    tertiary = tertiaryLight,
    onTertiary = onTertiaryLight,
    tertiaryContainer = tertiaryContainerLight,
    onTertiaryContainer = onTertiaryContainerLight,
    error = errorLight,
    onError = onErrorLight,
    errorContainer = errorContainerLight,
    onErrorContainer = onErrorContainerLight,
    background = backgroundLight,
    onBackground = onBackgroundLight,
    surface = surfaceLight,
    onSurface = onSurfaceLight,
    surfaceVariant = surfaceVariantLight,
    onSurfaceVariant = onSurfaceVariantLight,
    outline = outlineLight,
    outlineVariant = outlineVariantLight,
    scrim = scrimLight,
    inverseSurface = inverseSurfaceLight,
    inverseOnSurface = inverseOnSurfaceLight,
    inversePrimary = inversePrimaryLight,
    surfaceDim = surfaceDimLight,
    surfaceBright = surfaceBrightLight,
    surfaceContainerLowest = surfaceContainerLowestLight,
    surfaceContainerLow = surfaceContainerLowLight,
    surfaceContainer = surfaceContainerLight,
    surfaceContainerHigh = surfaceContainerHighLight,
    surfaceContainerHighest = surfaceContainerHighestLight,
)

private val darkScheme = darkColorScheme(
    primary = primaryDark,
    onPrimary = onPrimaryDark,
    primaryContainer = primaryContainerDark,
    onPrimaryContainer = onPrimaryContainerDark,
    secondary = secondaryDark,
    onSecondary = onSecondaryDark,
    secondaryContainer = secondaryContainerDark,
    onSecondaryContainer = onSecondaryContainerDark,
    tertiary = tertiaryDark,
    onTertiary = onTertiaryDark,
    tertiaryContainer = tertiaryContainerDark,
    onTertiaryContainer = onTertiaryContainerDark,
    error = errorDark,
    onError = onErrorDark,
    errorContainer = errorContainerDark,
    onErrorContainer = onErrorContainerDark,
    background = backgroundDark,
    onBackground = onBackgroundDark,
    surface = surfaceDark,
    onSurface = onSurfaceDark,
    surfaceVariant = surfaceVariantDark,
    onSurfaceVariant = onSurfaceVariantDark,
    outline = outlineDark,
    outlineVariant = outlineVariantDark,
    scrim = scrimDark,
    inverseSurface = inverseSurfaceDark,
    inverseOnSurface = inverseOnSurfaceDark,
    inversePrimary = inversePrimaryDark,
    surfaceDim = surfaceDimDark,
    surfaceBright = surfaceBrightDark,
    surfaceContainerLowest = surfaceContainerLowestDark,
    surfaceContainerLow = surfaceContainerLowDark,
    surfaceContainer = surfaceContainerDark,
    surfaceContainerHigh = surfaceContainerHighDark,
    surfaceContainerHighest = surfaceContainerHighestDark,
)

private val mediumContrastLightColorScheme = lightColorScheme(
    primary = primaryLightMediumContrast,
    onPrimary = onPrimaryLightMediumContrast,
    primaryContainer = primaryContainerLightMediumContrast,
    onPrimaryContainer = onPrimaryContainerLightMediumContrast,
    secondary = secondaryLightMediumContrast,
    onSecondary = onSecondaryLightMediumContrast,
    secondaryContainer = secondaryContainerLightMediumContrast,
    onSecondaryContainer = onSecondaryContainerLightMediumContrast,
    tertiary = tertiaryLightMediumContrast,
    onTertiary = onTertiaryLightMediumContrast,
    tertiaryContainer = tertiaryContainerLightMediumContrast,
    onTertiaryContainer = onTertiaryContainerLightMediumContrast,
    error = errorLightMediumContrast,
    onError = onErrorLightMediumContrast,
    errorContainer = errorContainerLightMediumContrast,
    onErrorContainer = onErrorContainerLightMediumContrast,
    background = backgroundLightMediumContrast,
    onBackground = onBackgroundLightMediumContrast,
    surface = surfaceLightMediumContrast,
    onSurface = onSurfaceLightMediumContrast,
    surfaceVariant = surfaceVariantLightMediumContrast,
    onSurfaceVariant = onSurfaceVariantLightMediumContrast,
    outline = outlineLightMediumContrast,
    outlineVariant = outlineVariantLightMediumContrast,
    scrim = scrimLightMediumContrast,
    inverseSurface = inverseSurfaceLightMediumContrast,
    inverseOnSurface = inverseOnSurfaceLightMediumContrast,
    inversePrimary = inversePrimaryLightMediumContrast,
    surfaceDim = surfaceDimLightMediumContrast,
    surfaceBright = surfaceBrightLightMediumContrast,
    surfaceContainerLowest = surfaceContainerLowestLightMediumContrast,
    surfaceContainerLow = surfaceContainerLowLightMediumContrast,
    surfaceContainer = surfaceContainerLightMediumContrast,
    surfaceContainerHigh = surfaceContainerHighLightMediumContrast,
    surfaceContainerHighest = surfaceContainerHighestLightMediumContrast,
)

private val highContrastLightColorScheme = lightColorScheme(
    primary = primaryLightHighContrast,
    onPrimary = onPrimaryLightHighContrast,
    primaryContainer = primaryContainerLightHighContrast,
    onPrimaryContainer = onPrimaryContainerLightHighContrast,
    secondary = secondaryLightHighContrast,
    onSecondary = onSecondaryLightHighContrast,
    secondaryContainer = secondaryContainerLightHighContrast,
    onSecondaryContainer = onSecondaryContainerLightHighContrast,
    tertiary = tertiaryLightHighContrast,
    onTertiary = onTertiaryLightHighContrast,
    tertiaryContainer = tertiaryContainerLightHighContrast,
    onTertiaryContainer = onTertiaryContainerLightHighContrast,
    error = errorLightHighContrast,
    onError = onErrorLightHighContrast,
    errorContainer = errorContainerLightHighContrast,
    onErrorContainer = onErrorContainerLightHighContrast,
    background = backgroundLightHighContrast,
    onBackground = onBackgroundLightHighContrast,
    surface = surfaceLightHighContrast,
    onSurface = onSurfaceLightHighContrast,
    surfaceVariant = surfaceVariantLightHighContrast,
    onSurfaceVariant = onSurfaceVariantLightHighContrast,
    outline = outlineLightHighContrast,
    outlineVariant = outlineVariantLightHighContrast,
    scrim = scrimLightHighContrast,
    inverseSurface = inverseSurfaceLightHighContrast,
    inverseOnSurface = inverseOnSurfaceLightHighContrast,
    inversePrimary = inversePrimaryLightHighContrast,
    surfaceDim = surfaceDimLightHighContrast,
    surfaceBright = surfaceBrightLightHighContrast,
    surfaceContainerLowest = surfaceContainerLowestLightHighContrast,
    surfaceContainerLow = surfaceContainerLowLightHighContrast,
    surfaceContainer = surfaceContainerLightHighContrast,
    surfaceContainerHigh = surfaceContainerHighLightHighContrast,
    surfaceContainerHighest = surfaceContainerHighestLightHighContrast,
)

private val mediumContrastDarkColorScheme = darkColorScheme(
    primary = primaryDarkMediumContrast,
    onPrimary = onPrimaryDarkMediumContrast,
    primaryContainer = primaryContainerDarkMediumContrast,
    onPrimaryContainer = onPrimaryContainerDarkMediumContrast,
    secondary = secondaryDarkMediumContrast,
    onSecondary = onSecondaryDarkMediumContrast,
    secondaryContainer = secondaryContainerDarkMediumContrast,
    onSecondaryContainer = onSecondaryContainerDarkMediumContrast,
    tertiary = tertiaryDarkMediumContrast,
    onTertiary = onTertiaryDarkMediumContrast,
    tertiaryContainer = tertiaryContainerDarkMediumContrast,
    onTertiaryContainer = onTertiaryContainerDarkMediumContrast,
    error = errorDarkMediumContrast,
    onError = onErrorDarkMediumContrast,
    errorContainer = errorContainerDarkMediumContrast,
    onErrorContainer = onErrorContainerDarkMediumContrast,
    background = backgroundDarkMediumContrast,
    onBackground = onBackgroundDarkMediumContrast,
    surface = surfaceDarkMediumContrast,
    onSurface = onSurfaceDarkMediumContrast,
    surfaceVariant = surfaceVariantDarkMediumContrast,
    onSurfaceVariant = onSurfaceVariantDarkMediumContrast,
    outline = outlineDarkMediumContrast,
    outlineVariant = outlineVariantDarkMediumContrast,
    scrim = scrimDarkMediumContrast,
    inverseSurface = inverseSurfaceDarkMediumContrast,
    inverseOnSurface = inverseOnSurfaceDarkMediumContrast,
    inversePrimary = inversePrimaryDarkMediumContrast,
    surfaceDim = surfaceDimDarkMediumContrast,
    surfaceBright = surfaceBrightDarkMediumContrast,
    surfaceContainerLowest = surfaceContainerLowestDarkMediumContrast,
    surfaceContainerLow = surfaceContainerLowDarkMediumContrast,
    surfaceContainer = surfaceContainerDarkMediumContrast,
    surfaceContainerHigh = surfaceContainerHighDarkMediumContrast,
    surfaceContainerHighest = surfaceContainerHighestDarkMediumContrast,
)

private val highContrastDarkColorScheme = darkColorScheme(
    primary = primaryDarkHighContrast,
    onPrimary = onPrimaryDarkHighContrast,
    primaryContainer = primaryContainerDarkHighContrast,
    onPrimaryContainer = onPrimaryContainerDarkHighContrast,
    secondary = secondaryDarkHighContrast,
    onSecondary = onSecondaryDarkHighContrast,
    secondaryContainer = secondaryContainerDarkHighContrast,
    onSecondaryContainer = onSecondaryContainerDarkHighContrast,
    tertiary = tertiaryDarkHighContrast,
    onTertiary = onTertiaryDarkHighContrast,
    tertiaryContainer = tertiaryContainerDarkHighContrast,
    onTertiaryContainer = onTertiaryContainerDarkHighContrast,
    error = errorDarkHighContrast,
    onError = onErrorDarkHighContrast,
    errorContainer = errorContainerDarkHighContrast,
    onErrorContainer = onErrorContainerDarkHighContrast,
    background = backgroundDarkHighContrast,
    onBackground = onBackgroundDarkHighContrast,
    surface = surfaceDarkHighContrast,
    onSurface = onSurfaceDarkHighContrast,
    surfaceVariant = surfaceVariantDarkHighContrast,
    onSurfaceVariant = onSurfaceVariantDarkHighContrast,
    outline = outlineDarkHighContrast,
    outlineVariant = outlineVariantDarkHighContrast,
    scrim = scrimDarkHighContrast,
    inverseSurface = inverseSurfaceDarkHighContrast,
    inverseOnSurface = inverseOnSurfaceDarkHighContrast,
    inversePrimary = inversePrimaryDarkHighContrast,
    surfaceDim = surfaceDimDarkHighContrast,
    surfaceBright = surfaceBrightDarkHighContrast,
    surfaceContainerLowest = surfaceContainerLowestDarkHighContrast,
    surfaceContainerLow = surfaceContainerLowDarkHighContrast,
    surfaceContainer = surfaceContainerDarkHighContrast,
    surfaceContainerHigh = surfaceContainerHighDarkHighContrast,
    surfaceContainerHighest = surfaceContainerHighestDarkHighContrast,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun GalepodTheme(dynamicColor: Boolean = false, content: @Composable () -> Unit) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            dynamicDarkColorScheme(context)
        }

        else -> darkScheme
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        shapes = GalepodShapes,
        typography = GalepodTypography,
        content = content,
    )
}
