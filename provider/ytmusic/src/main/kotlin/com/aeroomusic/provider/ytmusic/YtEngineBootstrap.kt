package com.aeroomusic.provider.ytmusic

import android.content.Context
import com.music.bitchord.platform.StreamEngine

/** Installs the BitChord stream engine (InnerTubeX, PoToken WebView, NewPipe fallback). */
object YtEngineBootstrap {
    fun install(context: Context) = StreamEngine.install(context)

    fun setAudioQuality(quality: String) {
        StreamEngine.setMaxKbps(
            when (quality) {
                "low" -> 64
                "normal" -> 128
                "high" -> 256
                else -> Int.MAX_VALUE
            },
        )
    }
}
