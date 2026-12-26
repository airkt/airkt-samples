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

package dev.lscythe.samples.galepod.player

import android.content.SharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackPreferencesTest {

    @Test
    fun saveAndLoadPlayback_restoresState() {
        val store = SharedPreferencesPlaybackStateStore(FakeSharedPreferences())

        store.savePlayback(
            SavedPlayback(
                episodeUri = "https://example.com/ep1",
                positionMs = 42_500L,
                playbackSpeed = 1.5f,
            ),
        )

        val loaded = store.loadPlayback()
        assertEquals(
            SavedPlayback(
                episodeUri = "https://example.com/ep1",
                positionMs = 42_500L,
                playbackSpeed = 1.5f,
            ),
            loaded,
        )
    }

    @Test
    fun savePlayback_clampsNegativePositionAndOutOfRangeSpeed() {
        val store = SharedPreferencesPlaybackStateStore(FakeSharedPreferences())

        store.savePlayback(
            SavedPlayback(
                episodeUri = "ep-clamp",
                positionMs = -100L,
                playbackSpeed = 9.0f,
            ),
        )

        val loaded = store.loadPlayback()
        assertEquals(0L, loaded?.positionMs)
        assertEquals(3.0f, loaded?.playbackSpeed ?: 0f, 0.001f)
    }

    @Test
    fun clearPlayback_removesSavedEpisode() {
        val store = SharedPreferencesPlaybackStateStore(FakeSharedPreferences())
        store.savePlayback(SavedPlayback(episodeUri = "ep-1", positionMs = 10_000L, playbackSpeed = 1.25f))

        store.clearPlayback()

        assertNull(store.loadPlayback())
    }

    @Test
    fun savePlayback_ignoresBlankUri() {
        val store = SharedPreferencesPlaybackStateStore(FakeSharedPreferences())

        store.savePlayback(SavedPlayback(episodeUri = "   ", positionMs = 1_000L))

        assertNull(store.loadPlayback())
    }

    @Test
    fun podcastNotifications_persistPerPodcast() {
        val store = SharedPreferencesPlaybackStateStore(FakeSharedPreferences())

        assertFalse(store.isPodcastNotificationsEnabled("pod-1"))
        store.setPodcastNotificationsEnabled("pod-1", true)
        store.setPodcastNotificationsEnabled("pod-2", true)

        assertTrue(store.isPodcastNotificationsEnabled("pod-1"))
        assertTrue(store.isPodcastNotificationsEnabled("pod-2"))

        store.setPodcastNotificationsEnabled("pod-1", false)
        assertFalse(store.isPodcastNotificationsEnabled("pod-1"))
        assertTrue(store.isPodcastNotificationsEnabled("pod-2"))
    }

    @Test
    fun episodeProgress_savesLoadsAndUpdatesFlow() {
        val store = SharedPreferencesPlaybackStateStore(FakeSharedPreferences())

        store.saveEpisodeProgress("ep-1", positionMs = 120_000L, durationMs = 600_000L)

        val progress = store.getEpisodeProgress("ep-1")
        assertEquals(EpisodeProgress(positionMs = 120_000L, durationMs = 600_000L, isPlayed = false), progress)
        assertEquals(0.2f, progress?.progressFraction ?: 0f, 0.001f)
        assertTrue(progress?.hasStarted == true)
        assertEquals(progress, store.episodeProgressFlow.value["ep-1"])
    }

    @Test
    fun isEpisodeCompleted_checksFractionAndTailThresholds() {
        assertFalse(isEpisodeCompleted(positionMs = 0L, durationMs = 0L))
        assertFalse(isEpisodeCompleted(positionMs = 500_000L, durationMs = 1_000_000L))
        assertTrue(isEpisodeCompleted(positionMs = 950_000L, durationMs = 1_000_000L))
        assertTrue(isEpisodeCompleted(positionMs = 992_000L, durationMs = 1_000_000L))
        assertFalse(isEpisodeCompleted(positionMs = 25_000L, durationMs = 30_000L))
    }

    @Test
    fun markEpisodePlayed_togglesPlayedAndPosition() {
        val store = SharedPreferencesPlaybackStateStore(FakeSharedPreferences())
        store.saveEpisodeProgress("ep-1", positionMs = 30_000L, durationMs = 300_000L)

        store.markEpisodePlayed("ep-1", durationMs = 0L, played = true)
        val played = store.getEpisodeProgress("ep-1")
        assertTrue(played?.isPlayed == true)
        assertEquals(300_000L, played?.positionMs)
        assertEquals(1f, played?.progressFraction ?: 0f, 0.001f)

        store.markEpisodePlayed("ep-1", durationMs = 0L, played = false)
        val unplayed = store.getEpisodeProgress("ep-1")
        assertFalse(unplayed?.isPlayed == true)
        assertEquals(0L, unplayed?.positionMs)
        assertEquals(300_000L, unplayed?.durationMs)
    }

    @Test
    fun queuePersistence_preservesOrderFiltersBlanksAndClears() {
        val store = SharedPreferencesPlaybackStateStore(FakeSharedPreferences())

        store.saveQueue(listOf("ep-3", "   ", "ep-1", "ep-3", "ep-2"))
        assertEquals(listOf("ep-3", "ep-1", "ep-2"), store.loadQueue())

        store.clearQueue()
        assertTrue(store.loadQueue().isEmpty())
    }

    @Test
    fun skipSilence_persistsAndUpdatesFlow() {
        val prefs = FakeSharedPreferences()
        val store = SharedPreferencesPlaybackStateStore(prefs)
        assertFalse(store.isSkipSilenceEnabled())

        store.setSkipSilenceEnabled(true)
        assertTrue(store.isSkipSilenceEnabled())
        assertTrue(store.skipSilenceFlow.value)

        val reloaded = SharedPreferencesPlaybackStateStore(prefs)
        assertTrue(reloaded.isSkipSilenceEnabled())
    }

    @Test
    fun podcastSpeed_isolatesPerPodcastAndFallsBackToDefault() {
        val prefs = FakeSharedPreferences()
        val store = SharedPreferencesPlaybackStateStore(prefs)
        assertEquals(1.0f, store.loadDefaultSpeed(), 0.001f)
        assertNull(store.loadPodcastSpeed("pod-a"))

        store.saveDefaultSpeed(1.25f)
        store.savePodcastSpeed("pod-a", 1.5f)
        store.savePodcastSpeed("pod-b", 2.0f)

        val reloaded = SharedPreferencesPlaybackStateStore(prefs)
        assertEquals(1.25f, reloaded.loadDefaultSpeed(), 0.001f)
        assertEquals(1.5f, reloaded.loadPodcastSpeed("pod-a") ?: 0f, 0.001f)
        assertEquals(2.0f, reloaded.loadPodcastSpeed("pod-b") ?: 0f, 0.001f)
        assertNull(reloaded.loadPodcastSpeed("pod-c"))
    }
}

