package com.aeroomusic.provider.ytmusic

import com.aeroomusic.core.model.ProviderError
import com.aeroomusic.core.model.ProviderException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Request
import org.schabi.newpipe.extractor.downloader.Response
import org.schabi.newpipe.extractor.stream.AudioStream
import org.schabi.newpipe.extractor.stream.StreamInfo
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Resolves a YouTube video id into a direct audio stream URL using NewPipeExtractor.
 * NewPipeExtractor is GPL-3.0; this app is a personal, non-distributed build.
 */
@Singleton
class NewPipeStreamResolver @Inject constructor(
    private val okHttp: OkHttpClient,
) {
    data class ResolvedStream(val url: String, val mimeType: String?, val itag: Int?, val bitrate: Int?)

    private val initialized = AtomicBoolean(false)

    private fun ensureInitialized() {
        if (initialized.compareAndSet(false, true)) {
            NewPipe.init(OkHttpDownloader(okHttp))
            runCatching { NewPipe.setupLocalization(org.schabi.newpipe.extractor.localization.Localization("en", "US")) }
        }
    }

    suspend fun resolve(videoId: String): ResolvedStream = withContext(Dispatchers.IO) {
        ensureInitialized()
        // Primary: BitChord's InnerTubeX resolver (live client catalog, BotGuard PoTokens,
        // format probe, NewPipe failsafe). Media headers are attached by HeaderDataSource.
        try {
            val url = com.music.bitchord.data.innertube.StreamResolver.resolve(videoId)
            if (url.isNotBlank()) {
                return@withContext ResolvedStream(url = url, mimeType = null, itag = null, bitrate = null)
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            // fall through to the local NewPipe extractor
        }
        try {
            val service = NewPipe.getService("YouTube")
            val info = StreamInfo.getInfo(service, "https://www.youtube.com/watch?v=$videoId")
            val audio: List<AudioStream> = info.audioStreams
            if (audio.isEmpty()) throw ProviderException(ProviderError.StreamUnavailable)
            val chosen = audio
                .filter { !it.content.isNullOrBlank() }
                .sortedWith(
                    compareByDescending<AudioStream> { it.itag == 140 }
                        .thenByDescending { it.itag == 251 }
                        .thenByDescending { it.format?.mimeType?.startsWith("audio/mp4") == true }
                        .thenByDescending { it.averageBitrate },
                )
                .firstOrNull() ?: throw ProviderException(ProviderError.StreamUnavailable)
            ResolvedStream(
                url = chosen.content,
                mimeType = chosen.format?.mimeType,
                itag = chosen.itag,
                bitrate = chosen.averageBitrate,
            )
        } catch (e: ProviderException) {
            throw e
        } catch (e: SocketTimeoutException) {
            throw ProviderException(ProviderError.Timeout, e)
        } catch (e: IOException) {
            throw ProviderException(ProviderError.Network, e)
        } catch (e: Exception) {
            throw ProviderException(ProviderError.StreamUnavailable, e)
        }
    }
}

/** Bridges NewPipeExtractor's Downloader to OkHttp (NewPipeExtractor ships no implementation). */
private class OkHttpDownloader(private val client: OkHttpClient) : Downloader() {
    override fun execute(request: Request): Response {
        val method = request.httpMethod().uppercase()
        val headers = request.headers()
        val contentType = headers.entries
            .firstOrNull { it.key.equals("Content-Type", ignoreCase = true) }
            ?.value?.firstOrNull()
        val builder = okhttp3.Request.Builder().url(request.url())
        headers.forEach { (name, values) ->
            if (name.equals("Content-Length", ignoreCase = true)) return@forEach
            values.forEach { builder.addHeader(name, it) }
        }
        when (method) {
            "HEAD" -> builder.head()
            "POST" -> builder.post((request.dataToSend() ?: ByteArray(0)).toRequestBody(contentType?.toMediaTypeOrNull()))
            "PUT" -> builder.put((request.dataToSend() ?: ByteArray(0)).toRequestBody(contentType?.toMediaTypeOrNull()))
            else -> builder.get()
        }
        client.newCall(builder.build()).execute().use { response ->
            val body = response.body.string()
            return Response(
                response.code,
                response.message,
                response.headers.toMultimap(),
                body,
                response.request.url.toString(),
            )
        }
    }
}
