/*
 * Copyright 2021 The Android Open Source Project
 * Modified by AirKt for Galepod, 2026.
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

import androidx.annotation.DrawableRes
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import dev.lscythe.samples.galepod.R
import dev.lscythe.samples.galepod.core.player.model.PlayerEpisode
import dev.lscythe.samples.galepod.designsystem.theme.GalepodTheme
import dev.lscythe.samples.galepod.designsystem.theme.GalepodType
import dev.lscythe.samples.galepod.ui.shared.GalepodMenu
import dev.lscythe.samples.galepod.ui.shared.GalepodMenuItem
import dev.lscythe.samples.galepod.ui.shared.RoundIconButton
import dev.lscythe.samples.galepod.ui.shared.SockBar
import dev.lscythe.samples.galepod.ui.shared.SockSize
import dev.lscythe.samples.galepod.ui.shared.Spinner
import dev.lscythe.samples.galepod.ui.shared.isLargeText
import dev.lscythe.samples.galepod.ui.shared.pressable
import java.time.Duration

private val SeekStep = Duration.ofSeconds(10)

data class PlayerControlActions(
    val onPlayPress: () -> Unit = {},
    val onPausePress: () -> Unit = {},
    val onAdvanceBy: (Duration) -> Unit = {},
    val onRewindBy: (Duration) -> Unit = {},
    val onNext: () -> Unit = {},
    val onPrevious: () -> Unit = {},
    val onSeekingStarted: () -> Unit = {},
    val onSeekingFinished: (newElapsed: Duration) -> Unit = {},
    val onSetPlaybackSpeed: (Float) -> Unit = {},
    val onSetSkipSilence: (Boolean) -> Unit = {},
    val onTogglePlayed: () -> Unit = {},
    val onSetSleepTimer: (Duration?) -> Unit = {},
    val onRemoveFromQueue: (PlayerEpisode) -> Unit = {},
    val onPlayFromQueue: (Int) -> Unit = {},
    val onClearQueue: () -> Unit = {},
    val onAddToQueue: () -> Unit = {},
    val onSwitchToActiveEpisode: () -> Unit = {},
    val onBack: () -> Unit = {},
    val onShare: () -> Unit = {},
    val onOpenSheet: (PlayerSheet) -> Unit = {},
)

@Composable
internal fun PlayerTopBar(
    uiState: PlayerUiState,
    actions: PlayerControlActions,
    modifier: Modifier = Modifier,
    hasNotesInMenu: Boolean = false,
) {
    val tint = GalepodTheme.colors.text
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
    ) {
        RoundIconButton(R.drawable.ic_arrow_back, stringResource(R.string.cd_back), actions.onBack, size = 48.dp, tint = tint)
        Spacer(Modifier.weight(1f))
        RoundIconButton(
            icon = R.drawable.ic_playlist_add,
            label = stringResource(R.string.add_to_queue),
            onClick = actions.onAddToQueue,
            size = 48.dp,
            tint = tint,
        )
        MoreButton(uiState, actions, hasNotesInMenu)
    }
}

@Composable
private fun MoreButton(uiState: PlayerUiState, actions: PlayerControlActions, hasNotesInMenu: Boolean) {
    var isMenuOpen by remember { mutableStateOf(false) }
    fun closeThen(action: () -> Unit): () -> Unit = {
        isMenuOpen = false
        action()
    }
    Box {
        RoundIconButton(
            icon = R.drawable.ic_more_vert,
            label = stringResource(R.string.cd_more),
            onClick = { isMenuOpen = true },
            size = 48.dp,
            tint = GalepodTheme.colors.text,
        )
        GalepodMenu(isMenuOpen, onDismissRequest = { isMenuOpen = false }, offset = DpOffset(x = (-8).dp, y = 0.dp)) {
            GalepodMenuItem(
                icon = R.drawable.ic_queue_music,
                text = stringResource(R.string.queue_title, uiState.episodePlayerState.queue.size),
                onClick = closeThen { actions.onOpenSheet(PlayerSheet.Queue) },
            )
            if (hasNotesInMenu && uiState.hasNotes) {
                GalepodMenuItem(
                    icon = R.drawable.ic_notes,
                    text = stringResource(R.string.show_notes),
                    onClick = closeThen { actions.onOpenSheet(PlayerSheet.Notes) },
                )
            }
            val isPlayed = uiState.displayedEpisodeProgress?.isPlayed == true
            GalepodMenuItem(
                icon = R.drawable.ic_check,
                text = stringResource(if (isPlayed) R.string.mark_as_unplayed else R.string.mark_as_played),
                onClick = closeThen(actions.onTogglePlayed),
            )
            GalepodMenuItem(
                icon = R.drawable.ic_share,
                text = stringResource(R.string.share_episode),
                onClick = closeThen(actions.onShare),
            )
        }
    }
}

@Composable
internal fun NowPlayingPill(title: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = GalepodTheme.colors
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .height(44.dp)
            .pressable(CircleShape, colors.text, onClick)
            .padding(start = 10.dp, end = 16.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_windsock_on_text),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = stringResource(R.string.now_playing_banner, title),
            style = GalepodType.pill,
            color = colors.sky,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlayerProgressBar(
    uiState: PlayerUiState,
    onSeekingStarted: () -> Unit,
    onSeekingFinished: (newElapsed: Duration) -> Unit,
    modifier: Modifier = Modifier,
    size: SockSize = SockSize.Phone,
) {
    val episodeUri = uiState.displayedEpisode?.uri
    var isSeeking by remember(episodeUri) { mutableStateOf(false) }
    var seekingPositionMs by remember(episodeUri) { mutableLongStateOf(0L) }
    val durationMs = uiState.displayedDuration?.toMillis()?.coerceAtLeast(0L) ?: 0L
    val hasDuration = durationMs > 0L
    val positionMs = if (isSeeking) seekingPositionMs else uiState.displayedPosition.toMillis().coerceAtLeast(0L)
    val (played, loaded) = computeSliderFractions(positionMs, uiState.displayedBuffer.toMillis(), durationMs)
    val positionLabel = Duration.ofMillis(positionMs).formatString()
    val durationLabel = if (hasDuration) Duration.ofMillis(durationMs).formatString() else "--:--"
    val description = stringResource(R.string.player_position, positionLabel, durationLabel)
    val sliderState = remember(episodeUri) { SliderState(value = played) }
    sliderState.value = played

    Column(modifier) {
        Slider(
            state = sliderState,
            enabled = hasDuration,
            interactionSource = remember(episodeUri) { MutableInteractionSource() },
            onValueChange = { fraction ->
                if (!isSeeking) {
                    isSeeking = true
                    onSeekingStarted()
                }
                seekingPositionMs = (fraction.coerceIn(0f, 1f) * durationMs).toLong()
            },
            onValueChangeFinished = {
                isSeeking = false
                onSeekingFinished(Duration.ofMillis(seekingPositionMs))
            },
            thumb = {},
            track = { SockBar(played, loaded, hasHandle = hasDuration, size = size) },
            modifier = Modifier
                .fillMaxWidth()
                .semantics { stateDescription = description },
        )
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
        ) {
            Text(positionLabel, style = GalepodType.time, color = GalepodTheme.colors.text)
            Text(durationLabel, style = GalepodType.time, color = GalepodTheme.colors.text)
        }
    }
}

@Composable
internal fun PlayerButtons(uiState: PlayerUiState, actions: PlayerControlActions, modifier: Modifier = Modifier) {
    val isActive = uiState.isViewingActiveEpisode
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        SkyButton(R.drawable.ic_skip_previous, R.string.cd_skip_previous, isActive, onClick = actions.onPrevious)
        SkyButton(R.drawable.ic_replay_10, R.string.cd_replay10, isActive, isLarge = true) { actions.onRewindBy(SeekStep) }
        PlayPauseButton(
            showsPause = uiState.showsPause,
            isLoading = uiState.showsPause && uiState.episodePlayerState.isBuffering,
            onClick = if (uiState.showsPause) actions.onPausePress else actions.onPlayPress,
        )
        SkyButton(R.drawable.ic_forward_10, R.string.cd_forward10, isActive, isLarge = true) { actions.onAdvanceBy(SeekStep) }
        SkyButton(R.drawable.ic_skip_next, R.string.cd_skip_next, uiState.canSkipNext, onClick = actions.onNext)
    }
}

@Composable
private fun SkyButton(@DrawableRes icon: Int, label: Int, isEnabled: Boolean, isLarge: Boolean = false, onClick: () -> Unit) {
    RoundIconButton(
        icon = icon,
        label = stringResource(label),
        onClick = onClick,
        size = if (isLarge) 58.dp else 50.dp,
        iconSize = if (isLarge) 30.dp else 24.dp,
        fill = GalepodTheme.colors.skyFill,
        tint = GalepodTheme.colors.text,
        enabled = isEnabled,
    )
}

@Composable
private fun PlayPauseButton(showsPause: Boolean, isLoading: Boolean, onClick: () -> Unit) {
    val colors = GalepodTheme.colors
    val label = stringResource(if (showsPause) R.string.cd_pause else R.string.cd_play)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(88.dp)
            .pressable(CircleShape, colors.signal, onClick)
            .semantics { contentDescription = label },
    ) {
        if (isLoading) {
            Spinner(color = colors.onSignal, strokeWidth = 4.5.dp, modifier = Modifier.size(34.dp))
        } else {
            Icon(
                painter = painterResource(if (showsPause) R.drawable.ic_pause else R.drawable.ic_play_arrow),
                contentDescription = null,
                tint = colors.onSignal,
                modifier = Modifier.size(42.dp),
            )
        }
    }
}

@Composable
internal fun PlayerTools(
    uiState: PlayerUiState,
    onOpenSheet: (PlayerSheet) -> Unit,
    modifier: Modifier = Modifier,
    hasNotes: Boolean = uiState.hasNotes,
) {
    val playerState = uiState.episodePlayerState
    val speed = playerState.playbackSpeed.toMillis() / 1000f
    val sleepTimer = stringResource(R.string.sleep_timer)
    val timeLeft = playerState.sleepTimerRemaining?.takeIf { it > Duration.ZERO }?.formatString()
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = if (isLargeText()) 2 else 4,
        modifier = modifier.fillMaxWidth(),
    ) {
        PlayerTool(
            icon = R.drawable.ic_speed,
            text = formatSpeed(speed),
            isActive = speed != 1f || playerState.skipSilenceEnabled,
            label = stringResource(R.string.cd_action_and_length, stringResource(R.string.playback_speed), formatSpeed(speed)),
            onClick = { onOpenSheet(PlayerSheet.Speed) },
        )
        PlayerTool(
            icon = R.drawable.ic_timer,
            text = timeLeft ?: sleepTimer,
            isActive = timeLeft != null,
            label = timeLeft?.let { stringResource(R.string.cd_action_and_length, sleepTimer, it) } ?: sleepTimer,
            onClick = { onOpenSheet(PlayerSheet.SleepTimer) },
        )
        val queueLabel = if (playerState.queue.isEmpty()) {
            stringResource(R.string.view_queue)
        } else {
            stringResource(R.string.queue_title, playerState.queue.size)
        }
        PlayerTool(R.drawable.ic_queue_music, queueLabel) { onOpenSheet(PlayerSheet.Queue) }
        if (hasNotes) {
            PlayerTool(R.drawable.ic_notes, stringResource(R.string.show_notes)) { onOpenSheet(PlayerSheet.Notes) }
        }
    }
}

@Composable
private fun RowScope.PlayerTool(
    @DrawableRes icon: Int,
    text: String,
    isActive: Boolean = false,
    label: String = text,
    onClick: () -> Unit,
) {
    val colors = GalepodTheme.colors
    val contentColor = if (isActive) colors.sky else colors.text
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
        modifier = Modifier
            .weight(1f)
            .heightIn(min = 60.dp)
            .pressable(RoundedCornerShape(18.dp), if (isActive) colors.text else colors.skyFill, onClick)
            .semantics { contentDescription = label }
            .padding(horizontal = 4.dp, vertical = 6.dp),
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = contentColor, modifier = Modifier.size(21.dp))
        Text(text, style = GalepodType.tool, color = contentColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
