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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.core.player.model.PlayerEpisode
import dev.lscythe.samples.galepod.designsystem.component.PodcastImage
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import dev.lscythe.samples.galepod.designsystem.theme.GalepodType

@Composable
fun QueueBottomSheet(
    queue: List<PlayerEpisode>,
    onDismissRequest: () -> Unit,
    onPlayFromQueue: (Int) -> Unit,
    onRemoveFromQueue: (PlayerEpisode) -> Unit,
    onClearQueue: () -> Unit,
) {
    GalepodSheet(onDismissRequest) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = 44.dp)) {
            SheetTitle(stringResource(R.string.queue_title, queue.size), Modifier.weight(1f))
            if (queue.isNotEmpty()) {
                val colors = GalepodTheme.colors
                SmallButton(stringResource(R.string.clear), colors.text, colors.fill, onClearQueue)
            }
        }
        if (queue.isEmpty()) {
            EmptyState(
                heading = stringResource(R.string.queue_empty_title),
                text = stringResource(R.string.queue_empty_message),
                image = R.drawable.windsock_hanging_on_card,
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f, fill = false),
            ) {
                itemsIndexed(queue, key = { index, episode -> "${episode.uri}_$index" }) { index, episode ->
                    QueueRow(
                        position = index + 1,
                        episode = episode,
                        onPlay = { onPlayFromQueue(index) },
                        onRemove = { onRemoveFromQueue(episode) },
                    )
                }
            }
        }
    }
}

@Composable
private fun QueueRow(position: Int, episode: PlayerEpisode, onPlay: () -> Unit, onRemove: () -> Unit) {
    val colors = GalepodTheme.colors
    val shape = RoundedCornerShape(12.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .focusRing(shape, gap = (-3).dp)
            .clip(shape)
            .clickable(onClick = onPlay),
    ) {
        Text(
            text = position.toString(),
            style = GalepodType.queuePosition,
            color = colors.signalText,
            modifier = Modifier.widthIn(min = 18.dp),
        )
        PodcastImage(
            podcastImageUrl = episode.podcastImageUrl,
            contentDescription = null,
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp)),
        )
        Column(Modifier.weight(1f)) {
            Text(
                text = episode.title,
                style = GalepodType.cardTitle,
                color = colors.text,
                maxLines = linesUnlessLargeText(1),
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = episode.podcastName,
                style = GalepodType.caption,
                color = colors.textQuiet,
                maxLines = linesUnlessLargeText(1),
                overflow = TextOverflow.Ellipsis,
            )
        }
        RoundIconButton(
            icon = R.drawable.ic_delete,
            label = stringResource(R.string.cd_remove_from_queue),
            onClick = onRemove,
            iconSize = 20.dp,
        )
    }
}
