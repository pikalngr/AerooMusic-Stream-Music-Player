package com.aeroomusic.data.lastfm

import com.aeroomusic.core.model.ProviderError
import com.aeroomusic.core.model.ProviderException
import com.aeroomusic.domain.queue.SimilarArtist
import com.aeroomusic.domain.queue.SimilarTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * Last.fm 2.0 REST client for the four unsigned read methods the queue needs:
 * track.getTopTags, artist.getTopTags, track.getSimilar, artist.getSimilar.
 */
class LastFmClient(
    private val client: OkHttpClient,
    private val apiKey: String,
    private val baseUrl: String = DEFAULT_BASE_URL,
) {
    private suspend fun call(method: String, params: Map<String, String>): JSONObject = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            throw ProviderException(ProviderError.Unknown("Last.fm API key is missing. Add LASTFM_API_KEY to local.properties."))
        }
        val url = baseUrl.toHttpUrl().newBuilder().apply {
            addQueryParameter("method", method)
            addQueryParameter("api_key", apiKey)
            addQueryParameter("format", "json")
            params.forEach { (k, v) -> addQueryParameter(k, v) }
        }.build()
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Aeroomusic/0.1 (personal build)")
            .build()
        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val error = if (response.code == 429) ProviderError.RateLimited(null) else ProviderError.Unavailable
                    throw ProviderException(error)
                }
                val body = response.body.string().orEmpty()
                val json = runCatching { JSONObject(body) }.getOrElse { throw ProviderException(ProviderError.Parse, it) }
                if (json.has("error")) {
                    throw ProviderException(ProviderError.Unknown(json.optString("message", "Last.fm error ${json.optInt("error")}")))
                }
                json
            }
        } catch (e: ProviderException) {
            throw e
        } catch (e: SocketTimeoutException) {
            throw ProviderException(ProviderError.Timeout, e)
        } catch (e: IOException) {
            throw ProviderException(ProviderError.Network, e)
        }
    }

    suspend fun trackTopTags(title: String, artist: String): List<String> {
        val json = call(
            "track.getTopTags",
            mapOf("artist" to artist, "track" to title, "autocorrect" to "1"),
        )
        return parseTagNames(json.optJSONObject("toptags"))
    }

    suspend fun artistTopTags(artist: String): List<String> {
        val json = call(
            "artist.getTopTags",
            mapOf("artist" to artist, "autocorrect" to "1"),
        )
        return parseTagNames(json.optJSONObject("toptags"))
    }

    suspend fun similarTracks(title: String, artist: String, limit: Int): List<SimilarTrack> {
        val json = call(
            "track.getSimilar",
            mapOf("artist" to artist, "track" to title, "limit" to limit.toString(), "autocorrect" to "1"),
        )
        val array = json.optJSONObject("similartracks")?.optJSONArray("track") ?: return emptyList()
        val result = mutableListOf<SimilarTrack>()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val name = item.optString("name").trim()
            val artistObj = item.opt("artist")
            val artistName = when (artistObj) {
                is JSONObject -> artistObj.optString("name")
                is String -> artistObj
                else -> ""
            }.trim()
            if (name.isEmpty() || artistName.isEmpty()) continue
            val match = item.optString("match").toFloatOrNull()?.coerceIn(0f, 1f) ?: 0.5f
            result.add(SimilarTrack(title = name, artist = artistName, match = match))
        }
        return result
    }

    suspend fun similarArtists(artist: String, limit: Int): List<SimilarArtist> {
        val json = call(
            "artist.getSimilar",
            mapOf("artist" to artist, "limit" to limit.toString(), "autocorrect" to "1"),
        )
        val array = json.optJSONObject("similarartists")?.optJSONArray("artist") ?: return emptyList()
        val result = mutableListOf<SimilarArtist>()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val name = item.optString("name").trim()
            if (name.isEmpty()) continue
            val match = item.optString("match").toFloatOrNull()?.coerceIn(0f, 1f) ?: 0.5f
            result.add(SimilarArtist(name = name, match = match))
        }
        return result
    }

    companion object {
        const val DEFAULT_BASE_URL = "https://ws.audioscrobbler.com/2.0/"

        private fun parseTagNames(toptags: JSONObject?): List<String> {
            if (toptags == null) return emptyList()
            val tag = toptags.opt("tag") ?: return emptyList()
            val names = mutableListOf<String>()
            when (tag) {
                is JSONArray -> {
                    for (i in 0 until tag.length()) {
                        val obj = tag.optJSONObject(i) ?: continue
                        val name = obj.optString("name").trim()
                        if (name.isNotEmpty()) names.add(name)
                    }
                }
                is JSONObject -> {
                    val name = tag.optString("name").trim()
                    if (name.isNotEmpty()) names.add(name)
                }
            }
            return names
        }
    }
}
