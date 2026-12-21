/*
 * Copyright 2020 The Android Open Source Project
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

package dev.airkt.app.aircast.ui.theme

import android.os.Build
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import dev.airkt.app.aircast.designsystem.theme.AirCastShapes
import dev.airkt.app.aircast.designsystem.theme.AirCastTypography
import dev.airkt.app.aircast.designsystem.theme.backgroundDark
import dev.airkt.app.aircast.designsystem.theme.backgroundDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.backgroundDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.backgroundLight
import dev.airkt.app.aircast.designsystem.theme.backgroundLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.backgroundLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.errorContainerDark
import dev.airkt.app.aircast.designsystem.theme.errorContainerDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.errorContainerDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.errorContainerLight
import dev.airkt.app.aircast.designsystem.theme.errorContainerLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.errorContainerLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.errorDark
import dev.airkt.app.aircast.designsystem.theme.errorDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.errorDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.errorLight
import dev.airkt.app.aircast.designsystem.theme.errorLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.errorLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.inverseOnSurfaceDark
import dev.airkt.app.aircast.designsystem.theme.inverseOnSurfaceDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.inverseOnSurfaceDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.inverseOnSurfaceLight
import dev.airkt.app.aircast.designsystem.theme.inverseOnSurfaceLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.inverseOnSurfaceLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.inversePrimaryDark
import dev.airkt.app.aircast.designsystem.theme.inversePrimaryDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.inversePrimaryDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.inversePrimaryLight
import dev.airkt.app.aircast.designsystem.theme.inversePrimaryLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.inversePrimaryLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.inverseSurfaceDark
import dev.airkt.app.aircast.designsystem.theme.inverseSurfaceDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.inverseSurfaceDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.inverseSurfaceLight
import dev.airkt.app.aircast.designsystem.theme.inverseSurfaceLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.inverseSurfaceLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.onBackgroundDark
import dev.airkt.app.aircast.designsystem.theme.onBackgroundDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.onBackgroundDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.onBackgroundLight
import dev.airkt.app.aircast.designsystem.theme.onBackgroundLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.onBackgroundLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.onErrorContainerDark
import dev.airkt.app.aircast.designsystem.theme.onErrorContainerDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.onErrorContainerDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.onErrorContainerLight
import dev.airkt.app.aircast.designsystem.theme.onErrorContainerLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.onErrorContainerLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.onErrorDark
import dev.airkt.app.aircast.designsystem.theme.onErrorDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.onErrorDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.onErrorLight
import dev.airkt.app.aircast.designsystem.theme.onErrorLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.onErrorLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.onPrimaryContainerDark
import dev.airkt.app.aircast.designsystem.theme.onPrimaryContainerDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.onPrimaryContainerDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.onPrimaryContainerLight
import dev.airkt.app.aircast.designsystem.theme.onPrimaryContainerLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.onPrimaryContainerLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.onPrimaryDark
import dev.airkt.app.aircast.designsystem.theme.onPrimaryDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.onPrimaryDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.onPrimaryLight
import dev.airkt.app.aircast.designsystem.theme.onPrimaryLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.onPrimaryLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.onSecondaryContainerDark
import dev.airkt.app.aircast.designsystem.theme.onSecondaryContainerDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.onSecondaryContainerDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.onSecondaryContainerLight
import dev.airkt.app.aircast.designsystem.theme.onSecondaryContainerLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.onSecondaryContainerLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.onSecondaryDark
import dev.airkt.app.aircast.designsystem.theme.onSecondaryDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.onSecondaryDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.onSecondaryLight
import dev.airkt.app.aircast.designsystem.theme.onSecondaryLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.onSecondaryLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.onSurfaceDark
import dev.airkt.app.aircast.designsystem.theme.onSurfaceDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.onSurfaceDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.onSurfaceLight
import dev.airkt.app.aircast.designsystem.theme.onSurfaceLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.onSurfaceLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.onSurfaceVariantDark
import dev.airkt.app.aircast.designsystem.theme.onSurfaceVariantDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.onSurfaceVariantDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.onSurfaceVariantLight
import dev.airkt.app.aircast.designsystem.theme.onSurfaceVariantLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.onSurfaceVariantLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.onTertiaryContainerDark
import dev.airkt.app.aircast.designsystem.theme.onTertiaryContainerDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.onTertiaryContainerDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.onTertiaryContainerLight
import dev.airkt.app.aircast.designsystem.theme.onTertiaryContainerLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.onTertiaryContainerLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.onTertiaryDark
import dev.airkt.app.aircast.designsystem.theme.onTertiaryDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.onTertiaryDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.onTertiaryLight
import dev.airkt.app.aircast.designsystem.theme.onTertiaryLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.onTertiaryLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.outlineDark
import dev.airkt.app.aircast.designsystem.theme.outlineDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.outlineDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.outlineLight
import dev.airkt.app.aircast.designsystem.theme.outlineLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.outlineLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.outlineVariantDark
import dev.airkt.app.aircast.designsystem.theme.outlineVariantDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.outlineVariantDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.outlineVariantLight
import dev.airkt.app.aircast.designsystem.theme.outlineVariantLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.outlineVariantLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.primaryContainerDark
import dev.airkt.app.aircast.designsystem.theme.primaryContainerDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.primaryContainerDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.primaryContainerLight
import dev.airkt.app.aircast.designsystem.theme.primaryContainerLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.primaryContainerLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.primaryDark
import dev.airkt.app.aircast.designsystem.theme.primaryDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.primaryDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.primaryLight
import dev.airkt.app.aircast.designsystem.theme.primaryLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.primaryLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.scrimDark
import dev.airkt.app.aircast.designsystem.theme.scrimDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.scrimDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.scrimLight
import dev.airkt.app.aircast.designsystem.theme.scrimLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.scrimLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.secondaryContainerDark
import dev.airkt.app.aircast.designsystem.theme.secondaryContainerDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.secondaryContainerDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.secondaryContainerLight
import dev.airkt.app.aircast.designsystem.theme.secondaryContainerLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.secondaryContainerLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.secondaryDark
import dev.airkt.app.aircast.designsystem.theme.secondaryDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.secondaryDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.secondaryLight
import dev.airkt.app.aircast.designsystem.theme.secondaryLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.secondaryLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceBrightDark
import dev.airkt.app.aircast.designsystem.theme.surfaceBrightDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceBrightDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceBrightLight
import dev.airkt.app.aircast.designsystem.theme.surfaceBrightLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceBrightLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerDark
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerHighDark
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerHighDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerHighDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerHighLight
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerHighLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerHighLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerHighestDark
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerHighestDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerHighestDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerHighestLight
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerHighestLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerHighestLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerLight
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerLowDark
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerLowDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerLowDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerLowLight
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerLowLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerLowLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerLowestDark
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerLowestDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerLowestDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerLowestLight
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerLowestLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceContainerLowestLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceDark
import dev.airkt.app.aircast.designsystem.theme.surfaceDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceDimDark
import dev.airkt.app.aircast.designsystem.theme.surfaceDimDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceDimDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceDimLight
import dev.airkt.app.aircast.designsystem.theme.surfaceDimLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceDimLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceLight
import dev.airkt.app.aircast.designsystem.theme.surfaceLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceVariantDark
import dev.airkt.app.aircast.designsystem.theme.surfaceVariantDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceVariantDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceVariantLight
import dev.airkt.app.aircast.designsystem.theme.surfaceVariantLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.surfaceVariantLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.tertiaryContainerDark
import dev.airkt.app.aircast.designsystem.theme.tertiaryContainerDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.tertiaryContainerDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.tertiaryContainerLight
import dev.airkt.app.aircast.designsystem.theme.tertiaryContainerLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.tertiaryContainerLightMediumContrast
import dev.airkt.app.aircast.designsystem.theme.tertiaryDark
import dev.airkt.app.aircast.designsystem.theme.tertiaryDarkHighContrast
import dev.airkt.app.aircast.designsystem.theme.tertiaryDarkMediumContrast
import dev.airkt.app.aircast.designsystem.theme.tertiaryLight
import dev.airkt.app.aircast.designsystem.theme.tertiaryLightHighContrast
import dev.airkt.app.aircast.designsystem.theme.tertiaryLightMediumContrast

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
fun AirCastTheme(dynamicColor: Boolean = false, content: @Composable () -> Unit) {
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
        shapes = AirCastShapes,
        typography = AirCastTypography,
        content = content,
    )
}
