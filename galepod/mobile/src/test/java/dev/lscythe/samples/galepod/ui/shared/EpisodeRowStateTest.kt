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

import dev.lscythe.samples.galepod.core.player.EpisodePlayerState
import dev.lscythe.samples.galepod.core.player.model.PlayerEpisode
import dev.lscythe.samples.galepod.player.EpisodeProgress
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.time.Duration

private const val EPISODE = "episode"
private val length: Duration = Duration.ofMinutes(38)

private fun playing(
    uri: String = EPISODE,
    isPlaying: Boolean = false,
    isBuffering: Boolean = false,
    elapsed: Duration = Duration.ofMillis(2_112_000),
    duration: Duration = Duration.ofMillis(3_128_000),
) = EpisodePlayerState(
    currentEpisode = PlayerEpisode(uri = uri),
    isPlaying = isPlaying,
    isBuffering = isBuffering,
    timeElapsed = elapsed,
    duration = duration,
)

private fun stateOf(
    playerState: EpisodePlayerState = EpisodePlayerState(),
    progress: EpisodeProgress? = null,
    duration: Duration? = length,
) = episodeRowState(EPISODE, duration, playerState, progress)

class EpisodeRowStateTest :
    FunSpec({
        test("an episode nobody opened shows its length") {
            stateOf() shouldBe EpisodeRowState(EpisodeRowStatus.NotStarted, minutes = 38)
        }

        test("a full length counts whole minutes") {
            stateOf(duration = Duration.ofSeconds(3_680)).minutes shouldBe 61
        }

        test("an episode shorter than a minute counts as one") {
            stateOf(duration = Duration.ofSeconds(40)).minutes shouldBe 1
        }

        test("an episode that plays elsewhere doesn't change the row") {
            stateOf(playerState = playing(uri = "other", isPlaying = true)).status shouldBe
                EpisodeRowStatus.NotStarted
        }

        test("a started episode shows what is left and how far it got") {
            stateOf(progress = EpisodeProgress(positionMs = 750_000, durationMs = 1_000_000)) shouldBe
                EpisodeRowState(EpisodeRowStatus.Started, minutes = 5, playedFraction = 0.75f)
        }

        test("a started episode without a saved length uses the one from the feed") {
            stateOf(progress = EpisodeProgress(positionMs = 1_140_000)) shouldBe
                EpisodeRowState(EpisodeRowStatus.Started, minutes = 19, playedFraction = 0.5f)
        }

        test("a finished episode is played") {
            stateOf(progress = EpisodeProgress(isPlayed = true)).status shouldBe EpisodeRowStatus.Played
        }

        test("the playing episode shows what is left, rounded up") {
            stateOf(playerState = playing(isPlaying = true)) shouldBe
                EpisodeRowState(EpisodeRowStatus.Playing, minutes = 17)
        }

        test("the playing episode is not played, even when it was finished before") {
            stateOf(
                playerState = playing(isPlaying = true),
                progress = EpisodeProgress(isPlayed = true),
            ).status shouldBe EpisodeRowStatus.Playing
        }

        test("the current episode loads while it buffers") {
            stateOf(playerState = playing(isPlaying = true, isBuffering = true)) shouldBe
                EpisodeRowState(EpisodeRowStatus.Loading, minutes = 17)
        }

        test("the paused episode follows the player, not the saved position") {
            stateOf(
                playerState = playing(elapsed = Duration.ofMinutes(10), duration = Duration.ofMinutes(20)),
                progress = EpisodeProgress(positionMs = 1, durationMs = 1_200_000),
            ) shouldBe EpisodeRowState(EpisodeRowStatus.Paused, minutes = 10, playedFraction = 0.5f)
        }

        test("a paused episode that was marked as played is played") {
            stateOf(playerState = playing(), progress = EpisodeProgress(isPlayed = true)).status shouldBe
                EpisodeRowStatus.Played
        }

        test("a second over a minute left is two minutes") {
            stateOf(progress = EpisodeProgress(positionMs = 939_000, durationMs = 1_000_000)).minutes shouldBe 2
        }

        test("exactly a minute left is one minute") {
            stateOf(progress = EpisodeProgress(positionMs = 940_000, durationMs = 1_000_000)).minutes shouldBe 1
        }

        test("under a minute left is zero minutes") {
            stateOf(progress = EpisodeProgress(positionMs = 941_000, durationMs = 1_000_000)).minutes shouldBe 0
        }

        test("an unknown length has no minutes") {
            stateOf(duration = null).minutes shouldBe null
            stateOf(duration = null, progress = EpisodeProgress(positionMs = 5_000)) shouldBe
                EpisodeRowState(EpisodeRowStatus.Started, minutes = null)
        }
    })
