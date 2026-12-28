package com.aeroomusic.domain.provider

import com.aeroomusic.core.model.DetailKind
import com.aeroomusic.core.model.HomeFeed
import com.aeroomusic.core.model.LibraryContent
import com.aeroomusic.core.model.MediaDetail
import com.aeroomusic.core.model.PlayerState
import com.aeroomusic.core.model.ProviderAccount
import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.RepeatMode
import com.aeroomusic.core.model.SearchFilter
import com.aeroomusic.core.model.SearchResults
import com.aeroomusic.core.model.Track
import kotlinx.coroutines.flow.StateFlow

/** How a provider wants the auto queue to be pushed into its player. */
enum class QueueStrategy {
    /** ExoPlayer-style playlist: append upcoming items as soon as they are generated. */
    APPEND_PLAYLIST,

    /** Spotify App Remote: queue one track shortly before the current one ends. */
    ENQUEUE_BEFORE_END,
}

/**
 * Provider-neutral music source. UI and queue logic only ever talk to this.
 * Every suspend method throws [com.aeroomusic.core.model.ProviderException] on failure.
 */
interface MusicProvider {
    val id: ProviderId
    val queueStrategy: QueueStrategy
    val playerState: StateFlow<PlayerState>

    suspend fun account(): ProviderAccount
    suspend fun signIn(): ProviderAccount
    suspend fun signOut()

    suspend fun home(): HomeFeed
    suspend fun search(query: String, filter: SearchFilter): SearchResults
    suspend fun library(): LibraryContent
    suspend fun detail(kind: DetailKind, id: String): MediaDetail

    /** Candidate tracks suggested by the provider itself (YouTube Music radio). Empty for Spotify. */
    suspend fun radio(track: Track): List<Track>

    suspend fun play(track: Track)

    /** Plays the first track and replaces the upcoming queue with the rest, in order. */
    suspend fun playAll(tracks: List<Track>) {
        if (tracks.isNotEmpty()) play(tracks.first())
    }

    suspend fun pause()
    suspend fun resume()
    suspend fun seekTo(positionMs: Long)
    suspend fun next()
    suspend fun previous()
    suspend fun appendQueue(tracks: List<Track>)
    suspend fun enqueueNext(track: Track)
    suspend fun removeQueueItem(index: Int) {}
    suspend fun moveQueueItem(from: Int, to: Int) {}
    suspend fun clearUpcoming()
    suspend fun stop()
    suspend fun setShuffle(enabled: Boolean)
    suspend fun setRepeat(mode: RepeatMode)

    /** Playback tweaks; providers that don't own an audio pipeline ignore these. */
    suspend fun setPlaybackSpeed(speed: Float) {}
    suspend fun setSkipSilence(enabled: Boolean) {}
    suspend fun setEqualizerPreset(preset: String) {}
}
