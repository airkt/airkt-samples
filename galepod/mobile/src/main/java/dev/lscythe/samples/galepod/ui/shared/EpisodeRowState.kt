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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import dev.lscythe.samples.galepod.core.model.EpisodeInfo
import dev.lscythe.samples.galepod.core.player.EpisodePlayerState
import dev.lscythe.samples.galepod.player.EpisodeProgress
import java.time.Duration

enum class EpisodeRowStatus { NotStarted, Started, Played, Playing, Loading, Paused }

/**
 * What a list shows of an episode.
 *
 * @property minutes The length of an episode that wasn't started, otherwise what is left of it. Zero is less than a
 * minute left, null is an unknown length.
 * @property playedFraction Only set where the row draws it, so a playing row doesn't change on every player tick.
 */
@Immutable
data class EpisodeRowState(val status: EpisodeRowStatus, val minutes: Int?, val playedFraction: Float = 0f) {
    val isCurrent: Boolean
        get() = status == EpisodeRowStatus.Playing ||
            status == EpisodeRowStatus.Loading ||
            status == EpisodeRowStatus.Paused
}

/** A lookup that stays the same object, so a list isn't rebuilt when only the player's position moves. */
@Composable
fun rememberEpisodeRowStates(
    playerState: EpisodePlayerState,
    episodeProgress: Map<String, EpisodeProgress>,
): (EpisodeInfo) -> EpisodeRowState {
    val currentPlayerState by rememberUpdatedState(playerState)
    val currentProgress by rememberUpdatedState(episodeProgress)
    return remember {
        { episode ->
            episodeRowState(episode.uri, episode.duration, currentPlayerState, currentProgress[episode.uri])
        }
    }
}

internal fun episodeRowState(
    episodeUri: String,
    episodeDuration: Duration?,
    playerState: EpisodePlayerState,
    progress: EpisodeProgress?,
): EpisodeRowState {
    val isCurrent = playerState.currentEpisode?.uri == episodeUri
    val status = when {
        isCurrent && playerState.isBuffering -> EpisodeRowStatus.Loading
        isCurrent && playerState.isPlaying -> EpisodeRowStatus.Playing
        progress?.isPlayed == true -> EpisodeRowStatus.Played
        isCurrent -> EpisodeRowStatus.Paused
        progress?.hasStarted == true -> EpisodeRowStatus.Started
        else -> EpisodeRowStatus.NotStarted
    }
    val lengthMs = listOfNotNull(
        playerState.duration.toMillis().takeIf { isCurrent },
        progress?.durationMs,
        episodeDuration?.toMillis(),
    ).firstOrNull { it > 0L }
    val positionMs = when (status) {
        EpisodeRowStatus.NotStarted -> 0L
        EpisodeRowStatus.Started, EpisodeRowStatus.Played -> progress?.positionMs ?: 0L
        else -> playerState.timeElapsed.toMillis()
    }
    val showsProgress = status == EpisodeRowStatus.Started || status == EpisodeRowStatus.Paused

    return EpisodeRowState(
        status = status,
        minutes = lengthMs?.let {
            if (status == EpisodeRowStatus.NotStarted) wholeMinutes(it) else minutesLeft(it - positionMs)
        },
        playedFraction = if (showsProgress && lengthMs != null) {
            (positionMs.toFloat() / lengthMs).coerceIn(0f, 1f)
        } else {
            0f
        },
    )
}

private const val MINUTE_MS = 60_000L

private fun wholeMinutes(lengthMs: Long): Int = (lengthMs / MINUTE_MS).toInt().coerceAtLeast(1)

private fun minutesLeft(leftMs: Long): Int = if (leftMs < MINUTE_MS) 0 else ((leftMs + MINUTE_MS - 1) / MINUTE_MS).toInt()
