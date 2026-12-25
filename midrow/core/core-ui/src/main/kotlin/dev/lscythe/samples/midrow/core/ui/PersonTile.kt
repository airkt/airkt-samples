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

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme

@Composable
fun MidrowPersonTile(
    name: String,
    role: String,
    profilePath: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(92.dp)
            .semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val pictureModifier = Modifier.size(width = 92.dp, height = 104.dp)
        if (profilePath == null) {
            NoPhoto(modifier = pictureModifier)
        } else {
            MidrowArtwork(
                modifier = pictureModifier,
                artwork = Artwork(profilePath, ArtworkSize.Person),
                shape = MidrowTheme.shapes.person
            )
        }
        Column {
            Text(
                text = name,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MidrowTheme.typography.smallTitle
            )
            Text(
                text = role,
                color = MidrowTheme.colors.quietText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MidrowTheme.typography.caption
            )
        }
    }
}

@Composable
private fun NoPhoto(modifier: Modifier = Modifier) {
    val figure = MidrowTheme.colors.quietText
    Canvas(
        modifier = modifier
            .clip(MidrowTheme.shapes.person)
            .background(MidrowTheme.colors.raised)
    ) {
        drawCircle(
            color = figure,
            radius = 19.dp.toPx(),
            center = Offset(x = center.x, y = 44.dp.toPx())
        )
        drawOval(
            color = figure,
            topLeft = Offset(x = center.x - 36.dp.toPx(), y = 69.5.dp.toPx()),
            size = Size(width = 72.dp.toPx(), height = 69.dp.toPx())
        )
    }
}
