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

package dev.lscythe.samples.midrow.feature.details.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowButton
import dev.lscythe.samples.midrow.core.designsystem.component.midrowPlaceholder
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme
import dev.lscythe.samples.midrow.core.ui.Artwork
import dev.lscythe.samples.midrow.core.ui.MidrowArtwork
import dev.lscythe.samples.midrow.core.ui.MidrowLineSkeleton
import dev.lscythe.samples.midrow.core.ui.MidrowPersonTile
import dev.lscythe.samples.midrow.core.ui.MidrowRail
import dev.lscythe.samples.midrow.core.ui.MidrowRatingSeats
import dev.lscythe.samples.midrow.core.ui.MidrowRatingSeatsSkeleton
import dev.lscythe.samples.midrow.core.ui.MidrowSection
import dev.lscythe.samples.midrow.core.ui.R
import dev.lscythe.samples.midrow.core.ui.WindowWidth
import dev.lscythe.samples.midrow.core.ui.mapper.NoMovieRuntimeValue
import dev.lscythe.samples.midrow.core.ui.mapper.asNames
import dev.lscythe.samples.midrow.feature.details.TitleDetails

@Composable
internal fun TitleArtwork(artwork: Artwork?, shape: Shape, modifier: Modifier = Modifier) {
    if (artwork == null) {
        Image(
            modifier = modifier
                .clip(shape)
                .background(MidrowTheme.colors.raised),
            painter = painterResource(id = R.drawable.details_no_artwork),
            contentDescription = null,
            contentScale = ContentScale.Crop
        )
    } else {
        MidrowArtwork(modifier = modifier, artwork = artwork, shape = shape)
    }
}

@Composable
internal fun TitleContent(
    title: TitleDetails,
    windowWidth: WindowWidth,
    onWishlistClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCompact = windowWidth == WindowWidth.Compact
    val typography = MidrowTheme.typography
    val peopleGap = if (isCompact) 12.dp else 14.dp
    val wishlistButton = @Composable {
        WishlistButton(
            modifier = Modifier.width(260.dp),
            isWishlisted = title.isWishlisted,
            onClick = onWishlistClick
        )
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(22.dp)) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                modifier = Modifier.semantics { heading() },
                text = title.name,
                style = when (windowWidth) {
                    WindowWidth.Compact -> typography.display
                    WindowWidth.Medium -> typography.display.copy(
                        fontSize = 44.sp,
                        lineHeight = 45.sp
                    )

                    WindowWidth.Expanded -> typography.display.copy(
                        fontSize = 52.sp,
                        lineHeight = 53.sp
                    )
                }
            )
            TitleFacts(
                title = title,
                style = with(typography) { if (isCompact) chip else chip.copy(fontSize = 15.sp) }
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(40.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                if (isCompact) {
                    MidrowRatingSeats(rating = title.rating)
                } else {
                    MidrowRatingSeats(
                        rating = title.rating,
                        numberStyle = typography.rating.copy(fontSize = 42.sp)
                    )
                }
                if (windowWidth == WindowWidth.Expanded) wishlistButton()
            }
            Overview(
                text = title.overview,
                style = if (isCompact) {
                    typography.body
                } else {
                    typography.body.copy(fontSize = 17.sp, lineHeight = 25.5.sp)
                }
            )
            if (windowWidth == WindowWidth.Medium) wishlistButton()
        }
        if (title.credits.cast.isNotEmpty()) {
            MidrowSection(titleResourceId = R.string.cast) {
                MidrowRail(items = title.credits.cast, gap = peopleGap) {
                    MidrowPersonTile(
                        name = it.name,
                        role = it.character,
                        profilePath = it.profilePath
                    )
                }
            }
        }
        if (title.credits.crew.isNotEmpty()) {
            MidrowSection(titleResourceId = R.string.crew) {
                MidrowRail(items = title.credits.crew, gap = peopleGap) {
                    MidrowPersonTile(name = it.name, role = it.job, profilePath = it.profilePath)
                }
            }
        }
    }
}

@Composable
private fun TitleFacts(title: TitleDetails, style: TextStyle) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Chip(
            text = title.year?.toString() ?: stringResource(id = R.string.no_release_date),
            style = style
        )
        Chip(
            text = if (title.runtime == NoMovieRuntimeValue) {
                stringResource(id = R.string.no_runtime)
            } else {
                stringResource(id = R.string.runtime_minutes, title.runtime)
            },
            style = style
        )
        Chip(
            text = title.genres.asNames().joinToString()
                .ifEmpty { stringResource(id = R.string.no_genre) },
            style = style
        )
    }
}

@Composable
private fun Overview(text: String, style: TextStyle) {
    val colors = MidrowTheme.colors
    Text(
        modifier = Modifier.widthIn(max = 660.dp),
        text = text.ifBlank { stringResource(id = R.string.no_overview) },
        color = if (text.isBlank()) colors.quietText else colors.text,
        style = style
    )
}

@Composable
private fun Chip(text: String, style: TextStyle) {
    Text(
        modifier = Modifier
            .clip(MidrowTheme.shapes.chip)
            .background(MidrowTheme.colors.surface)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        text = text,
        style = style
    )
}

@Composable
internal fun WishlistButton(
    isWishlisted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MidrowButton(
        modifier = modifier,
        textResourceId = if (isWishlisted) R.string.in_your_wishlist else R.string.add_to_wishlist,
        iconResourceId = if (isWishlisted) R.drawable.ic_wishlist_filled else R.drawable.ic_wishlist,
        quiet = isWishlisted,
        onClick = onClick
    )
}

@Composable
internal fun ArtworkSkeleton(shape: Shape, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .midrowPlaceholder(color = MidrowTheme.colors.surface, shape = shape)
    )
}

@Composable
internal fun TitleContentSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        MidrowLineSkeleton(widthFraction = 0.77f, height = 36.dp, isTitle = true)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(64.dp, 84.dp, 128.dp).forEach { width ->
                Box(
                    modifier = Modifier
                        .size(width = width, height = 32.dp)
                        .midrowPlaceholder(
                            color = MidrowTheme.colors.surface,
                            shape = MidrowTheme.shapes.chip
                        )
                )
            }
        }
        MidrowRatingSeatsSkeleton()
        listOf(1f, 1f, 0.64f).forEach {
            MidrowLineSkeleton(widthFraction = it, height = 16.dp)
        }
    }
}
