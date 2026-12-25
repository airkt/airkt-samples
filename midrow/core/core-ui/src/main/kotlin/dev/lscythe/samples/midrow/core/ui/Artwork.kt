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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme

enum class ArtworkSize(internal val pathSegment: String) {
    SmallPoster("w342"),
    GridPoster("w500"),
    TallPoster("w780"),
    Wide("w780"),
    LargeWide("w1280"),
    Person("h632")
}

data class Artwork(val path: String, val size: ArtworkSize) {
    val url get() = "$ImageHost${size.pathSegment}$path"
}

fun wideArtwork(
    backdropPath: String?,
    posterPath: String?,
    size: ArtworkSize = ArtworkSize.Wide
): Artwork? = backdropPath?.let { Artwork(it, size) }
    ?: posterPath?.let { Artwork(it, ArtworkSize.TallPoster) }

@Composable
fun MidrowArtwork(
    artwork: Artwork?,
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(MidrowTheme.colors.raised)
    ) {
        if (artwork != null) {
            AsyncImage(
                modifier = Modifier.fillMaxSize(),
                model = ImageRequest.Builder(LocalContext.current)
                    .data(artwork.url)
                    .crossfade(durationMillis = 200)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop
            )
        }
    }
}

private const val ImageHost = "https://image.tmdb.org/t/p/"
