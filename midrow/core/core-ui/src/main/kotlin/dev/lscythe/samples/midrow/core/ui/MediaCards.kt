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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowIcon
import dev.lscythe.samples.midrow.core.designsystem.component.midrowPressable
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme
import dev.lscythe.samples.midrow.core.ui.mapper.asNames
import dev.lscythe.samples.midrow.core.ui.util.format
import kotlinx.datetime.LocalDate

@Composable
fun MidrowStarRating(
    rating: Double,
    modifier: Modifier = Modifier,
    style: TextStyle = MidrowTheme.typography.number
) {
    val label = ratingLabel(rating)
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MidrowIcon(
            modifier = Modifier.size(14.dp),
            iconResourceId = R.drawable.ic_star,
            contentDescription = null,
            tint = MidrowTheme.colors.star
        )
        Text(text = ratingText(rating), color = MidrowTheme.colors.text, style = style)
    }
}

@Composable
fun MidrowPosterCard(
    item: MediaItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    posterSize: DpSize = posterCardSize()
) {
    PosterColumn(
        modifier = modifier.width(posterSize.width),
        artwork = item.poster(ArtworkSize.SmallPoster),
        ratio = posterSize.width / posterSize.height,
        gap = 8.dp,
        onClick = onClick
    ) {
        CardText(text = item.title, style = MidrowTheme.typography.posterTitle)
        RatingAnd(rating = item.rating, detail = item.genreText(), gap = 8.dp)
    }
}

@Composable
fun MidrowPosterCell(item: MediaItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    MidrowPosterCell(
        modifier = modifier,
        title = item.title,
        rating = item.rating,
        posterPath = item.posterPath,
        detail = item.genreText(),
        onClick = onClick
    )
}

/** Fills the width of its grid cell. */
@Composable
fun MidrowPosterCell(
    title: String,
    rating: Double,
    posterPath: String?,
    detail: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PosterColumn(
        modifier = modifier.fillMaxWidth(),
        artwork = posterPath?.let { Artwork(it, ArtworkSize.GridPoster) },
        ratio = gridPosterRatio(),
        gap = 9.dp,
        onClick = onClick
    ) {
        CardText(text = title, style = MidrowTheme.typography.label)
        RatingAnd(rating = rating, detail = detail, gap = 10.dp)
    }
}

@Composable
private fun PosterColumn(
    artwork: Artwork?,
    ratio: Float,
    gap: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    caption: @Composable () -> Unit
) {
    Column(
        modifier = modifier.midrowPressable(shape = MidrowTheme.shapes.art, onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        MidrowArtwork(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(ratio),
            artwork = artwork,
            shape = MidrowTheme.shapes.art
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            caption()
        }
    }
}

@Composable
private fun RatingAnd(rating: Double, detail: String, gap: Dp) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MidrowStarRating(rating = rating)
        QuietLine(text = detail)
    }
}

@Composable
fun MidrowRankedRow(
    rank: Int,
    item: MediaItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCompact = currentWindowWidth() == WindowWidth.Compact
    Row(
        modifier = modifier
            .fillMaxWidth()
            .midrowPressable(shape = MidrowTheme.shapes.art, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            modifier = Modifier.widthIn(min = if (isCompact) 30.dp else 28.dp),
            text = rank.toString(),
            color = MidrowTheme.colors.accent,
            textAlign = TextAlign.Center,
            style = MidrowTheme.typography.rank.let { if (isCompact) it else it.copy(fontSize = 38.sp) }
        )
        MidrowArtwork(
            modifier = Modifier.size(rankedPosterSize()),
            artwork = item.poster(ArtworkSize.SmallPoster),
            shape = MidrowTheme.shapes.art
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = item.title,
                maxLines = maxLines(atNormalSize = 2),
                overflow = TextOverflow.Ellipsis,
                style = MidrowTheme.typography.listTitle
            )
            QuietLine(text = item.genreText())
        }
        MidrowStarRating(
            modifier = Modifier.padding(end = 8.dp),
            rating = item.rating,
            style = MidrowTheme.typography.number.copy(fontSize = MidrowTheme.typography.label.fontSize)
        )
    }
}

