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

import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Test

class DurationFormatTest {

    @Test
    fun zeroDuration_formatsAsMinutesAndSeconds() {
        assertEquals("00:00", Duration.ZERO.formatString())
    }

    @Test
    fun underOneHour_formatsAsMmSs() {
        assertEquals("05:07", Duration.ofSeconds(307).formatString())
        assertEquals("59:59", Duration.ofSeconds(3599).formatString())
    }

    @Test
    fun oneHourOrMore_formatsAsHMmSs() {
        assertEquals("1:00:00", Duration.ofHours(1).formatString())
        assertEquals("2:05:09", Duration.ofSeconds(2 * 3600 + 5 * 60 + 9).formatString())
    }

    @Test
    fun negativeDuration_clampsToZero() {
        assertEquals("00:00", Duration.ofSeconds(-15).formatString())
    }

    @Test
    fun computeSliderFractions_zeroDuration_returnsZeros() {
        assertEquals(0f to 0f, computeSliderFractions(positionMs = 5_000L, bufferedMs = 10_000L, durationMs = 0L))
    }

    @Test
    fun computeSliderFractions_earlyPosition_preservesSubPercentAndBuffered() {
        val (active, buffered) = computeSliderFractions(
            positionMs = 1_000L,
            bufferedMs = 90_000L,
            durationMs = 3_600_000L,
        )
        assertEquals(1_000f / 3_600_000f, active, 0.00001f)
        assertEquals(90_000f / 3_600_000f, buffered, 0.00001f)
    }

    @Test
    fun computeSliderFractions_clampsOutOfBoundsAndBufferedAtLeastActive() {
        val (active, buffered) = computeSliderFractions(
            positionMs = 500L,
            bufferedMs = 100L,
            durationMs = 1_000L,
        )
        assertEquals(0.5f, active, 0.0001f)
        assertEquals(0.5f, buffered, 0.0001f)

        val (clampedActive, clampedBuffered) = computeSliderFractions(
            positionMs = 5_000L,
            bufferedMs = 8_000L,
            durationMs = 1_000L,
        )
        assertEquals(1f, clampedActive, 0.0001f)
        assertEquals(1f, clampedBuffered, 0.0001f)
    }
}
