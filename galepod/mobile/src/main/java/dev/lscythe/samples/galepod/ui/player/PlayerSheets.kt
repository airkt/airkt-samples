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

package dev.lscythe.samples.galepod.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.core.player.model.PlayerEpisode
import dev.lscythe.samples.galepod.designsystem.component.HtmlTextContainer
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import dev.lscythe.samples.galepod.designsystem.theme.GalepodType
import dev.lscythe.samples.galepod.ui.shared.GalepodSheet
import dev.lscythe.samples.galepod.ui.shared.QueueBottomSheet
import dev.lscythe.samples.galepod.ui.shared.SheetTitle
import dev.lscythe.samples.galepod.ui.shared.SkipSilenceRow
import dev.lscythe.samples.galepod.ui.shared.linesUnlessLargeText
import dev.lscythe.samples.galepod.ui.shared.pressable
import java.time.Duration
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.math.abs

private val PlaybackSpeedOptions = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
private val SleepTimerMinutesOptions = listOf(15, 30, 45, 60)

enum class PlayerSheet { Queue, Speed, SleepTimer, Notes }

@Composable
internal fun PlayerSheets(openSheet: PlayerSheet?, uiState: PlayerUiState, actions: PlayerControlActions, onDismiss: () -> Unit) {
    val playerState = uiState.episodePlayerState
    when (openSheet) {
        PlayerSheet.Queue -> QueueBottomSheet(
            queue = playerState.queue,
            onDismissRequest = onDismiss,
            onPlayFromQueue = { index ->
                actions.onPlayFromQueue(index)
                onDismiss()
            },
            onRemoveFromQueue = actions.onRemoveFromQueue,
            onClearQueue = actions.onClearQueue,
        )

        PlayerSheet.Speed -> SpeedSheet(
            podcastName = uiState.speedPodcastName,
            currentSpeed = playerState.playbackSpeed.toMillis() / 1000f,
            skipsSilence = playerState.skipSilenceEnabled,
            onSelectSpeed = { speed ->
                actions.onSetPlaybackSpeed(speed)
                onDismiss()
            },
            onToggleSkipSilence = actions.onSetSkipSilence,
            onDismiss = onDismiss,
        )

        PlayerSheet.SleepTimer -> SleepTimerSheet(
            timeLeft = playerState.sleepTimerRemaining?.takeIf { it > Duration.ZERO },
            onSelectTime = { time ->
                actions.onSetSleepTimer(time)
                onDismiss()
            },
            onDismiss = onDismiss,
        )

        PlayerSheet.Notes -> uiState.displayedEpisode?.let { NotesSheet(it, onDismiss) }

        null -> Unit
    }
}

@Composable
private fun SpeedSheet(
    podcastName: String?,
    currentSpeed: Float,
    skipsSilence: Boolean,
    onSelectSpeed: (Float) -> Unit,
    onToggleSkipSilence: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    GalepodSheet(onDismiss) {
        Column {
            SheetTitle(stringResource(R.string.playback_speed))
            if (!podcastName.isNullOrBlank()) {
                Text(
                    text = stringResource(R.string.speed_saved_for_podcast, podcastName),
                    style = GalepodType.settingsDetail,
                    color = GalepodTheme.colors.textQuiet,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PlaybackSpeedOptions.forEach { speed ->
                SheetOption(
                    text = formatSpeed(speed),
                    style = GalepodType.speedOption,
                    isSelected = abs(speed - currentSpeed) < 0.05f,
                    onClick = { onSelectSpeed(speed) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        SkipSilenceRow(skipsSilence, onToggleSkipSilence)
    }
}

@Composable
private fun SleepTimerSheet(timeLeft: Duration?, onSelectTime: (Duration?) -> Unit, onDismiss: () -> Unit) {
    GalepodSheet(onDismiss) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SheetTitle(stringResource(R.string.sleep_timer), Modifier.weight(1f))
            if (timeLeft != null) {
                Text(timeLeft.formatString(), style = GalepodType.sleepTimeLeft, color = GalepodTheme.colors.signalText)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SleepTimerMinutesOptions.forEach { minutes ->
                SheetOption(
                    text = stringResource(R.string.sleep_timer_minutes, minutes),
                    style = GalepodType.sleepOption,
                    isSelected = false,
                    onClick = { onSelectTime(Duration.ofMinutes(minutes.toLong())) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        SheetOption(
            text = stringResource(R.string.sleep_timer_off),
            style = GalepodType.sleepOption,
            isSelected = timeLeft == null,
            onClick = { onSelectTime(null) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun SheetOption(text: String, style: TextStyle, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = GalepodTheme.colors
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .heightIn(min = 56.dp)
            .pressable(RoundedCornerShape(18.dp), if (isSelected) colors.signal else colors.fill, onClick, role = Role.RadioButton)
            .semantics { selected = isSelected },
    ) {
        Text(
            text = text,
            style = style,
            color = if (isSelected) colors.onSignal else colors.text,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun NotesSheet(episode: PlayerEpisode, onDismiss: () -> Unit) {
    val colors = GalepodTheme.colors
    val minutes = episode.duration?.takeIf { it > Duration.ZERO }?.toMinutes()?.toInt()
    GalepodSheet(onDismiss) {
        Column {
            Text(
                text = episode.title,
                style = GalepodType.sheetTitle,
                color = colors.text,
                maxLines = linesUnlessLargeText(2),
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = listOfNotNull(
                    episode.podcastName,
                    NotesDateFormatter.format(episode.published),
                    minutes?.let { stringResource(R.string.episode_minutes, it) },
                ).joinToString(" · "),
                style = GalepodType.settingsDetail,
                color = colors.textQuiet,
            )
        }
        HorizontalDivider(color = colors.fill)
        EpisodeNotes(
            notes = episode.summary,
            style = GalepodType.notes,
            color = colors.textQuiet,
            modifier = Modifier
                .weight(1f, fill = false)
                .heightIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
        )
    }
}

@Composable
internal fun EpisodeNotes(notes: String, style: TextStyle, color: Color, modifier: Modifier = Modifier) {
    val boldColor = GalepodTheme.colors.text
    HtmlTextContainer(notes, modifier.fillMaxWidth()) { formatted ->
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            formatted.withBoldIn(boldColor).paragraphs().forEach { Text(it, style = style, color = color) }
        }
    }
}

internal fun AnnotatedString.paragraphs(): List<AnnotatedString> = buildList {
    var start = 0
    text.split('\n').forEach { line ->
        if (line.isNotBlank()) add(this@paragraphs.subSequence(start, start + line.length))
        start += line.length + 1
    }
}

private fun AnnotatedString.withBoldIn(color: Color): AnnotatedString = buildAnnotatedString {
    append(this@withBoldIn)
    this@withBoldIn.spanStyles
        .filter { it.item.fontWeight == FontWeight.Bold }
        .forEach { addStyle(SpanStyle(color = color), it.start, it.end) }
}

private val NotesDateFormatter by lazy { DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM) }
