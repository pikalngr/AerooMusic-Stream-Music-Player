package com.aeroomusic.domain.queue

import com.aeroomusic.core.model.PlayerState
import com.aeroomusic.core.model.ProviderException
import com.aeroomusic.core.model.QueueEntry
import com.aeroomusic.core.model.QueueSource
import com.aeroomusic.core.model.QueueState
import com.aeroomusic.core.model.RepeatMode
import com.aeroomusic.core.model.Track
import com.aeroomusic.domain.provider.MusicProvider
import com.aeroomusic.domain.provider.QueueStrategy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Persistent listening history (keys for the "last 50 played" rule, tracks for local library). */
interface PlaybackHistory {
    /** Newest first. */
    suspend fun recentTracks(limit: Int = 50): List<Track>
    suspend fun record(track: Track)
    suspend fun clear()
}

/**
 * Stateful auto-queue coordinator.
 * - Anchor is set only by [onUserPick] and never drifts when auto songs play.
 * - Mirrors the provider's upcoming tracks and refills when 3 or fewer remain.
 * - YouTube Music: appends the batch to the ExoPlayer playlist.
 * - Spotify: queues one track when the current one is about to end.
 */
class PlaybackQueueController(
    private val engine: AutoQueueEngine,
    private val history: PlaybackHistory,
    private val skipFeedback: SkipFeedbackStore = SkipFeedbackStore(),
    private val batchSize: Int = 8,
) {
    private val _queueState = MutableStateFlow(QueueState())
    val queueState: StateFlow<QueueState> = _queueState.asStateFlow()

    private var provider: MusicProvider? = null
    private var scope: CoroutineScope? = null
    private var stateJob: Job? = null
    private var tickJob: Job? = null
    private var workJob: Job? = null
    private val mutex = Mutex()

    private var autoQueueEnabled: Boolean = true
    private var anchor: Track? = null
    private var profile: GenreProfile? = null
    private var queueClearedByUser: Boolean = false
    private var refilling: Boolean = false

    private var lastCurrentId: String? = null
    private var lastTrack: Track? = null
    private var lastPositionMs: Long = 0L
    private var lastDurationMs: Long = 0L
    private var lastEnqueuedKey: String? = null

    private val sessionPlayedKeys = ArrayDeque<String>()
    private val sessionArtistHistory = ArrayDeque<String>()

    fun attach(newProvider: MusicProvider, scope: CoroutineScope, autoQueueEnabled: Boolean = true) {
        detachInternal()
        provider = newProvider
        this.scope = scope
        this.autoQueueEnabled = autoQueueEnabled
        stateJob = scope.launch {
            newProvider.playerState.collect { onPlayerState(it) }
        }
        tickJob = scope.launch {
            while (isActive) {
                delay(TICK_MS)
                onTick()
            }
        }
    }

    fun detach() {
        detachInternal()
    }

    fun setAutoQueueEnabled(enabled: Boolean) {
        autoQueueEnabled = enabled
        if (enabled && anchor != null && _queueState.value.upcoming.size <= _queueState.value.refillThreshold) {
            requestRefill()
        }
    }

    private fun detachInternal() {
        stateJob?.cancel(); stateJob = null
        tickJob?.cancel(); tickJob = null
        workJob?.cancel(); workJob = null
        provider = null
        scope = null
        anchor = null
        profile = null
        queueClearedByUser = false
        refilling = false
        lastCurrentId = null
        lastTrack = null
        lastPositionMs = 0L
        lastDurationMs = 0L
        lastEnqueuedKey = null
        sessionPlayedKeys.clear()
        sessionArtistHistory.clear()
        skipFeedback.clear()
        _queueState.value = QueueState()
    }

    /** User chose a song: this is the only place the genre anchor changes. */
    fun onUserPick(track: Track) {
        val s = scope ?: return
        val p = provider ?: return
        workJob?.cancel()
        workJob = s.launch {
            mutex.withLock {
                refilling = false
                queueClearedByUser = false
                anchor = track
                profile = null
                lastCurrentId = track.id
                lastTrack = track
                lastPositionMs = 0L
                lastDurationMs = track.durationMs
                lastEnqueuedKey = null
                recordPlayed(track)
                _queueState.value = QueueState(
                    nowPlaying = QueueEntry("user-${track.id}", track, QueueSource.USER_PICK),
                    anchorTrackTitle = track.title,
                )
                try {
                    p.play(track)
                } catch (e: ProviderException) {
                    _queueState.update { it.copy(stoppedReason = e.error.userMessage) }
                    return@withLock
                } catch (e: Exception) {
                    _queueState.update { it.copy(stoppedReason = e.message ?: "Could not start playback.") }
                    return@withLock
                }
                val built = runCatching { engine.buildProfile(track) }.getOrNull()
                profile = built
                _queueState.update {
                    it.copy(
                        anchorGenre = built?.mainGenre ?: "Auto mix",
                        anchorSubGenres = built?.subGenres ?: emptyList(),
                    )
                }
                if (!autoQueueEnabled) return@withLock
                val played = playedKeysForEngine()
                val window = artistWindowForEngine(_queueState.value)
                val skip = skipFeedback.snapshot()
                val genreBatch = if (built != null) {
                    runCatching {
                        engine.generate(
                            anchor = track,
                            profile = built,
                            provider = p,
                            batchSize = batchSize,
                            playedKeys = played,
                            existingKeys = emptySet(),
                            recentArtistWindow = window,
                            skipFeedback = skip,
                        )
                    }.getOrNull()
                } else {
                    null
                }
                // Genre lock first; if Last.fm has no key/tags (or no matching songs), fall
                // back to the provider's own radio so the queue keeps playing.
                val batch = if (genreBatch != null && genreBatch.entries.isNotEmpty()) {
                    genreBatch
                } else {
                    runCatching {
                        engine.generateFromRadio(
                            anchor = track,
                            provider = p,
                            batchSize = batchSize,
                            playedKeys = played,
                            existingKeys = emptySet(),
                            recentArtistWindow = window,
                            skipFeedback = skip,
                        )
                    }.getOrNull()
                }
                if (batch == null || batch.entries.isEmpty()) {
                    val reason = batch?.stoppedReason
                        ?: genreBatch?.stoppedReason
                        ?: "The auto queue could not find more songs right now."
                    _queueState.update { it.copy(stoppedReason = reason) }
                    return@withLock
                }
                _queueState.update { it.copy(upcoming = batch.entries, stoppedReason = null) }
                if (p.queueStrategy == QueueStrategy.APPEND_PLAYLIST) {
                    runCatching { p.appendQueue(batch.entries.map { it.track }) }
                }
            }
        }
    }

    /** Plays a whole album/playlist: first track now, the rest as the user queue. */
    fun playAll(tracks: List<Track>, shuffle: Boolean = false) {
        if (tracks.isEmpty()) return
        val s = scope ?: return
        val p = provider ?: return
        val ordered = if (shuffle) tracks.shuffled() else tracks
        val first = ordered.first()
        val rest = ordered.drop(1).mapIndexed { index, track ->
            QueueEntry("queue-$index-${track.id}", track, QueueSource.USER_PICK)
        }
        workJob?.cancel()
        workJob = s.launch {
            mutex.withLock {
                refilling = false
                queueClearedByUser = false
                anchor = first
                profile = null
                lastCurrentId = first.id
                lastTrack = first
                lastPositionMs = 0L
                lastDurationMs = first.durationMs
                lastEnqueuedKey = null
                recordPlayed(first)
                _queueState.value = QueueState(
                    nowPlaying = QueueEntry("user-${first.id}", first, QueueSource.USER_PICK),
                    upcoming = rest,
                    anchorTrackTitle = first.title,
                )
                try {
                    p.playAll(ordered)
                } catch (e: ProviderException) {
                    _queueState.update { it.copy(stoppedReason = e.error.userMessage) }
                    return@withLock
                } catch (e: Exception) {
                    _queueState.update { it.copy(stoppedReason = e.message ?: "Could not start playback.") }
                    return@withLock
                }
                val built = runCatching { engine.buildProfile(first) }.getOrNull()
                profile = built
                _queueState.update {
                    it.copy(
                        anchorGenre = built?.mainGenre ?: "Auto mix",
                        anchorSubGenres = built?.subGenres ?: emptyList(),
                    )
                }
                if (autoQueueEnabled && rest.size <= _queueState.value.refillThreshold) {
                    // Release the mutex path by scheduling the normal refill on the next tick.
                }
            }
        }
    }

    fun removeUpcoming(entryId: String) {
        val p = provider ?: return
        val s = scope ?: return
        val current = _queueState.value.upcoming
        if (current.none { it.id == entryId }) return
        val updated = current.filterNot { it.id == entryId }
        _queueState.update { it.copy(upcoming = updated) }
        s.launch {
            mutex.withLock {
                runCatching { p.clearUpcoming() }
                if (updated.isNotEmpty() && p.queueStrategy == QueueStrategy.APPEND_PLAYLIST) {
                    runCatching { p.appendQueue(updated.map { it.track }) }
                }
            }
        }
    }

    fun playNext(entryId: String) {
        val p = provider ?: return
        val s = scope ?: return
        val current = _queueState.value.upcoming
        val index = current.indexOfFirst { it.id == entryId }
        if (index < 0) return
        if (index == 0) return
        val updated = listOf(current[index]) + current.filterIndexed { i, _ -> i != index }
        _queueState.update { it.copy(upcoming = updated) }
        s.launch {
            mutex.withLock {
                runCatching { p.clearUpcoming() }
                if (p.queueStrategy == QueueStrategy.APPEND_PLAYLIST) {
                    runCatching { p.appendQueue(updated.map { it.track }) }
                } else {
                    runCatching { p.enqueueNext(updated.first().track) }
                }
            }
        }
    }

    fun moveUpcoming(entryId: String, delta: Int) {
        val p = provider ?: return
        val s = scope ?: return
        val current = _queueState.value.upcoming
        val index = current.indexOfFirst { it.id == entryId }
        val target = index + delta
        if (index < 0 || target !in current.indices) return
        val updated = current.toMutableList().apply {
            add(target, removeAt(index))
        }
        _queueState.update { it.copy(upcoming = updated) }
        s.launch {
            mutex.withLock {
                runCatching { p.clearUpcoming() }
                if (p.queueStrategy == QueueStrategy.APPEND_PLAYLIST) {
                    runCatching { p.appendQueue(updated.map { it.track }) }
                }
            }
        }
    }

    /** User action: play this track right after the current one. */
    fun enqueueNextTrack(track: Track) {
        val p = provider ?: return
        val s = scope ?: return
        val entry = QueueEntry("next-${System.nanoTime()}-${track.id}", track, QueueSource.USER_PICK)
        _queueState.update { it.copy(upcoming = listOf(entry) + it.upcoming) }
        s.launch {
            mutex.withLock { runCatching { p.enqueueNext(track) } }
        }
    }

    /** User action: add this track to the end of the user queue. */
    fun addToQueueTrack(track: Track) {
        val p = provider ?: return
        val s = scope ?: return
        val entry = QueueEntry("add-${System.nanoTime()}-${track.id}", track, QueueSource.USER_PICK)
        _queueState.update { it.copy(upcoming = it.upcoming + entry) }
        s.launch {
            mutex.withLock {
                if (p.queueStrategy == QueueStrategy.APPEND_PLAYLIST) {
                    runCatching { p.appendQueue(listOf(track)) }
                } else {
                    runCatching { p.enqueueNext(track) }
                }
            }
        }
    }

    fun clearQueue() {
        val p = provider ?: return
        val s = scope
        workJob?.cancel()
        queueClearedByUser = true
        _queueState.update { it.copy(upcoming = emptyList(), stoppedReason = null) }
        if (s != null) s.launch { runCatching { p.clearUpcoming() } }
    }

    fun togglePlayPause() {
        val p = provider ?: return
        val s = scope ?: return
        s.launch {
            runCatching {
                if (p.playerState.value.isPlaying) p.pause() else p.resume()
            }
        }
    }

    fun pause() {
        val p = provider ?: return
        val s = scope ?: return
        s.launch { runCatching { p.pause() } }
    }

    fun resume() {
        val p = provider ?: return
        val s = scope ?: return
        s.launch { runCatching { p.resume() } }
    }

    fun seekTo(positionMs: Long) {
        val p = provider ?: return
        val s = scope ?: return
        s.launch { runCatching { p.seekTo(positionMs.coerceAtLeast(0L)) } }
    }

    fun next() {
        val p = provider ?: return
        val s = scope ?: return
        val nextEntry = _queueState.value.upcoming.firstOrNull()
        s.launch {
            runCatching {
                if (p.queueStrategy == QueueStrategy.ENQUEUE_BEFORE_END && nextEntry != null) {
                    val key = TitleNormalizer.key(nextEntry.track.title, nextEntry.track.artist)
                    if (lastEnqueuedKey == key) p.next() else p.play(nextEntry.track)
                } else {
                    p.next()
                }
            }
        }
    }

    fun previous() {
        val p = provider ?: return
        val s = scope ?: return
        s.launch { runCatching { p.previous() } }
    }

    fun setShuffle(enabled: Boolean) {
        val p = provider ?: return
        val s = scope ?: return
        s.launch { runCatching { p.setShuffle(enabled) } }
    }

    fun setRepeat(mode: RepeatMode) {
        val p = provider ?: return
        val s = scope ?: return
        s.launch { runCatching { p.setRepeat(mode) } }
    }

    fun stopPlayback() {
        val p = provider ?: return
        val s = scope ?: return
        s.launch { runCatching { p.stop() } }
    }

    private suspend fun onPlayerState(state: PlayerState) {
        val cur = state.current
        if (cur != null && cur.id != lastCurrentId) {
            val previous = lastTrack
            val wasSkip = previous != null && lastCurrentId != null &&
                lastPositionMs < SkipFeedbackStore.SKIP_THRESHOLD_MS &&
                (lastDurationMs <= 0L || lastPositionMs < lastDurationMs - 3_000L)
            if (wasSkip && previous != null) {
                skipFeedback.recordSkip(previous.artist)
            }
            lastCurrentId = cur.id
            lastTrack = cur
            lastEnqueuedKey = null
            lastPositionMs = state.positionMs
            lastDurationMs = if (state.durationMs > 0) state.durationMs else cur.durationMs
            recordPlayed(cur)
            val q = _queueState.value
            val idx = q.upcoming.indexOfFirst { it.track.id == cur.id }
            val newUpcoming = if (idx >= 0) q.upcoming.drop(idx + 1) else q.upcoming
            val nowEntry = when {
                idx >= 0 -> q.upcoming[idx]
                q.nowPlaying?.track?.id == cur.id -> q.nowPlaying!!
                anchor?.id == cur.id -> QueueEntry("user-${cur.id}", cur, QueueSource.USER_PICK)
                else -> QueueEntry("now-${cur.id}", cur, QueueSource.AUTO_QUEUE)
            }
            _queueState.value = q.copy(nowPlaying = nowEntry, upcoming = newUpcoming)
            if (newUpcoming.size <= q.refillThreshold) requestRefill()
            return
        }
        if (cur == null && lastCurrentId != null) {
            lastCurrentId = null
            lastTrack = null
            lastPositionMs = 0L
            lastDurationMs = 0L
            lastEnqueuedKey = null
            _queueState.update { it.copy(nowPlaying = null) }
            return
        }
        if (cur != null) {
            lastPositionMs = state.positionMs
            if (state.durationMs > 0) lastDurationMs = state.durationMs
        }
    }

    private suspend fun recordPlayed(track: Track) {
        val key = TitleNormalizer.key(track.title, track.artist)
        if (sessionPlayedKeys.lastOrNull() != key) {
            sessionPlayedKeys.addLast(key)
            while (sessionPlayedKeys.size > HISTORY_LIMIT) sessionPlayedKeys.removeFirst()
        }
        sessionArtistHistory.addLast(TitleNormalizer.artistKey(track.artist))
        while (sessionArtistHistory.size > 50) sessionArtistHistory.removeFirst()
        runCatching { history.record(track) }
    }

    private suspend fun playedKeysForEngine(): Set<String> {
        val fromDisk = runCatching { history.recentTracks(HISTORY_LIMIT).map { TitleNormalizer.key(it.title, it.artist) } }
            .getOrDefault(emptyList())
        return (fromDisk + sessionPlayedKeys).toSet()
    }

    private fun artistWindowForEngine(state: QueueState): List<String> =
        sessionArtistHistory.toList() + state.upcoming.map { TitleNormalizer.artistKey(it.track.artist) }

    private fun requestRefill() {
        val s = scope ?: return
        val p = provider ?: return
        if (!autoQueueEnabled || queueClearedByUser) return
        if (anchor == null) return
        if (refilling || workJob?.isActive == true) return
        val q = _queueState.value
        if (q.upcoming.size > q.refillThreshold || q.stoppedReason != null) return
        refilling = true
        workJob = s.launch {
            try {
                mutex.withLock {
                    val qNow = _queueState.value
                    val prof = profile
                    val anchorTrack = anchor ?: return@withLock
                    if (qNow.upcoming.size > qNow.refillThreshold || qNow.stoppedReason != null || queueClearedByUser) return@withLock
                    val played = playedKeysForEngine()
                    val existing = qNow.upcoming.map { TitleNormalizer.key(it.track.title, it.track.artist) }.toSet()
                    val window = artistWindowForEngine(qNow)
                    val skip = skipFeedback.snapshot()
                    val genreBatch = if (prof != null) {
                        runCatching {
                            engine.generate(
                                anchor = anchorTrack,
                                profile = prof,
                                provider = p,
                                batchSize = batchSize,
                                playedKeys = played,
                                existingKeys = existing,
                                recentArtistWindow = window,
                                skipFeedback = skip,
                            )
                        }.getOrNull()
                    } else {
                        null
                    }
                    val batch = if (genreBatch != null && genreBatch.entries.isNotEmpty()) {
                        genreBatch
                    } else {
                        runCatching {
                            engine.generateFromRadio(
                                anchor = anchorTrack,
                                provider = p,
                                batchSize = batchSize,
                                playedKeys = played,
                                existingKeys = existing,
                                recentArtistWindow = window,
                                skipFeedback = skip,
                            )
                        }.getOrNull()
                    }
                    if (batch == null || batch.entries.isEmpty()) {
                        val reason = batch?.stoppedReason
                            ?: genreBatch?.stoppedReason
                            ?: "No more songs are available for this queue right now."
                        _queueState.update { it.copy(stoppedReason = reason) }
                    } else {
                        _queueState.update { it.copy(upcoming = it.upcoming + batch.entries, stoppedReason = null) }
                        if (p.queueStrategy == QueueStrategy.APPEND_PLAYLIST) {
                            runCatching { p.appendQueue(batch.entries.map { it.track }) }
                        }
                    }
                }
            } finally {
                refilling = false
            }
        }
    }

    private fun onTick() {
        val p = provider ?: return
        val s = scope ?: return
        val state = p.playerState.value
        val q = _queueState.value
        val cur = state.current ?: return
        val duration = if (state.durationMs > 0) state.durationMs else cur.durationMs
        if (p.queueStrategy == QueueStrategy.ENQUEUE_BEFORE_END) {
            val nextEntry = q.upcoming.firstOrNull()
            val remaining = duration - state.positionMs
            if (nextEntry != null && state.isPlaying && duration > 0 && remaining in 1_000..ENQUEUE_WINDOW_MS) {
                val key = TitleNormalizer.key(nextEntry.track.title, nextEntry.track.artist)
                if (lastEnqueuedKey != key) {
                    lastEnqueuedKey = key
                    s.launch { runCatching { p.enqueueNext(nextEntry.track) } }
                }
            }
        }
        if (q.upcoming.size <= q.refillThreshold && q.stoppedReason == null && anchor != null && autoQueueEnabled && !queueClearedByUser) {
            requestRefill()
        }
    }

    private companion object {
        const val TICK_MS = 1_000L
        const val ENQUEUE_WINDOW_MS = 15_000L
        const val HISTORY_LIMIT = 50
    }
}
