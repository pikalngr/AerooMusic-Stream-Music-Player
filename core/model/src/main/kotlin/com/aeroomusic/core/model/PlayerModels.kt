package com.aeroomusic.core.model

enum class RepeatMode { OFF, ONE, ALL }

enum class QueueSource { USER_PICK, AUTO_QUEUE }

data class QueueEntry(
    val id: String,
    val track: Track,
    val source: QueueSource,
    val matchedGenre: String? = null,
    val matchScore: Float? = null,
)

data class QueueState(
    val nowPlaying: QueueEntry? = null,
    val upcoming: List<QueueEntry> = emptyList(),
    val anchorGenre: String? = null,
    val anchorSubGenres: List<String> = emptyList(),
    val anchorTrackTitle: String? = null,
    val stoppedReason: String? = null,
    val refillThreshold: Int = 3,
)

data class PlayerState(
    val current: Track? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffle: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val queueSize: Int = 0,
)

data class ProviderAccount(
    val provider: ProviderId,
    val isSignedIn: Boolean,
    val displayName: String? = null,
    val planLabel: String? = null,
)

data class SearchRecent(val query: String)