private class FakeSharedPreferences : SharedPreferences {
    private val data = mutableMapOf<String, Any?>()

    override fun getAll(): MutableMap<String, *> = data.toMutableMap()
    override fun getString(key: String?, defValue: String?): String? = data[key] as? String ?: defValue
    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
        (data[key] as? Set<String>)?.toMutableSet() ?: defValues
    override fun getInt(key: String?, defValue: Int): Int = data[key] as? Int ?: defValue
    override fun getLong(key: String?, defValue: Long): Long = data[key] as? Long ?: defValue
    override fun getFloat(key: String?, defValue: Float): Float = data[key] as? Float ?: defValue
    override fun getBoolean(key: String?, defValue: Boolean): Boolean = data[key] as? Boolean ?: defValue
    override fun contains(key: String?): Boolean = data.containsKey(key)
    override fun edit(): SharedPreferences.Editor = FakeEditor(data)
    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit

    private class FakeEditor(private val data: MutableMap<String, Any?>) : SharedPreferences.Editor {
        private val pending = mutableMapOf<String, Any?>()
        private val removals = mutableSetOf<String>()
        private var clear = false

        override fun putString(key: String?, value: String?) = apply { if (key != null) pending[key] = value }
        override fun putStringSet(key: String?, values: MutableSet<String>?) = apply {
            if (key != null) pending[key] = values?.toSet()
        }
        override fun putInt(key: String?, value: Int) = apply { if (key != null) pending[key] = value }
        override fun putLong(key: String?, value: Long) = apply { if (key != null) pending[key] = value }
        override fun putFloat(key: String?, value: Float) = apply { if (key != null) pending[key] = value }
        override fun putBoolean(key: String?, value: Boolean) = apply { if (key != null) pending[key] = value }
        override fun remove(key: String?) = apply { if (key != null) removals.add(key) }
        override fun clear() = apply { clear = true }
        override fun commit(): Boolean {
            apply()
            return true
        }
        override fun apply() {
            if (clear) data.clear()
            removals.forEach { data.remove(it) }
            pending.forEach { (k, v) -> data[k] = v }
        }
    }
}
