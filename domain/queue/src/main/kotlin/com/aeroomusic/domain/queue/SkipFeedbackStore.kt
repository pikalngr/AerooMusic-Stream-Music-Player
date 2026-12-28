package com.aeroomusic.domain.queue

import com.aeroomusic.core.model.Track

/**
 * In-session skip feedback: skipping a track before 30 seconds lowers that artist's
 * candidate score for the rest of the session. Cleared when the provider changes.
 */
class SkipFeedbackStore(
    private val skipThresholdMs: Long = SKIP_THRESHOLD_MS,
    private val step: Float = 0.25f,
    private val maxPenalty: Float = 0.6f,
) {
    private val penalties = mutableMapOf<String, Float>()

    @Synchronized
    fun recordSkip(artist: String) {
        val key = TitleNormalizer.artistKey(artist)
        if (key.isEmpty()) return
        penalties[key] = ((penalties[key] ?: 0f) + step).coerceAtMost(maxPenalty)
    }

    @Synchronized
    fun penalty(artist: String): Float = penalties[TitleNormalizer.artistKey(artist)] ?: 0f

    /**
     * Decides whether leaving [previousTrack] at [previousPositionMs] counts as a skip.
     * Reaching the natural end of a track is not a skip.
     */
    @Synchronized
    fun onTrackChange(previousTrack: Track?, previousPositionMs: Long, previousDurationMs: Long = previousTrack?.durationMs ?: 0L) {
        if (previousTrack == null) return
        if (previousPositionMs < 0) return
        if (previousPositionMs >= skipThresholdMs) return
        if (previousDurationMs > 0 && previousPositionMs >= previousDurationMs - END_MARGIN_MS) return
        recordSkip(previousTrack.artist)
    }

    @Synchronized
    fun clear() {
        penalties.clear()
    }

    @Synchronized
    fun snapshot(): Map<String, Float> = penalties.toMap()

    companion object {
        const val SKIP_THRESHOLD_MS = 30_000L
        private const val END_MARGIN_MS = 3_000L
    }
}
