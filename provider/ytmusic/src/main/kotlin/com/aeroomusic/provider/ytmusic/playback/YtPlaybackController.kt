package com.aeroomusic.provider.ytmusic.playback

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionToken
import com.aeroomusic.core.model.PlayerState
import com.aeroomusic.core.model.ProviderError
import com.aeroomusic.core.model.ProviderException
import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.RepeatMode
import com.aeroomusic.core.model.Track
import com.aeroomusic.provider.ytmusic.NewPipeStreamResolver
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Single bridge between Aeroomusic and [YtPlaybackService].
 * Uses a MediaController so the Media3 session notification and the in-app UI
 * observe and drive the exact same ExoPlayer instance.
 */
@Singleton
class YtPlaybackController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val resolver: NewPipeStreamResolver,
    private val downloads: com.aeroomusic.provider.ytmusic.download.DownloadStore,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val _state = MutableStateFlow(PlayerState())
    val state: StateFlow<PlayerState> = _state.asStateFlow()

    private val knownTracks = ConcurrentHashMap<String, Track>()
    private var controller: MediaController? = null
    private var connecting: kotlinx.coroutines.Deferred<MediaController>? = null
    private var appendJob: Job? = null
    private var tickerJob: Job? = null

    // Desired audio tweaks. Cached here so startup or settings changes never
    // bind the playback service before a track is actually played.
    @Volatile private var desiredSpeed: Float = 1f
    @Volatile private var desiredSkipSilence: Boolean = false
    @Volatile private var desiredEqualizer: String = "off"

    // Optimistic play request bookkeeping: latest tap wins, and refresh()
    // does not flash the previous ExoPlayer track while the stream resolves.
    private var playGeneration = 0L
    @Volatile private var resolvingPlay = false

    private suspend fun ensureController(): MediaController {
        controller?.let { if (it.isConnected) return it }
        connecting?.let { return it.await() }
        val deferred = scope.async {
            val token = SessionToken(context, ComponentName(context, YtPlaybackService::class.java))
            val future = MediaController.Builder(context, token).buildAsync()
            val mainExecutor = java.util.concurrent.Executor { r -> mainHandler.post(r) }
            suspendCancellableCoroutine<MediaController> { cont ->
                future.addListener(
                    {
                        try {
                            val c = future.get()
                            controller = c
                            attachListener(c)
                            startTicker()
                            flushTweaks(c)
                            if (cont.isActive) cont.resume(c)
                        } catch (e: Exception) {
                            if (cont.isActive) {
                                cont.resumeWithException(ProviderException(ProviderError.Unavailable, e.cause ?: e))
                            }
                        }
                    },
                    mainExecutor,
                )
                cont.invokeOnCancellation { runCatching { MediaController.releaseFuture(future) } }
            }
        }
        connecting = deferred
        return try {
            deferred.await()
        } finally {
            connecting = null
        }
    }

    private fun attachListener(c: MediaController) {
        c.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) = refresh()
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) flushTweaks(c)
                refresh()
            }
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) = refresh()
            override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) = refresh()
            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) = refresh()
            override fun onRepeatModeChanged(repeatMode: Int) = refresh()
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) = refresh()
        })
    }

    private fun startTicker() {
        if (tickerJob?.isActive == true) return
        tickerJob = scope.launch {
            while (isActive) {
                delay(500)
                val c = controller
                if (c != null && c.isConnected) refresh()
            }
        }
    }

    private fun refresh() {
        if (resolvingPlay) return
        val c = controller ?: return
        val item = c.currentMediaItem
        val mediaId = item?.mediaId
        val idle = c.playbackState == Player.STATE_IDLE
        val track = when {
            mediaId.isNullOrBlank() || idle -> null
            else -> knownTracks[mediaId] ?: item?.let { mediaItemToTrack(it) }
        }
        val duration = c.duration.takeIf { it > 0L && it != C.TIME_UNSET } ?: track?.durationMs ?: 0L
        _state.value = PlayerState(
            current = track,
            isPlaying = c.isPlaying,
            isBuffering = c.playbackState == Player.STATE_BUFFERING,
            positionMs = c.currentPosition.coerceAtLeast(0L),
            durationMs = duration,
            shuffle = c.shuffleModeEnabled,
            repeatMode = when (c.repeatMode) {
                Player.REPEAT_MODE_ONE -> RepeatMode.ONE
                Player.REPEAT_MODE_ALL -> RepeatMode.ALL
                else -> RepeatMode.OFF
            },
            queueSize = c.mediaItemCount.coerceAtLeast(0),
        )
    }

    private fun mediaItemToTrack(item: MediaItem): Track {
        val meta = item.mediaMetadata
        return Track(
            id = item.mediaId,
            provider = ProviderId.YOUTUBE_MUSIC,
            title = meta.title?.toString().orEmpty(),
            artist = meta.artist?.toString().orEmpty(),
            album = meta.albumTitle?.toString(),
            durationMs = 0L,
            coverUrl = meta.artworkUri?.toString(),
        )
    }

    private suspend fun resolveItem(track: Track): MediaItem {
        knownTracks[track.id] = track
        val metadata = MediaMetadata.Builder()
            .setTitle(track.title)
            .setArtist(track.artist)
            .setAlbumTitle(track.album)
            .apply { track.coverUrl?.let { setArtworkUri(Uri.parse(it)) } }
            .build()
        val local = downloads.localFile(track.id)
        if (local != null) {
            return MediaItem.Builder()
                .setMediaId(track.id)
                .setUri(Uri.fromFile(local))
                .setMediaMetadata(metadata)
                .apply { downloads.mimeType(track.id)?.let { setMimeType(it) } }
                .build()
        }
        val stream = resolver.resolve(track.id)
        return MediaItem.Builder()
            .setMediaId(track.id)
            .setUri(stream.url)
            .setMediaMetadata(metadata)
            .apply { stream.mimeType?.takeIf { it.isNotBlank() }?.let { setMimeType(it) } }
            .build()
    }

    /**
     * Plays [track] now. When [upcoming] is non-empty, those tracks replace the
     * provider's upcoming queue right after the first item starts.
     */
    suspend fun playTrack(track: Track, upcoming: List<Track> = emptyList()) {
        val generation = ++playGeneration
        appendJob?.cancel()
        resolvingPlay = true
        knownTracks[track.id] = track
        _state.value = PlayerState(
            current = track,
            isPlaying = false,
            isBuffering = true,
            positionMs = 0L,
            durationMs = track.durationMs,
            shuffle = _state.value.shuffle,
            repeatMode = _state.value.repeatMode,
            queueSize = 1,
        )
        val item = try {
            resolveItem(track)
        } catch (e: CancellationException) {
            if (generation == playGeneration) {
                resolvingPlay = false
                _state.value = PlayerState(current = track, isBuffering = false)
            }
            throw e
        } catch (e: Throwable) {
            if (generation == playGeneration) {
                resolvingPlay = false
                _state.value = PlayerState(current = track, isBuffering = false)
            }
            if (e is ProviderException) throw e
            throw ProviderException(ProviderError.StreamUnavailable, e)
        }
        if (generation != playGeneration) return
        val c = ensureController()
        if (generation != playGeneration) return
        resolvingPlay = false
        withContext(Dispatchers.Main) {
            c.setMediaItem(item)
            c.prepare()
            c.play()
            flushTweaks(c)
            refresh()
        }
        if (upcoming.isNotEmpty() && generation == playGeneration) {
            appendQueue(upcoming)
        }
    }

    fun appendQueue(tracks: List<Track>) {
        if (tracks.isEmpty()) return
        appendJob?.cancel()
        appendJob = scope.launch {
            for (track in tracks) {
                val item = runCatching { resolveItem(track) }.getOrNull() ?: continue
                val c = controller ?: break
                if (!c.isConnected) break
                if (isActive) c.addMediaItem(item)
            }
        }
    }

    /** Inserts [track] right after the current item, cancelling any pending tail build. */
    suspend fun enqueueNext(track: Track) {
        val item = resolveItem(track)
        val c = ensureController()
        withContext(Dispatchers.Main) {
            val index = (c.currentMediaItemIndex + 1).coerceIn(0, c.mediaItemCount)
            c.addMediaItem(index, item)
            refresh()
        }
    }

    suspend fun removeQueueItem(index: Int) {
        val c = ensureController()
        withContext(Dispatchers.Main) {
            val upcoming = index + 1
            if (upcoming in 1 until c.mediaItemCount) {
                c.removeMediaItem(upcoming)
                refresh()
            }
        }
    }

    suspend fun moveQueueItem(from: Int, to: Int) {
        val c = ensureController()
        withContext(Dispatchers.Main) {
            val count = c.mediaItemCount
            val fromIndex = from + 1
            val toIndex = to + 1
            if (fromIndex in 1 until count && toIndex in 1 until count && fromIndex != toIndex) {
                c.moveMediaItem(fromIndex, toIndex)
                refresh()
            }
        }
    }

    suspend fun pause() {
        val c = ensureController()
        c.pause()
        refresh()
    }

    suspend fun resume() {
        val c = ensureController()
        c.play()
        refresh()
    }

    suspend fun seekTo(positionMs: Long) {
        val c = ensureController()
        c.seekTo(positionMs.coerceAtLeast(0L))
        refresh()
    }

    suspend fun next() {
        val c = ensureController()
        if (c.hasNextMediaItem()) c.seekToNextMediaItem()
        refresh()
    }

    suspend fun previous() {
        val c = ensureController()
        c.seekToPreviousMediaItem()
        refresh()
    }

    suspend fun setShuffle(enabled: Boolean) {
        val c = ensureController()
        c.shuffleModeEnabled = enabled
        refresh()
    }

    suspend fun setRepeat(mode: RepeatMode) {
        val c = ensureController()
        c.repeatMode = when (mode) {
            RepeatMode.OFF -> Player.REPEAT_MODE_OFF
            RepeatMode.ONE -> Player.REPEAT_MODE_ONE
            RepeatMode.ALL -> Player.REPEAT_MODE_ALL
        }
        refresh()
    }

    private fun sendTweaks(c: MediaController) {
        if (!c.isConnected) return
        c.sendCustomCommand(
            SessionCommand(YtPlaybackService.CMD_SET_SPEED, Bundle.EMPTY),
            Bundle().apply { putFloat(YtPlaybackService.ARG_SPEED, desiredSpeed) },
        )
        c.sendCustomCommand(
            SessionCommand(YtPlaybackService.CMD_SET_SKIP_SILENCE, Bundle.EMPTY),
            Bundle().apply { putBoolean(YtPlaybackService.ARG_ENABLED, desiredSkipSilence) },
        )
        c.sendCustomCommand(
            SessionCommand(YtPlaybackService.CMD_SET_EQUALIZER, Bundle.EMPTY),
            Bundle().apply { putString(YtPlaybackService.ARG_PRESET, desiredEqualizer) },
        )
    }

    private fun flushTweaks(c: MediaController) = sendTweaks(c)

    suspend fun setPlaybackSpeed(speed: Float) {
        desiredSpeed = speed.coerceIn(0.5f, 2f)
        controller?.takeIf { it.isConnected }?.let { sendTweaks(it) }
    }

    suspend fun setSkipSilence(enabled: Boolean) {
        desiredSkipSilence = enabled
        controller?.takeIf { it.isConnected }?.let { sendTweaks(it) }
    }

    suspend fun setEqualizerPreset(preset: String) {
        desiredEqualizer = preset
        controller?.takeIf { it.isConnected }?.let { sendTweaks(it) }
    }

    suspend fun clearUpcoming() {
        appendJob?.cancel()
        val c = controller ?: return
        if (!c.isConnected) return
        withContext(Dispatchers.Main) {
            val count = c.mediaItemCount
            val index = c.currentMediaItemIndex
            if (count > index + 1 && index >= 0) {
                c.removeMediaItems(index + 1, count)
            }
            refresh()
        }
    }

    suspend fun stop() {
        appendJob?.cancel()
        ++playGeneration
        resolvingPlay = false
        val c = controller
        if (c != null && c.isConnected) {
            withContext(Dispatchers.Main) {
                c.stop()
                c.clearMediaItems()
            }
        }
        _state.value = PlayerState()
    }
}
