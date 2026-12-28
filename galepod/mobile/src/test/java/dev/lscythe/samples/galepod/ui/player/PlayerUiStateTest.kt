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

import dev.lscythe.samples.galepod.core.player.EpisodePlayerState
import dev.lscythe.samples.galepod.core.player.model.PlayerEpisode
import dev.lscythe.samples.galepod.player.EpisodeProgress
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.time.Duration

private val playing = EpisodePlayerState(
    currentEpisode = PlayerEpisode(uri = "playing", podcastName = "Field notes"),
    timeElapsed = Duration.ofMinutes(3),
)
private val otherEpisode = PlayerUiState(
    displayedEpisode = PlayerEpisode(uri = "other", podcastName = "Slow ferry"),
    isViewingActiveEpisode = false,
    episodePlayerState = playing,
)

class PlayerUiStateTest :
    FunSpec({
        test("the playing episode is at the player's position") {
            val state = PlayerUiState(displayedEpisode = playing.currentEpisode, episodePlayerState = playing)

            state.displayedPosition shouldBe Duration.ofMinutes(3)
        }

        test("another episode is where it was left") {
            val state = otherEpisode.copy(displayedEpisodeProgress = EpisodeProgress(positionMs = 60_000, durationMs = 600_000))

            state.displayedPosition shouldBe Duration.ofMinutes(1)
        }

        test("another episode that was never started is at the beginning") {
            otherEpisode.displayedPosition shouldBe Duration.ZERO
        }

        test("the playing episode is as long as the player says, or else the feed") {
            val episode = PlayerEpisode(uri = "playing", duration = Duration.ofMinutes(50))
            val state = PlayerUiState(displayedEpisode = episode, episodePlayerState = playing)

            state.displayedDuration shouldBe Duration.ofMinutes(50)
            state.copy(episodePlayerState = playing.copy(duration = Duration.ofMinutes(52)))
                .displayedDuration shouldBe Duration.ofMinutes(52)
        }

        test("another episode doesn't take the length or the queue of the playing one") {
            val state = otherEpisode.copy(
                displayedEpisode = PlayerEpisode(uri = "other", duration = Duration.ofMinutes(10)),
                episodePlayerState = playing.copy(
                    duration = Duration.ofMinutes(52),
                    bufferedPosition = Duration.ofMinutes(4),
                    isPlaying = true,
                    queue = listOf(PlayerEpisode(uri = "queued")),
                ),
            )

            state.displayedDuration shouldBe Duration.ofMinutes(10)
            state.displayedBuffer shouldBe Duration.ZERO
            state.canSkipNext shouldBe false
            state.showsPause shouldBe false
        }

        test("an episode that is still loading can be paused") {
            PlayerUiState(episodePlayerState = playing.copy(isBuffering = true)).showsPause shouldBe true
        }

        test("the speed belongs to the podcast that is playing, not the one on screen") {
            otherEpisode.speedPodcastName shouldBe "Field notes"
        }
    })
