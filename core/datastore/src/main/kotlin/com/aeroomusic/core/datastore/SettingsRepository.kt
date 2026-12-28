package com.aeroomusic.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.Track
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

private val Context.aeroDataStore: DataStore<Preferences> by preferencesDataStore(name = "aeroomusic_settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val onboardingDone = booleanPreferencesKey("onboarding_done")
        val provider = stringPreferencesKey("provider")
        val dynamicCoverColors = booleanPreferencesKey("dynamic_cover_colors")
        val autoQueueEnabled = booleanPreferencesKey("auto_queue_enabled")
        val playbackSpeed = floatPreferencesKey("playback_speed")
        val skipSilence = booleanPreferencesKey("skip_silence")
        val equalizerPreset = stringPreferencesKey("equalizer_preset")
        val audioQuality = stringPreferencesKey("audio_quality")
        val animationsEnabled = booleanPreferencesKey("animations_enabled")
        val profileName = stringPreferencesKey("profile_name")
        val profileAvatarPath = stringPreferencesKey("profile_avatar_path")
        val recentSearches = stringPreferencesKey("recent_searches")
        val visitorData = stringPreferencesKey("visitor_data")
        val recentTracksJson = stringPreferencesKey("recent_tracks_json")
        val likedTracksJson = stringPreferencesKey("liked_tracks_json")
        val sleepTimerEndAtMs = androidx.datastore.preferences.core.longPreferencesKey("sleep_timer_end_at_ms")
    }

    val settings: Flow<AppSettings> = context.aeroDataStore.data.map { prefs ->
        AppSettings(
            onboardingDone = prefs[Keys.onboardingDone] ?: false,
            provider = prefs[Keys.provider]?.let { runCatching { ProviderId.valueOf(it) }.getOrNull() } ?: ProviderId.YOUTUBE_MUSIC,
            dynamicCoverColors = prefs[Keys.dynamicCoverColors] ?: true,
            autoQueueEnabled = prefs[Keys.autoQueueEnabled] ?: true,
            playbackSpeed = prefs[Keys.playbackSpeed] ?: 1.0f,
            skipSilence = prefs[Keys.skipSilence] ?: false,
            equalizerPreset = prefs[Keys.equalizerPreset] ?: "off",
            audioQuality = prefs[Keys.audioQuality] ?: "high",
            animationsEnabled = prefs[Keys.animationsEnabled] ?: true,
            profileName = prefs[Keys.profileName] ?: "",
            profileAvatarPath = prefs[Keys.profileAvatarPath]?.takeIf { it.isNotBlank() },
            recentSearches = prefs[Keys.recentSearches]?.split('\n')?.filter { it.isNotBlank() } ?: emptyList(),
            visitorData = prefs[Keys.visitorData]?.takeIf { it.isNotBlank() },
            recentTracksJson = prefs[Keys.recentTracksJson]?.takeIf { it.isNotBlank() },
            likedTracksJson = prefs[Keys.likedTracksJson]?.takeIf { it.isNotBlank() },
            likedTracks = decodeTracks(prefs[Keys.likedTracksJson]),
            sleepTimerEndAtMs = prefs[Keys.sleepTimerEndAtMs]?.takeIf { it > 0L },
        )
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.aeroDataStore.edit { it[Keys.onboardingDone] = done }
    }

    suspend fun setProvider(provider: ProviderId) {
        context.aeroDataStore.edit { it[Keys.provider] = provider.name }
    }

    suspend fun setDynamicCoverColors(enabled: Boolean) {
        context.aeroDataStore.edit { it[Keys.dynamicCoverColors] = enabled }
    }

    suspend fun setAutoQueueEnabled(enabled: Boolean) {
        context.aeroDataStore.edit { it[Keys.autoQueueEnabled] = enabled }
    }

    suspend fun setPlaybackSpeed(speed: Float) {
        context.aeroDataStore.edit { it[Keys.playbackSpeed] = speed }
    }

    suspend fun setSkipSilence(enabled: Boolean) {
        context.aeroDataStore.edit { it[Keys.skipSilence] = enabled }
    }

    suspend fun setEqualizerPreset(preset: String) {
        context.aeroDataStore.edit { it[Keys.equalizerPreset] = preset }
    }

    suspend fun setAudioQuality(quality: String) {
        context.aeroDataStore.edit { it[Keys.audioQuality] = quality }
    }

    suspend fun setAnimationsEnabled(enabled: Boolean) {
        context.aeroDataStore.edit { it[Keys.animationsEnabled] = enabled }
    }

    suspend fun setProfileName(name: String) {
        context.aeroDataStore.edit { it[Keys.profileName] = name }
    }

    suspend fun setProfileAvatarPath(path: String?) {
        context.aeroDataStore.edit {
            if (path == null) it.remove(Keys.profileAvatarPath) else it[Keys.profileAvatarPath] = path
        }
    }

    suspend fun addRecentSearch(query: String) {
        val cleaned = query.trim()
        if (cleaned.isEmpty()) return
        context.aeroDataStore.edit { prefs ->
            val current = prefs[Keys.recentSearches]?.split('\n')?.filter { it.isNotBlank() } ?: emptyList()
            val updated = (listOf(cleaned) + current.filterNot { it.equals(cleaned, ignoreCase = true) }).take(10)
            prefs[Keys.recentSearches] = updated.joinToString("\n")
        }
    }

    suspend fun clearRecentSearches() {
        context.aeroDataStore.edit { it.remove(Keys.recentSearches) }
    }

    suspend fun setVisitorData(visitorData: String) {
        context.aeroDataStore.edit { it[Keys.visitorData] = visitorData }
    }

    suspend fun setRecentTracks(tracks: List<Track>) {
        val json = encodeTracks(tracks)
        context.aeroDataStore.edit { it[Keys.recentTracksJson] = json }
    }

    suspend fun setLikedTracks(tracks: List<Track>) {
        val json = encodeTracks(tracks)
        context.aeroDataStore.edit { it[Keys.likedTracksJson] = json }
    }

    suspend fun setSleepTimerEndAt(epochMs: Long?) {
        context.aeroDataStore.edit {
            if (epochMs == null) it.remove(Keys.sleepTimerEndAtMs) else it[Keys.sleepTimerEndAtMs] = epochMs
        }
    }

    suspend fun clearRecentTracks() {
        context.aeroDataStore.edit { it.remove(Keys.recentTracksJson) }
    }

    companion object {
        fun encodeTracks(tracks: List<Track>): String {
            val array = JSONArray()
            tracks.forEach { t ->
                array.put(
                    JSONObject()
                        .put("id", t.id)
                        .put("provider", t.provider.name)
                        .put("title", t.title)
                        .put("artist", t.artist)
                        .put("artistId", t.artistId ?: JSONObject.NULL)
                        .put("album", t.album ?: JSONObject.NULL)
                        .put("albumId", t.albumId ?: JSONObject.NULL)
                        .put("durationMs", t.durationMs)
                        .put("coverUrl", t.coverUrl ?: JSONObject.NULL)
                        .put("explicit", t.explicit),
                )
            }
            return array.toString()
        }

        fun decodeTracks(json: String?): List<Track> {
            if (json.isNullOrBlank()) return emptyList()
            return runCatching {
                val array = JSONArray(json)
                buildList {
                    for (i in 0 until array.length()) {
                        val o = array.getJSONObject(i)
                        add(
                            Track(
                                id = o.getString("id"),
                                provider = ProviderId.entries.firstOrNull { it.name == o.optString("provider") }
                                    ?: ProviderId.YOUTUBE_MUSIC,
                                title = o.getString("title"),
                                artist = o.getString("artist"),
                                artistId = o.optString("artistId").takeIf { it.isNotBlank() && !o.isNull("artistId") },
                                album = o.optString("album").takeIf { it.isNotBlank() && !o.isNull("album") },
                                albumId = o.optString("albumId").takeIf { it.isNotBlank() && !o.isNull("albumId") },
                                durationMs = o.optLong("durationMs"),
                                coverUrl = o.optString("coverUrl").takeIf { it.isNotBlank() && !o.isNull("coverUrl") },
                                explicit = o.optBoolean("explicit"),
                            ),
                        )
                    }
                }
            }.getOrDefault(emptyList())
        }
    }
}
