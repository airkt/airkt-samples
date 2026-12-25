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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme

@Composable
fun MidrowRatingSeats(
    rating: Double,
    modifier: Modifier = Modifier,
    numberStyle: TextStyle = MidrowTheme.typography.rating
) {
    val isCompact = currentWindowWidth() == WindowWidth.Compact
    val label = ratingLabel(rating)
    val isPreview = LocalInspectionMode.current
    var isLit by rememberSaveable { mutableStateOf(isPreview) }
    LaunchedEffect(Unit) { isLit = true }
    val lit = animateFloatAsState(
        targetValue = if (isLit) 1f else 0f,
        animationSpec = tween(durationMillis = 700, delayMillis = 150),
        label = "seats"
    )
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(if (isCompact) 14.dp else 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = ratingText(rating),
            color = MidrowTheme.colors.accent,
            style = numberStyle
        )
        Seats(
            seat = if (isCompact) SmallSeat else LargeSeat,
            fills = { seatFills(rating * lit.value) }
        )
    }
}

@Composable
fun MidrowRatingSeatsSkeleton() {
    Seats(seat = SkeletonSeat, fills = { seatFills(NotRated) })
}

@Composable
internal fun ratingText(rating: Double) =
    if (rating == NotRated) stringResource(id = R.string.not_rated) else rating.toString()

@Composable
internal fun ratingLabel(rating: Double) = if (rating == NotRated) {
    stringResource(id = R.string.not_rated_label)
} else {
    stringResource(id = R.string.rated_out_of_ten, rating.toString())
}

internal fun seatFills(rating: Double): List<Float> =
    List(SeatCount) { index -> (rating - index).coerceIn(0.0, 1.0).toFloat() }

@Composable
private fun Seats(seat: Seat, fills: () -> List<Float>) {
    val lit = MidrowTheme.colors.accent
    val unlit = MidrowTheme.colors.raised
    Canvas(
        modifier = Modifier
            .heightIn(max = seat.height.dp)
            .aspectRatio(seat.rowWidth / seat.height, matchHeightConstraintsFirst = true)
    ) {
        val unit = size.height / seat.height
        val mirror = if (layoutDirection == LayoutDirection.Rtl) -1f else 1f
        scale(scaleX = mirror, scaleY = 1f) {
            fills().forEachIndexed { index, fill ->
                val left = index * seat.pitch * unit
                val path = seat.path(left = left, unit = unit)
                drawPath(path = path, color = unlit)
                clipRect(left = left, right = left + seat.width * unit * fill) {
                    drawPath(path = path, color = lit)
                }
            }
        }
    }
}

private class Seat(val width: Float, val height: Float, gap: Float) {
    val pitch = width + gap
    val rowWidth = pitch * (SeatCount - 1) + width
}

private fun Seat.path(left: Float, unit: Float) = Path().apply {
    val top = CornerRadius(SeatTopRadius * unit)
    val bottom = CornerRadius(SeatBottomRadius * unit)
    addRoundRect(
        RoundRect(
            rect = Rect(left, 0f, left + width * unit, height * unit),
            topLeft = top,
            topRight = top,
            bottomRight = bottom,
            bottomLeft = bottom
        )
    )
}

internal const val NotRated = 0.0
private const val SeatCount = 10
private const val SeatTopRadius = 9f
private const val SeatBottomRadius = 3f
private val SmallSeat = Seat(width = 22f, height = 24f, gap = 5f)
private val LargeSeat = Seat(width = 26f, height = 28f, gap = 6f)
private val SkeletonSeat = Seat(width = 28f, height = 30f, gap = 7f)
