/*
 * Copyright 2026 AirKt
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

package dev.lscythe.samples.galepod.ui.shared

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import kotlin.math.floor
import kotlin.math.max

internal enum class SockPart { Played, Loaded, ToCome }

internal data class SockPiece(val stripe: Int, val start: Float, val end: Float, val part: SockPart)

private const val MIN_STRIPES = 8
private const val STRIPE_WIDTH = 28f

/** Cuts a bar of [width] dp into its stripes, and a stripe into pieces where [played] or [loaded] ends inside it. */
internal fun sockPieces(width: Float, played: Float, loaded: Float): List<SockPiece> {
    if (width <= 0f) return emptyList()
    val stripes = max(MIN_STRIPES, floor(width / STRIPE_WIDTH).toInt())
    val stripeWidth = width / stripes
    val playedEnd = played * width
    val loadedEnd = max(played, loaded) * width

    return List(stripes) { stripe ->
        val start = stripe * stripeWidth
        val end = (stripe + 1) * stripeWidth
        val playedStop = playedEnd.coerceIn(start, end)
        val loadedStop = loadedEnd.coerceIn(start, end)
        listOf(
            SockPiece(stripe, start, playedStop, SockPart.Played),
            SockPiece(stripe, playedStop, loadedStop, SockPart.Loaded),
            SockPiece(stripe, loadedStop, end, SockPart.ToCome),
        ).filter { it.end > it.start }
    }.flatten()
}

enum class SockSize(val start: Dp, val end: Dp) {
    Phone(52.dp, 20.dp),
    HalfFolded(46.dp, 18.dp),
    SmallTablet(62.dp, 24.dp),
    Upright(64.dp, 24.dp),
    Wide(60.dp, 22.dp),
}

private val HandleOverhang = 5.dp
private val HandleWidth = 7.dp
private val HandleInset = 4.dp

@Composable
fun SockBar(played: Float, loaded: Float, hasHandle: Boolean, modifier: Modifier = Modifier, size: SockSize = SockSize.Phone) {
    val colors = GalepodTheme.colors
    Canvas(modifier.fillMaxWidth().height(size.start + 16.dp)) {
        val taper = Taper(size.start.toPx(), size.end.toPx(), this.size.width, center.y)
        mirroredInRtl {
            clipPath(taper.outline(startRadius = 8.dp.toPx(), endRadius = 6.dp.toPx())) {
                sockPieces(this.size.width.toDp().value, played, loaded).forEach { piece ->
                    val isEven = piece.stripe % 2 == 0
                    val color = when (piece.part) {
                        SockPart.Played -> if (isEven) colors.signal else colors.barStripe
                        SockPart.Loaded -> if (isEven) colors.barLoaded else colors.barLoadedAlt
                        SockPart.ToCome -> if (isEven) colors.barRest else colors.barRestAlt
                    }
                    drawPath(taper.section(piece.start.dp.toPx(), piece.end.dp.toPx()), color)
                }
            }
            if (hasHandle) {
                val inset = HandleInset.toPx()
                val x = (played * this.size.width).coerceIn(inset, max(inset, this.size.width - inset))
                val reach = taper.heightAt(x) / 2 + HandleOverhang.toPx() - HandleWidth.toPx() / 2
                drawLine(
                    color = colors.text,
                    start = Offset(x, center.y - reach),
                    end = Offset(x, center.y + reach),
                    strokeWidth = HandleWidth.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

/** The progress bar without stripes, [startHeight] tall where it begins and 3 where it ends. */
@Composable
fun ThinSock(played: () -> Float, restColor: Color, startHeight: Dp, modifier: Modifier = Modifier) {
    val playedColor = GalepodTheme.colors.signal
    Canvas(modifier.height(startHeight)) {
        val taper = Taper(startHeight.toPx(), 3.dp.toPx(), size.width, center.y)
        val split = size.width * played()
        mirroredInRtl {
            drawPath(taper.section(split, size.width), restColor)
            drawPath(taper.section(0f, split), playedColor)
        }
    }
}

private const val REFRESH_PIECE = 0.38f

@Composable
fun RefreshLine(modifier: Modifier = Modifier) {
    val colors = GalepodTheme.colors
    // With system animations off this rests at its target, so the piece stays in view at the end.
    val travel by rememberInfiniteTransition(label = "refresh").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1_200, easing = LinearEasing)),
        label = "refresh piece",
    )
    Canvas(
        modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .height(5.dp)
            .clip(RoundedCornerShape(3.dp)),
    ) {
        val pieceWidth = size.width * REFRESH_PIECE
        val taper = Taper(size.height, 1.5.dp.toPx(), pieceWidth, center.y)
        drawRect(colors.fill)
        mirroredInRtl {
            withTransform({ translate(left = (size.width - pieceWidth) * travel) }) {
                drawPath(taper.section(0f, pieceWidth), colors.signal)
            }
        }
    }
}

private inline fun DrawScope.mirroredInRtl(crossinline draw: DrawScope.() -> Unit) = withTransform({
    if (this@mirroredInRtl.layoutDirection == LayoutDirection.Rtl) scale(scaleX = -1f, scaleY = 1f)
}) { draw() }

private class Taper(private val startHeight: Float, private val endHeight: Float, private val width: Float, private val centerY: Float) {
    fun heightAt(x: Float): Float = startHeight + (endHeight - startHeight) * x / width

    fun section(from: Float, to: Float) = Path().apply {
        moveTo(from, topAt(from))
        lineTo(to, topAt(to))
        lineTo(to, bottomAt(to))
        lineTo(from, bottomAt(from))
        close()
    }

    fun outline(startRadius: Float, endRadius: Float) = Path().apply {
        moveTo(startRadius, topAt(startRadius))
        lineTo(width - endRadius, topAt(width - endRadius))
        quadraticTo(width, topAt(width), width, topAt(width) + endRadius)
        lineTo(width, bottomAt(width) - endRadius)
        quadraticTo(width, bottomAt(width), width - endRadius, bottomAt(width - endRadius))
        lineTo(startRadius, bottomAt(startRadius))
        quadraticTo(0f, bottomAt(0f), 0f, bottomAt(0f) - startRadius)
        lineTo(0f, topAt(0f) + startRadius)
        quadraticTo(0f, topAt(0f), startRadius, topAt(startRadius))
        close()
    }

    private fun topAt(x: Float) = centerY - heightAt(x) / 2

    private fun bottomAt(x: Float) = centerY + heightAt(x) / 2
}
