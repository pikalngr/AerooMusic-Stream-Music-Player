package com.aeroomusic.provider.ytmusic.download

import android.content.Context
import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.Track
import com.music.bitchord.data.Http
import com.music.bitchord.data.innertube.StreamResolver
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

enum class DownloadStatus { DOWNLOADING, DOWNLOADED, FAILED }

data class DownloadEntry(
    val track: Track,
    val status: DownloadStatus,
    val progress: Float = 0f,
    val filePath: String? = null,
    val mimeType: String? = null,
)

/**
 * Stores downloaded audio under filesDir/downloads and keeps an index of metadata so
 * downloads survive restarts. Stream URLs expire; bytes are saved once and played from disk.
 */
@Singleton
class DownloadStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val dir = File(context.filesDir, "downloads").apply { mkdirs() }
    private val indexFile = File(dir, "index.json")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val jobs = ConcurrentHashMap<String, Job>()
    private val indexLock = Any()

    private val _entries = MutableStateFlow<Map<String, DownloadEntry>>(emptyMap())
    val entries: StateFlow<Map<String, DownloadEntry>> = _entries.asStateFlow()

    init {
        scope.launch { loadIndex() }
    }

    fun localFile(trackId: String): File? {
        val entry = _entries.value[trackId] ?: return null
        if (entry.status != DownloadStatus.DOWNLOADED) return null
        val file = entry.filePath?.let(::File) ?: return null
        return file.takeIf { it.exists() && it.length() > 0L }
    }

    fun mimeType(trackId: String): String? = _entries.value[trackId]?.mimeType

    fun download(track: Track, maxKbps: Int = StreamResolver.maxKbps()) {
        val existing = _entries.value[track.id]
        if (existing?.status == DownloadStatus.DOWNLOADING) return
        if (localFile(track.id) != null) return
        _entries.update { it + (track.id to DownloadEntry(track, DownloadStatus.DOWNLOADING, 0f)) }
        val job = scope.launch { runDownload(track, maxKbps) }
        jobs[track.id] = job
        job.invokeOnCompletion { jobs.remove(track.id, job) }
    }

    fun remove(trackId: String) {
        jobs.remove(trackId)?.cancel()
        val entry = _entries.value[trackId]
        entry?.filePath?.let { path -> runCatching { File(path).delete() } }
        val prefix = "${safeName(trackId)}."
        dir.listFiles()?.filter { it.name.startsWith(prefix) }?.forEach { runCatching { it.delete() } }
        _entries.update { it - trackId }
        persistIndex()
    }

    private suspend fun runDownload(track: Track, maxKbps: Int) {
        val outcome = runCatching {
            val stream = StreamResolver.resolveForDownload(track.id, maxKbps)
            val headers = runCatching { StreamResolver.mediaHeadersFor(stream.url) }.getOrDefault(emptyMap())
            val extension = stream.downloadExtension.ifBlank { "m4a" }
            val mime = stream.downloadMimeType.ifBlank {
                if (extension == "m4a") "audio/mp4" else "audio/webm"
            }
            val part = File(dir, "${safeName(track.id)}.$extension.part")
            val target = File(dir, "${safeName(track.id)}.$extension")
            part.delete()
            val request = Request.Builder()
                .url(stream.url)
                .apply { headers.forEach { (key, value) -> header(key, value) } }
                .build()
            Http.client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) error("Download failed: HTTP ${response.code}")
                val body = response.body ?: error("Download failed: empty response")
                val total = body.contentLength()
                body.byteStream().use { input ->
                    part.outputStream().use { output ->
                        val buffer = ByteArray(64 * 1024)
                        var written = 0L
                        var lastPercent = -1
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            written += read
                            if (total > 0L) {
                                val percent = ((written * 100L) / total).toInt().coerceIn(0, 100)
                                if (percent != lastPercent) {
                                    lastPercent = percent
                                    updateProgress(track.id, percent / 100f)
                                }
                            }
                        }
                    }
                }
            }
            if (part.length() <= 0L) {
                part.delete()
                error("Download failed: empty file")
            }
            target.delete()
            if (!part.renameTo(target)) {
                part.copyTo(target, overwrite = true)
                part.delete()
            }
            DownloadEntry(
                track = track,
                status = DownloadStatus.DOWNLOADED,
                progress = 1f,
                filePath = target.absolutePath,
                mimeType = mime,
            )
        }
        outcome.onSuccess { entry ->
            _entries.update { it + (entry.track.id to entry) }
            persistIndex()
        }.onFailure { error ->
            if (error is CancellationException) throw error
            _entries.update { it + (track.id to DownloadEntry(track, DownloadStatus.FAILED, 0f)) }
        }
    }

    private fun updateProgress(trackId: String, progress: Float) {
        _entries.update { map ->
            val entry = map[trackId] ?: return@update map
            if (entry.status != DownloadStatus.DOWNLOADING) return@update map
            map + (trackId to entry.copy(progress = progress.coerceIn(0f, 1f)))
        }
    }

    private fun loadIndex() {
        val file = indexFile
        if (!file.exists()) return
        val loaded = runCatching {
            val array = JSONArray(file.readText())
            buildMap {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val path = obj.optString("filePath")
                    val audio = File(path)
                    if (path.isBlank() || !audio.exists() || audio.length() <= 0L) continue
                    val track = Track(
                        id = obj.optString("id"),
                        provider = ProviderId.YOUTUBE_MUSIC,
                        title = obj.optString("title"),
                        artist = obj.optString("artist"),
                        artistId = obj.optString("artistId").takeIf { it.isNotBlank() },
                        album = obj.optString("album").takeIf { it.isNotBlank() },
                        albumId = obj.optString("albumId").takeIf { it.isNotBlank() },
                        durationMs = obj.optLong("durationMs", 0L),
                        coverUrl = obj.optString("coverUrl").takeIf { it.isNotBlank() },
                        explicit = obj.optBoolean("explicit", false),
                    )
                    if (track.id.isBlank()) continue
                    put(
                        track.id,
                        DownloadEntry(
                            track = track,
                            status = DownloadStatus.DOWNLOADED,
                            progress = 1f,
                            filePath = path,
                            mimeType = obj.optString("mimeType").takeIf { it.isNotBlank() },
                        ),
                    )
                }
            }
        }.getOrDefault(emptyMap())
        if (loaded.isNotEmpty()) {
            _entries.update { existing -> loaded + existing }
        }
    }

    private fun persistIndex() {
        synchronized(indexLock) {
            runCatching {
                val array = JSONArray()
                _entries.value.values.filter { it.status == DownloadStatus.DOWNLOADED }.forEach { entry ->
                    val track = entry.track
                    array.put(
                        JSONObject()
                            .put("id", track.id)
                            .put("title", track.title)
                            .put("artist", track.artist)
                            .put("artistId", track.artistId.orEmpty())
                            .put("album", track.album.orEmpty())
                            .put("albumId", track.albumId.orEmpty())
                            .put("durationMs", track.durationMs)
                            .put("coverUrl", track.coverUrl.orEmpty())
                            .put("explicit", track.explicit)
                            .put("filePath", entry.filePath.orEmpty())
                            .put("mimeType", entry.mimeType.orEmpty()),
                    )
                }
                indexFile.writeText(array.toString())
            }
        }
    }

    private fun safeName(id: String): String = id.replace(Regex("[^A-Za-z0-9_-]"), "_")
}
