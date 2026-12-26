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

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import dev.lscythe.samples.galepod.designsystem.theme.GalepodType

@Composable
fun Spinner(color: Color, modifier: Modifier = Modifier, strokeWidth: Dp = 4.dp) {
    val rotation by rememberInfiniteTransition(label = "spinner").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1_000, easing = LinearEasing)),
        label = "spinner turn",
    )
    Canvas(modifier.graphicsLayer { rotationZ = rotation }) {
        val stroke = strokeWidth.toPx()
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = Offset(stroke / 2, stroke / 2),
            size = Size(size.width - stroke, size.height - stroke),
            style = Stroke(stroke, cap = StrokeCap.Round),
        )
    }
}

/** Fades everything inside in and out together. Put it once around a page of [LoadingShape]s. */
@Composable
fun Modifier.loadingPulse(): Modifier {
    val opacity by rememberInfiniteTransition(label = "loading").animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 1_600
                1f at 0 using EaseInOut
                0.5f at 800 using EaseInOut
            },
        ),
        label = "loading opacity",
    )
    return graphicsLayer { alpha = opacity }
}

@Composable
fun LoadingShape(modifier: Modifier = Modifier, shape: Shape = CircleShape) {
    Spacer(modifier.background(GalepodTheme.colors.skeleton, shape))
}

@Composable
fun EmptyState(
    modifier: Modifier = Modifier,
    heading: String? = null,
    text: String? = null,
    @DrawableRes image: Int = R.drawable.windsock_hanging,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 36.dp),
    ) {
        Image(painterResource(image), contentDescription = null, modifier = Modifier.size(150.dp))
        Spacer(Modifier.height(24.dp))
        if (heading != null) {
            Text(
                text = heading,
                style = GalepodType.stateHeading,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
        }
        if (heading != null && text != null) Spacer(Modifier.height(8.dp))
        if (text != null) {
            Text(
                text = text,
                style = GalepodType.stateText,
                color = GalepodTheme.colors.textQuiet,
                textAlign = TextAlign.Center,
            )
        }
        if (action != null) {
            Spacer(Modifier.height(24.dp))
            action()
        }
    }
}

@Composable
fun GalepodSnackbarHost(hostState: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(hostState, modifier) { data -> GalepodSnackbar(data.visuals.message) }
}

@Composable
fun GalepodSnackbar(message: String, modifier: Modifier = Modifier) {
    Text(
        text = message,
        style = GalepodType.snackbar,
        color = GalepodTheme.colors.ground,
        modifier = modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .background(GalepodTheme.colors.text, RoundedCornerShape(16.dp))
            .padding(horizontal = 18.dp, vertical = 15.dp),
    )
}

@Composable
fun ErrorBanner(message: String, onRetry: () -> Unit, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val colors = GalepodTheme.colors
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .background(colors.error, RoundedCornerShape(20.dp))
            .padding(start = 18.dp, top = 16.dp, end = 12.dp, bottom = 12.dp),
    ) {
        Text(
            text = message,
            style = GalepodType.errorBanner,
            color = colors.onError,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.align(Alignment.End)) {
            BannerButton(stringResource(R.string.dismiss), colors.onError, Color.Transparent, onDismiss)
            BannerButton(stringResource(R.string.retry_label), colors.error, colors.onError, onRetry)
        }
    }
}

@Composable
private fun BannerButton(text: String, color: Color, fill: Color, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .heightIn(min = 44.dp)
            .pressable(CircleShape, fill, onClick)
            .padding(horizontal = 18.dp),
    ) {
        Text(text, style = GalepodType.pill, color = color, maxLines = 1)
    }
}
