package com.aeroomusic.provider.ytmusic.playback

import android.content.Intent
import android.media.audiofx.Equalizer
import android.os.Bundle
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import kotlin.math.roundToInt

/**
 * MediaSessionService that owns the ExoPlayer instance for YouTube Music playback.
 * Media3 posts the media notification and handles audio focus / noisy events.
 * Playback speed, skip-silence and equalizer presets ride custom session commands
 * so the in-app controller can tweak the single ExoPlayer instance.
 */
@UnstableApi
class YtPlaybackService : MediaSessionService() {
    private var player: ExoPlayer? = null
    private var session: MediaSession? = null
    private var equalizer: Equalizer? = null
    private var equalizerPreset: String = "off"
    private var equalizerSessionId: Int = C.AUDIO_SESSION_ID_UNSET
    private var desiredSpeed: Float = 1f
    private var desiredSkipSilence: Boolean = false

    override fun onCreate() {
        super.onCreate()
        val attributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()
        val exo = ExoPlayer.Builder(this)
            .setMediaSourceFactory(DefaultMediaSourceFactory(HeaderDataSourceFactory()))
            .setAudioAttributes(attributes, /* handleAudioFocus = */ true)
            .setHandleAudioBecomingNoisy(true)
            .setSeekBackIncrementMs(10_000)
            .setSeekForwardIncrementMs(10_000)
            .build()
        exo.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                if (equalizerPreset != "off") applyEqualizer(exo, equalizerPreset)
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) applyDesired(exo)
            }
        })
        player = exo
        session = MediaSession.Builder(this, exo)
            .setId("aeroomusic_ytmusic")
            .setCallback(SessionCallback())
            .build()
    }

    private inner class SessionCallback : MediaSession.Callback {
        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
        ): MediaSession.ConnectionResult {
            val commands = MediaSession.ConnectionResult.DEFAULT_SESSION_AND_LIBRARY_COMMANDS
                .buildUpon()
                .add(SessionCommand(CMD_SET_SPEED, Bundle.EMPTY))
                .add(SessionCommand(CMD_SET_SKIP_SILENCE, Bundle.EMPTY))
                .add(SessionCommand(CMD_SET_EQUALIZER, Bundle.EMPTY))
                .build()
            return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                .setAvailableSessionCommands(commands)
                .build()
        }

        override fun onCustomCommand(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
            customCommand: SessionCommand,
            args: Bundle,
        ): ListenableFuture<SessionResult> {
            val exo = player ?: return Futures.immediateFuture(
                SessionResult(SessionResult.RESULT_ERROR_INVALID_STATE),
            )
            when (customCommand.customAction) {
                CMD_SET_SPEED -> {
                    desiredSpeed = args.getFloat(ARG_SPEED, 1f).coerceIn(0.5f, 2f)
                    exo.setPlaybackSpeed(desiredSpeed)
                }
                CMD_SET_SKIP_SILENCE -> {
                    desiredSkipSilence = args.getBoolean(ARG_ENABLED, false)
                    exo.skipSilenceEnabled = desiredSkipSilence
                }
                CMD_SET_EQUALIZER -> applyEqualizer(exo, args.getString(ARG_PRESET) ?: "off")
                else -> return Futures.immediateFuture(
                    SessionResult(SessionResult.RESULT_ERROR_NOT_SUPPORTED),
                )
            }
            return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
        }
    }

    private fun applyDesired(exo: ExoPlayer) {
        if (exo.playbackParameters.speed != desiredSpeed) exo.setPlaybackSpeed(desiredSpeed)
        if (exo.skipSilenceEnabled != desiredSkipSilence) exo.skipSilenceEnabled = desiredSkipSilence
        if (equalizerPreset != "off") applyEqualizer(exo, equalizerPreset)
    }

    private fun applyEqualizer(exo: ExoPlayer, preset: String) {
        equalizerPreset = preset
        if (preset == "off") {
            releaseEqualizer()
            return
        }
        val sessionId = exo.audioSessionId
        if (sessionId == C.AUDIO_SESSION_ID_UNSET || sessionId <= 0) return
        if (equalizer != null && equalizerSessionId != sessionId) releaseEqualizer()
        val eq = runCatching {
            equalizer ?: Equalizer(0, sessionId).also {
                equalizer = it
                equalizerSessionId = sessionId
            }
        }.getOrNull() ?: return
        runCatching {
            eq.enabled = false
            val range = eq.bandLevelRange
            val min = range[0].toInt()
            val max = range[1].toInt()
            val bands = eq.numberOfBands.toInt()
            for (b in 0 until bands) {
                val freqHz = eq.getCenterFreq(b.toShort()).toInt() / 1000
                val target = when (preset) {
                    "bass" -> when {
                        freqHz < 250 -> max * 0.7f
                        freqHz > 2000 -> min * 0.25f
                        else -> 0f
                    }
                    "vocal" -> when {
                        freqHz in 250..4000 -> max * 0.6f
                        else -> min * 0.3f
                    }
                    "treble" -> when {
                        freqHz > 2000 -> max * 0.7f
                        freqHz < 250 -> min * 0.3f
                        else -> 0f
                    }
                    "rock" -> when {
                        freqHz < 250 -> max * 0.55f
                        freqHz in 250..2000 -> min * 0.15f
                        else -> max * 0.45f
                    }
                    "pop" -> when {
                        freqHz < 250 -> max * 0.25f
                        freqHz in 250..999 -> max * 0.35f
                        freqHz in 1000..3999 -> max * 0.45f
                        else -> max * 0.3f
                    }
                    "jazz" -> when {
                        freqHz < 250 -> max * 0.35f
                        freqHz in 250..999 -> max * 0.15f
                        freqHz in 1000..3999 -> max * 0.3f
                        else -> max * 0.4f
                    }
                    "classical" -> when {
                        freqHz < 250 -> max * 0.25f
                        freqHz > 4000 -> max * 0.35f
                        else -> 0f
                    }
                    "electronic" -> when {
                        freqHz < 180 -> max * 0.7f
                        freqHz in 180..1999 -> 0f
                        else -> max * 0.5f
                    }
                    else -> 0f // flat
                }
                val level = target.roundToInt().coerceIn(min, max).toShort()
                eq.setBandLevel(b.toShort(), level)
            }
            eq.enabled = true
        }
    }

    private fun releaseEqualizer() {
        runCatching { equalizer?.release() }
        equalizer = null
        equalizerSessionId = C.AUDIO_SESSION_ID_UNSET
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = session

    override fun onTaskRemoved(rootIntent: Intent?) {
        val p = player
        if (p == null || !p.playWhenReady || p.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        releaseEqualizer()
        session?.release()
        session = null
        player?.release()
        player = null
        super.onDestroy()
    }

    companion object {
        const val CMD_SET_SPEED = "aeroomusic.SET_SPEED"
        const val CMD_SET_SKIP_SILENCE = "aeroomusic.SET_SKIP_SILENCE"
        const val CMD_SET_EQUALIZER = "aeroomusic.SET_EQUALIZER"
        const val ARG_SPEED = "speed"
        const val ARG_ENABLED = "enabled"
        const val ARG_PRESET = "preset"
    }
}
