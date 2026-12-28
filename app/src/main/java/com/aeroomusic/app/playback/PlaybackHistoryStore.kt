package com.aeroomusic.app.playback

import com.aeroomusic.core.datastore.SettingsRepository
import com.aeroomusic.core.model.Track
import com.aeroomusic.domain.queue.PlaybackHistory
import com.aeroomusic.domain.queue.TitleNormalizer
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Listening history persisted in DataStore. Newest first, capped at 60 entries so the
 * "no repeat of the last 50" rule always has enough keys to work with.
 */
@Singleton
class PlaybackHistoryStore @Inject constructor(
    private val settings: SettingsRepository,
) : PlaybackHistory {

    override suspend fun recentTracks(limit: Int): List<Track> {
        val json = settings.settings.first().recentTracksJson
        return SettingsRepository.decodeTracks(json).take(limit)
    }

    override suspend fun record(track: Track) {
        val current = recentTracks(MAX_STORED)
        val key = TitleNormalizer.key(track.title, track.artist)
        val updated = listOf(track) + current.filterNot { TitleNormalizer.key(it.title, it.artist) == key }
        settings.setRecentTracks(updated.take(MAX_STORED))
    }

    override suspend fun clear() {
        settings.clearRecentTracks()
    }

    private companion object {
        const val MAX_STORED = 60
    }
}
