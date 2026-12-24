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

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Round on top and tight at the bottom, like the back of a cinema seat. */
fun seatBackShape(top: Dp, bottom: Dp): CornerBasedShape =
    RoundedCornerShape(topStart = top, topEnd = top, bottomEnd = bottom, bottomStart = bottom)

@Immutable
class MidrowShapes {
    val line = seatBackShape(top = 9.dp, bottom = 4.dp)
    val chip = seatBackShape(top = 12.dp, bottom = 5.dp)
    val control = seatBackShape(top = 16.dp, bottom = 6.dp)
    val art = seatBackShape(top = 18.dp, bottom = 6.dp)
    val date = seatBackShape(top = 20.dp, bottom = 6.dp)
    val segmentedSwitch = seatBackShape(top = 20.dp, bottom = 10.dp)
    val button = seatBackShape(top = 22.dp, bottom = 8.dp)
    val errorCard = seatBackShape(top = 26.dp, bottom = 10.dp)
    val appIcon = seatBackShape(top = 28.dp, bottom = 10.dp)
    val person = seatBackShape(top = 30.dp, bottom = 8.dp)
    val appCard = seatBackShape(top = 32.dp, bottom = 10.dp)
    val upcomingCard = seatBackShape(top = 36.dp, bottom = 10.dp)
    val bottomBar = seatBackShape(top = 28.dp, bottom = 0.dp)
    val sheet = seatBackShape(top = 44.dp, bottom = 0.dp)

    val default: Shape = RectangleShape
    val small: Shape = chip
    val smallMedium: Shape = control
    val medium: Shape = art
    val extraMedium: Shape = upcomingCard
}

internal val DefaultMidrowShapes = MidrowShapes()

internal val Shapes = with(DefaultMidrowShapes) {
    Shapes(
        extraSmall = chip,
        small = control,
        medium = button,
        large = errorCard,
        extraLarge = upcomingCard
    )
}

internal val LocalMidrowShapes = staticCompositionLocalOf { DefaultMidrowShapes }