@Composable
fun MidrowUpcomingCard(item: MediaItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .width(UpcomingCardWidth)
            .heightIn(min = UpcomingCardHeight)
            .midrowPressable(shape = MidrowTheme.shapes.upcomingCard, onClick = onClick)
            .background(MidrowTheme.colors.surface)
    ) {
        MidrowArtwork(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(UpcomingCardWidth / UpcomingArtHeight),
            artwork = wideArtwork(item.backdropPath, item.posterPath)
        )
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item.date?.let { DateBlock(date = it) }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                CardText(text = item.title, style = MidrowTheme.typography.cardTitle)
                QuietLine(text = item.genreText())
            }
        }
    }
}

@Composable
private fun DateBlock(date: LocalDate) {
    Column(
        modifier = Modifier
            .heightIn(min = 62.dp)
            .widthIn(min = 58.dp)
            .background(color = MidrowTheme.colors.accent, shape = MidrowTheme.shapes.date)
            .padding(horizontal = 6.dp),
        verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = date.format(pattern = "d"),
            color = MidrowTheme.colors.onAccent,
            style = MidrowTheme.typography.day
        )
        Text(
            text = date.format(pattern = "MMM"),
            color = MidrowTheme.colors.onAccent,
            style = MidrowTheme.typography.captionTitle.copy(lineHeight = 1.em)
        )
    }
}

@Composable
fun MidrowWideCard(item: MediaItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .width(WideCardWidth)
            .midrowPressable(shape = MidrowTheme.shapes.art, onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MidrowArtwork(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(WideRatio),
            artwork = wideArtwork(item.backdropPath, item.posterPath),
            shape = MidrowTheme.shapes.art
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CardText(
                modifier = Modifier.weight(1f),
                text = item.title,
                style = MidrowTheme.typography.posterTitle
            )
            MidrowStarRating(rating = item.rating)
        }
    }
}

@Composable
fun MidrowListRow(item: MediaItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .midrowPressable(shape = MidrowTheme.shapes.art, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MidrowArtwork(
            modifier = Modifier.size(width = ListPosterWidth, height = ListPosterHeight),
            artwork = item.poster(ArtworkSize.SmallPoster),
            shape = MidrowTheme.shapes.art
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = item.title,
                maxLines = maxLines(atNormalSize = 2),
                overflow = TextOverflow.Ellipsis,
                style = MidrowTheme.typography.rowTitle
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MidrowStarRating(rating = item.rating)
                Text(
                    text = item.yearAndGenres(),
                    color = MidrowTheme.colors.quietText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MidrowTheme.typography.smallMedium
                )
            }
            if (item.overview.isNotEmpty()) {
                Text(
                    text = item.overview,
                    color = MidrowTheme.colors.quietText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MidrowTheme.typography.rowOverview
                )
            }
        }
    }
}

@Composable
private fun CardText(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    Text(
        modifier = modifier,
        text = text,
        maxLines = maxLines(atNormalSize = 1),
        overflow = TextOverflow.Ellipsis,
        style = style
    )
}

@Composable
private fun maxLines(atNormalSize: Int) =
    if (LocalDensity.current.fontScale > LargeFontScale) atNormalSize * 2 else atNormalSize

@Composable
private fun QuietLine(text: String) {
    if (text.isEmpty()) return
    Text(
        text = text,
        color = MidrowTheme.colors.quietText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = MidrowTheme.typography.small
    )
}

@Composable
private fun MediaItem.genreText() = genres.asNames().joinToString()

@Composable
private fun MediaItem.yearAndGenres() =
    (listOfNotNull(date?.year?.toString()) + genres.asNames()).joinToString()

private fun MediaItem.poster(size: ArtworkSize) = posterPath?.let { Artwork(it, size) }

@Composable
fun posterCardSize() = if (currentWindowWidth() == WindowWidth.Compact) {
    DpSize(width = 132.dp, height = 196.dp)
} else {
    DpSize(width = 160.dp, height = 240.dp)
}

@Composable
internal fun rankedPosterSize() = if (currentWindowWidth() == WindowWidth.Compact) {
    DpSize(width = 60.dp, height = 88.dp)
} else {
    DpSize(width = 54.dp, height = 80.dp)
}

@Composable
fun gridPosterRatio() = if (currentWindowWidth() == WindowWidth.Compact) 168f / 240f else 2f / 3f

private const val LargeFontScale = 1.3f
internal val UpcomingCardWidth = 300.dp
internal val UpcomingCardHeight = 372.dp
private val UpcomingArtHeight = 280.dp
internal val WideCardWidth = 250.dp
internal val ListPosterWidth = 92.dp
internal val ListPosterHeight = 134.dp
internal const val WideRatio = 16f / 9f
