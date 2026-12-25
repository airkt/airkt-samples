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

package dev.lscythe.samples.midrow.core.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowButton
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowIconButton
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme
import dev.lscythe.samples.midrow.core.ui.common.MediaTab

@Preview(name = "Light", widthDp = 600)
@Preview(name = "Dark", widthDp = 600, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
internal fun PartsPreview() {
    MidrowTheme {
        Column(
            modifier = Modifier
                .background(MidrowTheme.colors.ground)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 44.dp),
            verticalArrangement = Arrangement.spacedBy(26.dp)
        ) {
            Swatches()
            Text(text = "The Quiet Kiln", style = MidrowTheme.typography.display)
            Text(
                text = "A potter returns to the village that forgot her.",
                color = MidrowTheme.colors.quietText,
                style = MidrowTheme.typography.body
            )
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                MidrowButton(
                    modifier = Modifier.weight(1f),
                    textResourceId = R.string.wishlist,
                    iconResourceId = R.drawable.ic_wishlist,
                    onClick = {}
                )
                MidrowButton(
                    modifier = Modifier.weight(1f),
                    textResourceId = R.string.offline_mode,
                    onClick = {},
                    quiet = true
                )
            }
            var selected by remember { mutableStateOf(MediaTab.Movies) }
            MidrowMediaSwitch(
                modifier = Modifier.width(270.dp),
                selected = selected,
                onSelect = { selected = it }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MidrowIconButton(R.drawable.ic_arrow_back, "Back", onClick = {})
                MidrowIconButton(R.drawable.ic_arrow_forward, "Forward", onClick = {})
                MidrowIconButton(R.drawable.ic_close, "Clear", onClick = {})
            }
            MidrowRatingSeats(rating = 8.4)
            MidrowRatingSeats(rating = 0.0)
        }
    }
}

@Composable
private fun Swatches() {
    val colors = with(MidrowTheme.colors) { listOf(ground, surface, raised, accent, text, star) }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        colors.forEach { color ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(92.dp)
                    .background(color = color, shape = MidrowTheme.shapes.errorCard)
            )
        }
    }
}
