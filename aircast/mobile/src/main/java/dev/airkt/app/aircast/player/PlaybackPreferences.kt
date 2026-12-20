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

package dev.airkt.app.aircast.player

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SavedPlayback(
    val episodeUri: String,
    val positionMs: Long,
    val playbackSpeed: Float = 1.0f,
)

@Immutable
data class EpisodeProgress(
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isPlayed: Boolean = false,
) {
    val progressFraction: Float
        get() = when {
            isPlayed -> 1f
            durationMs > 0L -> (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
            else -> 0f
        }

    val hasStarted: Boolean
        get() = !isPlayed && positionMs > 0L

    val remainingMs: Long
        get() = (durationMs - positionMs).coerceAtLeast(0L)
}

fun isEpisodeCompleted(positionMs: Long, durationMs: Long): Boolean {
    if (durationMs <= 0L) return false
    val fraction = positionMs.toFloat() / durationMs.toFloat()
    if (fraction >= COMPLETED_FRACTION_THRESHOLD) return true
    return durationMs >= MIN_TAIL_DURATION_MS && durationMs - positionMs <= COMPLETED_TAIL_MS
}

/**
 * Persists playback session state, per-episode resume progress, queue order,
 * skip-silence preference, per-podcast playback speed, and notification toggles.
 */
interface PlaybackStateStore {
    val episodeProgressFlow: StateFlow<Map<String, EpisodeProgress>>
    val skipSilenceFlow: StateFlow<Boolean>

    fun savePlayback(state: SavedPlayback)
    fun loadPlayback(): SavedPlayback?
    fun clearPlayback()

    fun saveEpisodeProgress(
        episodeUri: String,
        positionMs: Long,
        durationMs: Long,
        isPlayed: Boolean = isEpisodeCompleted(positionMs, durationMs),
    )

    fun getEpisodeProgress(episodeUri: String): EpisodeProgress?
    fun markEpisodePlayed(episodeUri: String, durationMs: Long, played: Boolean)

    fun saveQueue(episodeUris: List<String>)
    fun loadQueue(): List<String>
    fun clearQueue()

    fun isSkipSilenceEnabled(): Boolean
    fun setSkipSilenceEnabled(enabled: Boolean)

    fun savePodcastSpeed(podcastKey: String, speed: Float)
    fun loadPodcastSpeed(podcastKey: String): Float?
    fun saveDefaultSpeed(speed: Float)
    fun loadDefaultSpeed(): Float

    fun isPodcastNotificationsEnabled(podcastUri: String): Boolean
    fun setPodcastNotificationsEnabled(podcastUri: String, enabled: Boolean)
}

class SharedPreferencesPlaybackStateStore(
    private val prefs: SharedPreferences,
) : PlaybackStateStore {

    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE),
    )

    private val _episodeProgressFlow = MutableStateFlow(readAllProgress())
    override val episodeProgressFlow: StateFlow<Map<String, EpisodeProgress>> =
        _episodeProgressFlow.asStateFlow()

    private val _skipSilenceFlow = MutableStateFlow(prefs.getBoolean(KEY_SKIP_SILENCE, false))
    override val skipSilenceFlow: StateFlow<Boolean> = _skipSilenceFlow.asStateFlow()

    override fun savePlayback(state: SavedPlayback) {
        if (state.episodeUri.isBlank()) return
        prefs.edit()
            .putString(KEY_EPISODE_URI, state.episodeUri)
            .putLong(KEY_POSITION_MS, state.positionMs.coerceAtLeast(0L))
            .putFloat(KEY_PLAYBACK_SPEED, state.playbackSpeed.coerceIn(MIN_SPEED, MAX_SPEED))
            .apply()
    }

    override fun loadPlayback(): SavedPlayback? {
        val uri = prefs.getString(KEY_EPISODE_URI, null)?.takeIf { it.isNotBlank() } ?: return null
        val positionMs = prefs.getLong(KEY_POSITION_MS, 0L).coerceAtLeast(0L)
        val speed = prefs.getFloat(KEY_PLAYBACK_SPEED, 1.0f).coerceIn(MIN_SPEED, MAX_SPEED)
        return SavedPlayback(
            episodeUri = uri,
            positionMs = positionMs,
            playbackSpeed = speed,
        )
    }

    override fun clearPlayback() {
        prefs.edit()
            .remove(KEY_EPISODE_URI)
            .remove(KEY_POSITION_MS)
            .remove(KEY_PLAYBACK_SPEED)
            .apply()
    }

    override fun saveEpisodeProgress(
        episodeUri: String,
        positionMs: Long,
        durationMs: Long,
        isPlayed: Boolean,
    ) {
        val key = sanitizeKey(episodeUri) ?: return
        val safeDuration = durationMs.coerceAtLeast(0L)
        val safePosition = if (isPlayed) {
            safeDuration
        } else {
            positionMs.coerceAtLeast(0L).let { pos ->
                if (safeDuration > 0L) pos.coerceAtMost(safeDuration) else pos
            }
        }
        val entry = EpisodeProgress(
            positionMs = safePosition,
            durationMs = safeDuration,
            isPlayed = isPlayed,
        )
        val updated = LinkedHashMap(_episodeProgressFlow.value)
        updated.remove(key)
        updated[key] = entry
        while (updated.size > MAX_PROGRESS_ENTRIES) {
            val eldestKey = updated.entries.first().key
            updated.remove(eldestKey)
        }
        _episodeProgressFlow.value = updated
        writeAllProgress(updated)
    }

    override fun getEpisodeProgress(episodeUri: String): EpisodeProgress? {
        val key = sanitizeKey(episodeUri) ?: return null
        return _episodeProgressFlow.value[key]
    }

    override fun markEpisodePlayed(episodeUri: String, durationMs: Long, played: Boolean) {
        val existingDuration = getEpisodeProgress(episodeUri)?.durationMs ?: 0L
        val resolvedDuration = if (durationMs > 0L) durationMs else existingDuration
        saveEpisodeProgress(
            episodeUri = episodeUri,
            positionMs = if (played) resolvedDuration else 0L,
            durationMs = resolvedDuration,
            isPlayed = played,
        )
    }

    override fun saveQueue(episodeUris: List<String>) {
        val cleaned = episodeUris.mapNotNull { sanitizeKey(it) }.distinct()
        if (cleaned.isEmpty()) {
            clearQueue()
            return
        }
        prefs.edit().putString(KEY_QUEUE_URIS, cleaned.joinToString("\n")).apply()
    }

    override fun loadQueue(): List<String> {
        val raw = prefs.getString(KEY_QUEUE_URIS, null)?.takeIf { it.isNotBlank() } ?: return emptyList()
        return raw.split('\n').mapNotNull { sanitizeKey(it) }.distinct()
    }

    override fun clearQueue() {
        prefs.edit().remove(KEY_QUEUE_URIS).apply()
    }

    override fun isSkipSilenceEnabled(): Boolean = _skipSilenceFlow.value

    override fun setSkipSilenceEnabled(enabled: Boolean) {
        _skipSilenceFlow.value = enabled
        prefs.edit().putBoolean(KEY_SKIP_SILENCE, enabled).apply()
    }

    override fun savePodcastSpeed(podcastKey: String, speed: Float) {
        val key = sanitizeKey(podcastKey) ?: return
        val clamped = speed.coerceIn(MIN_SPEED, MAX_SPEED)
        val updated = LinkedHashMap(readAllPodcastSpeeds())
        updated.remove(key)
        updated[key] = clamped
        while (updated.size > MAX_PODCAST_SPEED_ENTRIES) {
            val eldestKey = updated.entries.first().key
            updated.remove(eldestKey)
        }
        val encoded = updated.entries.joinToString("\n") { "${it.key}\t${it.value}" }
        prefs.edit().putString(KEY_PODCAST_SPEED_MAP, encoded).apply()
    }

    override fun loadPodcastSpeed(podcastKey: String): Float? {
        val key = sanitizeKey(podcastKey) ?: return null
        return readAllPodcastSpeeds()[key]?.coerceIn(MIN_SPEED, MAX_SPEED)
    }

    override fun saveDefaultSpeed(speed: Float) {
        prefs.edit().putFloat(KEY_DEFAULT_SPEED, speed.coerceIn(MIN_SPEED, MAX_SPEED)).apply()
    }

    override fun loadDefaultSpeed(): Float =
        prefs.getFloat(KEY_DEFAULT_SPEED, 1.0f).coerceIn(MIN_SPEED, MAX_SPEED)

    override fun isPodcastNotificationsEnabled(podcastUri: String): Boolean {
        if (podcastUri.isBlank()) return false
        return prefs.getStringSet(KEY_NOTIFIED_PODCASTS, emptySet()).orEmpty().contains(podcastUri)
    }

    override fun setPodcastNotificationsEnabled(podcastUri: String, enabled: Boolean) {
        if (podcastUri.isBlank()) return
        val updated = prefs.getStringSet(KEY_NOTIFIED_PODCASTS, emptySet()).orEmpty().toMutableSet()
        if (enabled) updated.add(podcastUri) else updated.remove(podcastUri)
        prefs.edit().putStringSet(KEY_NOTIFIED_PODCASTS, updated).apply()
    }

    private fun readAllProgress(): Map<String, EpisodeProgress> {
        val raw = prefs.getString(KEY_EPISODE_PROGRESS_MAP, null)?.takeIf { it.isNotBlank() }
            ?: return emptyMap()
        val result = LinkedHashMap<String, EpisodeProgress>()
        raw.lineSequence().forEach { line ->
            val parts = line.split('\t')
            if (parts.size >= 4) {
                val uri = parts[0].takeIf { it.isNotBlank() } ?: return@forEach
                val pos = parts[1].toLongOrNull()?.coerceAtLeast(0L) ?: 0L
                val dur = parts[2].toLongOrNull()?.coerceAtLeast(0L) ?: 0L
                val played = parts[3] == "1"
                result[uri] = EpisodeProgress(positionMs = pos, durationMs = dur, isPlayed = played)
            }
        }
        return result
    }

    private fun writeAllProgress(map: Map<String, EpisodeProgress>) {
        val encoded = map.entries.joinToString("\n") { (uri, progress) ->
            "$uri\t${progress.positionMs}\t${progress.durationMs}\t${if (progress.isPlayed) 1 else 0}"
        }
        prefs.edit().putString(KEY_EPISODE_PROGRESS_MAP, encoded).apply()
    }

    private fun readAllPodcastSpeeds(): Map<String, Float> {
        val raw = prefs.getString(KEY_PODCAST_SPEED_MAP, null)?.takeIf { it.isNotBlank() }
            ?: return emptyMap()
        val result = LinkedHashMap<String, Float>()
        raw.lineSequence().forEach { line ->
            val parts = line.split('\t')
            if (parts.size >= 2) {
                val key = parts[0].takeIf { it.isNotBlank() } ?: return@forEach
                val speed = parts[1].toFloatOrNull()?.coerceIn(MIN_SPEED, MAX_SPEED) ?: return@forEach
                result[key] = speed
            }
        }
        return result
    }

    private fun sanitizeKey(raw: String): String? =
        raw.replace('\t', ' ').replace('\n', ' ').trim().takeIf { it.isNotBlank() }

    private companion object {
        const val PREFS_NAME = "aircast_playback_prefs"
        const val KEY_EPISODE_URI = "episode_uri"
        const val KEY_POSITION_MS = "position_ms"
        const val KEY_PLAYBACK_SPEED = "playback_speed"
        const val KEY_EPISODE_PROGRESS_MAP = "episode_progress_map"
        const val KEY_QUEUE_URIS = "queue_uris"
        const val KEY_SKIP_SILENCE = "skip_silence"
        const val KEY_DEFAULT_SPEED = "default_speed"
        const val KEY_PODCAST_SPEED_MAP = "podcast_speed_map"
        const val KEY_NOTIFIED_PODCASTS = "notified_podcasts"
        const val MIN_SPEED = 0.5f
        const val MAX_SPEED = 3.0f
        const val MAX_PROGRESS_ENTRIES = 500
        const val MAX_PODCAST_SPEED_ENTRIES = 200
    }
}

private const val COMPLETED_FRACTION_THRESHOLD = 0.95f
private const val MIN_TAIL_DURATION_MS = 60_000L
private const val COMPLETED_TAIL_MS = 10_000L
