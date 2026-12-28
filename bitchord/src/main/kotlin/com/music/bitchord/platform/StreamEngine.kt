package com.music.bitchord.platform

import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.util.Log
import android.webkit.CookieManager
import com.music.bitchord.data.MonotonicClock
import com.music.bitchord.data.TrackLog
import com.music.bitchord.data.YouTubeAddressFamily
import com.music.bitchord.data.innertube.AndroidNetworkKey
import com.music.bitchord.data.innertube.InnerTubeXResolver
import com.music.bitchord.data.innertube.Innertube
import com.music.bitchord.data.innertube.StreamResolver
import com.music.bitchord.data.innertube.potoken.PoTokenGenerator
import com.music.bitchord.data.innertube.potoken.PoTokenWebView
import java.util.Locale

/**
 * Wires the BitChord stream engine (InnertubeX + BotGuard PoToken WebView + NewPipe fallback)
 * into an app process. Call once from Application.onCreate before any playback request.
 */
object StreamEngine {

    @Volatile
    private var installed = false

    @Volatile
    private var bitrateCeilingKbps = Int.MAX_VALUE

    /** Caps the YouTube stream bitrate (kbps); Int.MAX_VALUE means best available. */
    fun setMaxKbps(kbps: Int) {
        bitrateCeilingKbps = if (kbps <= 0) Int.MAX_VALUE else kbps
    }

    fun install(context: Context) {
        if (installed) return
        installed = true
        val app = context.applicationContext

        MonotonicClock.nowMs = SystemClock::elapsedRealtime
        TrackLog.echo = { level, tag, message, error ->
            when (level) {
                'D' -> Log.d(tag, message, error)
                'I' -> Log.i(tag, message, error)
                'W' -> Log.w(tag, message, error)
                else -> Log.e(tag, message, error)
            }
        }
        TrackLog.headerLines = {
            listOf(
                "build: Aeroomusic",
                "device: ${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE}",
            )
        }
        StreamResolver.maxKbps = { bitrateCeilingKbps }
        StreamResolver.premiumAudio = { false }
        InnerTubeXResolver.debugLogging = false
        Innertube.appLanguage = { Locale.getDefault().toLanguageTag() }

        val networkPrefs = app.getSharedPreferences("youtube_network", Context.MODE_PRIVATE)
        YouTubeAddressFamily.install(object : YouTubeAddressFamily.Store {
            override fun read(): String? = networkPrefs.getString("ipv4_networks", null)
            override fun write(value: String) =
                networkPrefs.edit().putString("ipv4_networks", value).apply()
        })
        AndroidNetworkKey.install(app)

        val prefs = app.getSharedPreferences("innertubex_player_config", Context.MODE_PRIVATE)
        val webViewSupported by lazy { runCatching { CookieManager.getInstance() }.isSuccess }
        val poTokens = PoTokenGenerator(
            createMinter = { PoTokenWebView.getNewPoTokenGenerator(app) },
            available = { webViewSupported },
        )
        InnerTubeXResolver.init(
            filesDir = app.filesDir,
            store = object : InnerTubeXResolver.ConfigStore {
                override fun getString(key: String): String? = prefs.getString(key, null)
                override fun getLong(key: String): Long? =
                    if (prefs.contains(key)) prefs.getLong(key, 0L) else null
                override fun putString(key: String, value: String) =
                    prefs.edit().putString(key, value).apply()
                override fun putLong(key: String, value: Long) =
                    prefs.edit().putLong(key, value).apply()
            },
            poTokenProvider = poTokens.asTokenProvider(),
        )
    }
}
