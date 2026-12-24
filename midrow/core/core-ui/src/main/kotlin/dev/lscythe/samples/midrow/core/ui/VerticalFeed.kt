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

package dev.lscythe.samples.midrow.core.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowImagePlaceholder
import dev.lscythe.samples.midrow.core.designsystem.component.MidrowNetworkImage
import dev.lscythe.samples.midrow.core.designsystem.component.midrowPlaceholder
import dev.lscythe.samples.midrow.core.designsystem.theme.MidrowTheme
import kotlinx.datetime.LocalDate

@Composable
internal fun VerticalFeedItem(
    title: String,
    overview: String,
    posterPath: String?,
    voteAverage: Double,
    releaseDate: LocalDate?,
    genres: List<String>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = MidrowTheme.shapes.small,
    isPlaceholder: Boolean = false
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(VerticalFeedItemHeight)
            .clip(shape)
            .then(if (isPlaceholder) Modifier else Modifier.clickable(onClick = onClick)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MidrowTheme.spacing.medium)
    ) {
        Box(
            modifier = Modifier
                .width(VerticalFeedItemPosterWidth)
                .fillMaxHeight()
                .clip(shape)
        ) {
            if (isPlaceholder) {
                MidrowImagePlaceholder()
            } else {
                MidrowNetworkImage(
                    modifier = Modifier.fillMaxSize(),
                    model = posterPath,
                    contentDescription = title
                )
            }
            RatingItem(
                rating = voteAverage,
                modifier = Modifier
                    .padding(
                        top = MidrowTheme.spacing.small,
                        start = MidrowTheme.spacing.small
                    )
                    .align(Alignment.TopStart)
                    .then(
                        if (isPlaceholder) {
                            Modifier.midrowPlaceholder(color = MidrowTheme.colors.secondaryOrange)
                        } else {
                            Modifier
                        }
                    )
            )
        }
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Text(
                modifier = if (isPlaceholder) {
                    Modifier
                        .fillMaxWidth()
                        .midrowPlaceholder(color = MidrowTheme.colors.whiteGrey)
                } else {
                    Modifier
                },
                text = title,
                style = MidrowTheme.typography.semiBold.h4,
                color = MidrowTheme.colors.white,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                modifier = if (isPlaceholder) {
                    Modifier
                        .fillMaxWidth()
                        .midrowPlaceholder(color = MidrowTheme.colors.grey)
                } else {
                    Modifier
                },
                text = overview.ifEmpty { stringResource(id = R.string.no_overview) },
                style = MidrowTheme.typography.medium.h5,
                color = MidrowTheme.colors.grey,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Column {
                if (isPlaceholder) {
                    VerticalFeedItemIconAndTextPlaceholder(iconResourceId = R.drawable.ic_calendar)
                    VerticalFeedItemIconAndTextPlaceholder(iconResourceId = R.drawable.ic_film)
                } else {
                    VerticalFeedItemIconAndText(
                        iconResourceId = R.drawable.ic_calendar,
                        text = releaseDate?.year?.toString()
                            ?: stringResource(id = R.string.no_release_date)
                    )
                    VerticalFeedItemIconAndText(
                        iconResourceId = R.drawable.ic_film,
                        text = genres.joinToString(separator = FeedItemGenreSeparator)
                            .ifEmpty { stringResource(id = R.string.no_genre) }
                    )
                }
            }
        }
    }
}

@Composable
internal fun VerticalFeedItemPlaceholder(modifier: Modifier = Modifier) {
    VerticalFeedItem(
        modifier = modifier,
        title = FeedItemPlaceholderText,
        overview = FeedItemPlaceholderText,
        posterPath = FeedItemPlaceholderText,
        voteAverage = FeedItemPlaceholderRating,
        releaseDate = null,
        genres = emptyList(),
        onClick = {},
        isPlaceholder = true
    )
}

@Composable
private fun VerticalFeedItemIconAndText(
    @DrawableRes iconResourceId: Int,
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MidrowTheme.colors.grey,
    isPlaceholder: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MidrowTheme.spacing.extraSmall)
    ) {
        Icon(
            modifier = Modifier.size(VerticalFeedItemIconSize),
            painter = painterResource(id = iconResourceId),
            contentDescription = text,
            tint = color
        )
        Text(
            modifier = if (isPlaceholder) {
                Modifier
                    .fillMaxWidth()
                    .height(VerticalFeedItemIconAndTextPlaceholderHeight)
                    .midrowPlaceholder(color = MidrowTheme.colors.grey)
            } else {
                Modifier
            },
            text = text,
            style = MidrowTheme.typography.medium.h5,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun VerticalFeedItemIconAndTextPlaceholder(
    @DrawableRes iconResourceId: Int,
    modifier: Modifier = Modifier,
    color: Color = MidrowTheme.colors.grey
) {
    VerticalFeedItemIconAndText(
        iconResourceId = iconResourceId,
        text = FeedItemPlaceholderText,
        modifier = modifier,
        color = color,
        isPlaceholder = true
    )
}

private val VerticalFeedItemHeight = 147.dp
private val VerticalFeedItemPosterWidth = 112.dp
private val VerticalFeedItemIconSize = 18.dp
private val VerticalFeedItemIconAndTextPlaceholderHeight = VerticalFeedItemIconSize / 1.5f
