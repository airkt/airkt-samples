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

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.lscythe.samples.galepod.core.designsystem.R

private val Strong = FontWeight(650)

private val Archivo = FontFamily(
    Font(R.font.archivo_regular, FontWeight.Normal),
    Font(R.font.archivo_medium, FontWeight.Medium),
    Font(R.font.archivo_semibold, FontWeight.SemiBold),
    Font(R.font.archivo_strong, Strong),
    Font(R.font.archivo_bold, FontWeight.Bold),
)

private val ArchivoExpanded = FontFamily(
    Font(R.font.archivo_expanded_extrabold, FontWeight.ExtraBold),
)

object GalepodType {
    val sectionTitle = expanded(19, 1.2)
    val podcastTitle = expanded(25, 1.06)
    val playerTitlePhone = expanded(23, 1.12)
    val playerTitleHalfFolded = expanded(24, 1.12)
    val playerTitleSmallTablet = expanded(34, 1.12)
    val playerTitleTablet = expanded(36, 1.12)
    val playerTitleWide = expanded(38, 1.12)
    val sheetTitle = expanded(22, 1.15)
    val appName = expanded(24, 1.1)
    val sleepTimeLeft = expanded(22, 1.15).equalWidthFigures()
    val tileNumber = expanded(20, 1.1).equalWidthFigures()
    val queuePosition = expanded(17, 1.3).equalWidthFigures()
    val stateHeading = expanded(23, 1.15)

    val episodeTitle = archivo(17, 1.25, Strong)
    val searchTitle = archivo(16, 1.25, Strong)
    val cardTitle = archivo(15, 1.25, Strong)
    val caption = archivo(13, 1.3)
    val summary = archivo(14, 1.4)
    val description = archivo(15, 1.45)
    val author = archivo(14, 1.3)
    val playerPodcast = archivo(15, 1.3, FontWeight.SemiBold)
    val playerPodcastTablet = archivo(18, 1.3, FontWeight.SemiBold)
    val notes = archivo(16, 1.5)
    val notesWide = archivo(18, 1.55)
    val stateText = archivo(16, 1.4)
    val pill = archivo(14, 1.0, FontWeight.Bold).equalWidthFigures()
    val button = archivo(16, 1.0, FontWeight.Bold)
    val tab = archivo(15, 1.0, FontWeight.Bold)
    val chip = archivo(15, 1.0, Strong)
    val tool = archivo(13, 1.0, Strong).equalWidthFigures()
    val time = archivo(14, 1.3, Strong).equalWidthFigures()
    val speedOption = archivo(15, 1.0, FontWeight.Bold).equalWidthFigures()
    val sleepOption = archivo(16, 1.0, FontWeight.Bold).equalWidthFigures()
    val settingsRow = archivo(16, 1.3, FontWeight.SemiBold)
    val settingsDetail = archivo(14, 1.4)
    val menuItem = archivo(16, 1.0, FontWeight.SemiBold)
    val searchField = archivo(16, 1.0, FontWeight.Medium)
    val snackbar = archivo(15, 1.35, FontWeight.SemiBold)
    val errorBanner = archivo(15, 1.4, FontWeight.SemiBold)
    val seeMore = archivo(15, 1.4, FontWeight.Bold).copy(textDecoration = TextDecoration.Underline)
}

internal val GalepodTypography = Typography(
    displayLarge = GalepodType.playerTitleWide,
    displayMedium = GalepodType.playerTitleTablet,
    displaySmall = GalepodType.playerTitleSmallTablet,
    headlineLarge = GalepodType.podcastTitle,
    headlineMedium = GalepodType.appName,
    headlineSmall = GalepodType.sheetTitle,
    titleLarge = GalepodType.sectionTitle,
    titleMedium = GalepodType.episodeTitle,
    titleSmall = GalepodType.cardTitle,
    bodyLarge = GalepodType.stateText,
    bodyMedium = GalepodType.summary,
    bodySmall = GalepodType.caption,
    labelLarge = GalepodType.pill,
    labelMedium = GalepodType.tool,
    labelSmall = GalepodType.caption,
)

private fun expanded(size: Int, lineHeight: Double) =
    style(ArchivoExpanded, size, lineHeight, FontWeight.ExtraBold).copy(letterSpacing = (-0.3).sp, lineBreak = LineBreak.Heading)

private fun archivo(size: Int, lineHeight: Double, weight: FontWeight = FontWeight.Normal) = style(Archivo, size, lineHeight, weight)

private fun style(family: FontFamily, size: Int, lineHeight: Double, weight: FontWeight) = TextStyle(
    fontFamily = family,
    fontSize = size.sp,
    lineHeight = lineHeight.em,
    fontWeight = weight,
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
)

private fun TextStyle.equalWidthFigures() = copy(fontFeatureSettings = "tnum")
