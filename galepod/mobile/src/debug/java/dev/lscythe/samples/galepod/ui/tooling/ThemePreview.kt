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

package dev.lscythe.samples.galepod.ui.tooling

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import dev.lscythe.samples.galepod.designsystem.theme.GalepodType

@Preview(widthDp = 390)
@Composable
fun ColorsAndTypePreview() {
    Column(Modifier.verticalScroll(rememberScrollState())) {
        GalepodTheme(darkTheme = true) { ColorsAndType("Dark") }
        GalepodTheme(darkTheme = false) { ColorsAndType("Light") }
    }
}

@Composable
private fun ColorsAndType(themeName: String) {
    val colors = GalepodTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.ground)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(themeName, style = GalepodType.sectionTitle)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Swatch("Ground", colors.ground)
            Swatch("Cards", colors.card)
            Swatch("Fills", colors.fill)
            Swatch("Sky", colors.sky)
            Swatch("Sky fills", colors.skyFill)
            Swatch("Signal", colors.signal)
            Swatch("Signal text", colors.signalText)
            Swatch("Text", colors.text)
            Swatch("Quiet text", colors.textQuiet)
            Swatch("Lines", colors.line)
        }
        Text("Archivo Expanded", style = GalepodType.playerTitlePhone)
        Text("Podcast title", style = GalepodType.podcastTitle)
        Text("Episode title in a list", style = GalepodType.episodeTitle)
        Text("Two lines of summary", style = GalepodType.summary, color = colors.textQuiet)
        Text("Show notes in the sheet", style = GalepodType.notes, color = colors.textQuiet)
        Text("35:12\n11:11", style = GalepodType.time)
    }
}

@Composable
private fun Swatch(name: String, color: Color) {
    val textColor = if (color.luminance() > 0.18f) Color(0xFF0C2133) else Color.White
    Column(
        modifier = Modifier
            .size(82.dp)
            .background(color, RoundedCornerShape(14.dp))
            .border(1.dp, GalepodTheme.colors.line, RoundedCornerShape(14.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(name, style = GalepodType.tool, color = textColor)
        Text("#%06X".format(color.toArgb() and 0xFFFFFF), style = GalepodType.caption, color = textColor)
    }
}
