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

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.lscythe.samples.midrow.core.designsystem.R

private val Gabarito = FontFamily(
    Font(R.font.gabarito_semibold, FontWeight.SemiBold),
    Font(R.font.gabarito_bold, FontWeight.Bold),
    Font(R.font.gabarito_extrabold, FontWeight.ExtraBold)
)

private val Figtree = FontFamily(
    Font(R.font.figtree_regular, FontWeight.Normal),
    Font(R.font.figtree_medium, FontWeight.Medium),
    Font(R.font.figtree_semibold, FontWeight.SemiBold),
    Font(R.font.figtree_bold, FontWeight.Bold)
)

@Immutable
class MidrowTypography {
    val display = gabarito(36.sp, 1.05.em, FontWeight.ExtraBold)
    val heading = gabarito(32.sp, 1.1.em)
    val brand = gabarito(28.sp, 1.05.em, FontWeight.ExtraBold).copy(letterSpacing = (-0.3).sp)
    val screenTitle = gabarito(28.sp, 1.1.em)
    val messageTitle = gabarito(25.sp, 1.15.em)
    val sectionTitle = gabarito(24.sp, 1.15.em)
    val cardTitle = gabarito(21.sp, 1.15.em)
    val rowTitle = gabarito(19.sp, 1.2.em)
    val rank = gabarito(40.sp, 1.em, FontWeight.ExtraBold)
    val rating = gabarito(38.sp, 1.em, FontWeight.ExtraBold)
    val day = gabarito(25.sp, 1.em, FontWeight.ExtraBold)

    val button = figtree(17.sp, 1.25.em, FontWeight.Bold)
    val listTitle = figtree(17.sp, 1.25.em, FontWeight.SemiBold)
    val field = figtree(17.sp, 1.25.em, FontWeight.Medium)
    val label = figtree(16.sp, 1.3.em, FontWeight.SemiBold)
    val summary = figtree(16.sp, 1.3.em, FontWeight.Medium)
    val body = figtree(16.sp, 1.5.em)
    val posterTitle = figtree(15.sp, 1.25.em, FontWeight.SemiBold)
    val small = figtree(14.sp, 1.4.em)
    val smallMedium = figtree(14.sp, 1.35.em, FontWeight.Medium)
    val smallTitle = figtree(14.sp, 1.25.em, FontWeight.SemiBold)
    val number = figtree(14.sp, 1.4.em, FontWeight.Bold)
    val caption = figtree(13.sp, 1.3.em)
    val captionTitle = figtree(13.sp, 1.3.em, FontWeight.SemiBold)
    val navigation = figtree(12.sp, 1.3.em, FontWeight.SemiBold)

    val regular = Scale(FontWeight.Normal)
    val medium = Scale(FontWeight.Medium)
    val semiBold = Scale(FontWeight.SemiBold)

    @Immutable
    class Scale(weight: FontWeight) {
        val h3 = figtree(18.sp, 1.22.em, weight)
        val h4 = figtree(16.sp, 1.22.em, weight)
        val h5 = figtree(14.sp, 1.22.em, weight)
        val h6 = figtree(12.sp, 1.22.em, weight)
        val h7 = figtree(10.sp, 1.22.em, weight)
    }
}

private fun gabarito(
    fontSize: TextUnit,
    lineHeight: TextUnit,
    fontWeight: FontWeight = FontWeight.Bold
) = textStyle(Gabarito, fontSize, lineHeight, fontWeight)

private fun figtree(
    fontSize: TextUnit,
    lineHeight: TextUnit,
    fontWeight: FontWeight = FontWeight.Normal
) = textStyle(Figtree, fontSize, lineHeight, fontWeight)

private fun textStyle(
    fontFamily: FontFamily,
    fontSize: TextUnit,
    lineHeight: TextUnit,
    fontWeight: FontWeight
) = TextStyle(
    fontFamily = fontFamily,
    fontWeight = fontWeight,
    fontSize = fontSize,
    lineHeight = lineHeight,
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None
    )
)

internal val DefaultMidrowTypography = MidrowTypography()

internal val Typography = with(DefaultMidrowTypography) {
    Typography(
        displayLarge = display,
        displayMedium = display,
        displaySmall = heading,
        headlineLarge = heading,
        headlineMedium = screenTitle,
        headlineSmall = messageTitle,
        titleLarge = sectionTitle,
        titleMedium = label,
        titleSmall = smallTitle,
        bodyLarge = body,
        bodyMedium = small,
        bodySmall = caption,
        labelLarge = button,
        labelMedium = captionTitle,
        labelSmall = navigation
    )
}

internal val LocalMidrowTypography = staticCompositionLocalOf { DefaultMidrowTypography }
