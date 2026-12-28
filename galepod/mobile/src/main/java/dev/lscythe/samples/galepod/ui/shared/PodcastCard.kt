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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.core.model.PodcastInfo
import dev.lscythe.samples.galepod.designsystem.component.PodcastImage
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import dev.lscythe.samples.galepod.designsystem.theme.GalepodType
import dev.lscythe.samples.galepod.util.quantityStringResource
import java.time.Duration
import java.time.LocalDateTime
import java.time.OffsetDateTime

@Composable
fun PodcastCard(
    podcast: PodcastInfo,
    width: Dp,
    onClick: () -> Unit,
    onToggleFollow: () -> Unit,
    modifier: Modifier = Modifier,
    showsLastUpdate: Boolean = false,
) {
    val colors = GalepodTheme.colors
    val coverShape = MaterialTheme.shapes.medium
    // Rounded bottom corners would cut into the first letters of the name.
    val cardShape = coverShape.copy(bottomStart = ZeroCornerSize, bottomEnd = ZeroCornerSize)
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .width(if (isLargeText()) width * 1.5f else width)
            .focusRing(cardShape)
            .clip(cardShape)
            .clickable(onClick = onClick),
    ) {
        PodcastImage(
            podcastImageUrl = podcast.imageUrl,
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(coverShape),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(verticalArrangement = Arrangement.spacedBy(1.dp), modifier = Modifier.weight(1f)) {
                Text(
                    text = podcast.title,
                    style = GalepodType.cardTitle,
                    color = colors.text,
                    maxLines = linesUnlessLargeText(2),
                    overflow = TextOverflow.Ellipsis,
                )
                podcast.lastEpisodeDate?.takeIf { showsLastUpdate }?.let {
                    Text(
                        text = lastUpdated(it),
                        style = GalepodType.caption,
                        color = colors.textQuiet,
                        maxLines = linesUnlessLargeText(2),
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            FollowButton(podcast.title, isFollowed = podcast.isSubscribed ?: false, onClick = onToggleFollow)
        }
    }
}

@Composable
private fun lastUpdated(updated: OffsetDateTime): String {
    val duration = Duration.between(updated.toLocalDateTime(), LocalDateTime.now())
    val days = duration.toDays().toInt()

    return when {
        days > 28 -> stringResource(R.string.updated_longer)

        days >= 7 -> {
            val weeks = days / 7
            quantityStringResource(R.plurals.updated_weeks_ago, weeks, weeks)
        }

        days > 0 -> quantityStringResource(R.plurals.updated_days_ago, days, days)

        else -> stringResource(R.string.updated_today)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .padding(horizontal = 20.dp),
    ) {
        Text(
            text = text,
            style = GalepodType.sectionTitle,
            color = GalepodTheme.colors.text,
            modifier = Modifier.semantics { heading() },
        )
    }
}
