package com.aeroomusic.data.lastfm

import com.aeroomusic.core.database.LastFmCacheDao
import com.aeroomusic.core.database.LastFmCacheEntity
import com.aeroomusic.core.model.ProviderException
import com.aeroomusic.domain.queue.SimilarArtist
import com.aeroomusic.domain.queue.SimilarTrack
import com.aeroomusic.domain.queue.SimilaritySource
import com.aeroomusic.domain.queue.TagSource
import com.aeroomusic.domain.queue.TitleNormalizer
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Last.fm tag + similarity source with a Room cache.
 * Tags are cached 30 days, similarities 7 days. Stale cache is served when the
 * network call fails so an established anchor keeps working offline-ish.
 */
@Singleton
class LastFmGenreRepository @Inject constructor(
    private val client: LastFmClient,
    private val dao: LastFmCacheDao,
) : TagSource, SimilaritySource {

    override suspend fun trackTags(title: String, artist: String): List<String> {
        val key = "track_tags:${TitleNormalizer.artistKey(artist)}|${TitleNormalizer.normalizeTitle(title)}"
        return cachedTags(key) ?: runCatching { client.trackTopTags(title, artist) }
            .onSuccess { tags -> putCached(key, JSONArray(tags).toString()) }
            .getOrElse { error ->
                when (error) {
                    is ProviderException -> staleTags(key) ?: throw error
                    else -> throw error
                }
            }
    }

    override suspend fun artistTags(artist: String): List<String> {
        val key = "artist_tags:${TitleNormalizer.artistKey(artist)}"
        return cachedTags(key) ?: runCatching { client.artistTopTags(artist) }
            .onSuccess { tags -> putCached(key, JSONArray(tags).toString()) }
            .getOrElse { error ->
                when (error) {
                    is ProviderException -> staleTags(key) ?: throw error
                    else -> throw error
                }
            }
    }

    override suspend fun similarTracks(title: String, artist: String, limit: Int): List<SimilarTrack> {
        val key = "similar_tracks:${TitleNormalizer.artistKey(artist)}|${TitleNormalizer.normalizeTitle(title)}"
        return cachedSimilarTracks(key)
            ?: runCatching { client.similarTracks(title, artist, limit) }
                .onSuccess { list -> putCached(key, encodeSimilarTracks(list.take(limit))) }
                .getOrElse { error ->
                    when (error) {
                        is ProviderException -> staleSimilarTracks(key) ?: throw error
                        else -> throw error
                    }
                }
    }

    override suspend fun similarArtists(artist: String, limit: Int): List<SimilarArtist> {
        val key = "similar_artists:${TitleNormalizer.artistKey(artist)}"
        return cachedSimilarArtists(key)
            ?: runCatching { client.similarArtists(artist, limit) }
                .onSuccess { list -> putCached(key, encodeSimilarArtists(list.take(limit))) }
                .getOrElse { error ->
                    when (error) {
                        is ProviderException -> staleSimilarArtists(key) ?: throw error
                        else -> throw error
                    }
                }
    }

    private suspend fun cachedTags(key: String): List<String>? {
        val entry = dao.get(key) ?: return null
        if (System.currentTimeMillis() - entry.updatedAt > TTL_TAGS_MS) return null
        return decodeTags(entry.payload)
    }

    private suspend fun staleTags(key: String): List<String>? {
        val entry = dao.get(key) ?: return null
        return decodeTags(entry.payload)
    }

    private suspend fun cachedSimilarTracks(key: String): List<SimilarTrack>? {
        val entry = dao.get(key) ?: return null
        if (System.currentTimeMillis() - entry.updatedAt > TTL_SIMILAR_MS) return null
        return decodeSimilarTracks(entry.payload)
    }

    private suspend fun staleSimilarTracks(key: String): List<SimilarTrack>? {
        val entry = dao.get(key) ?: return null
        return decodeSimilarTracks(entry.payload)
    }

    private suspend fun cachedSimilarArtists(key: String): List<SimilarArtist>? {
        val entry = dao.get(key) ?: return null
        if (System.currentTimeMillis() - entry.updatedAt > TTL_SIMILAR_MS) return null
        return decodeSimilarArtists(entry.payload)
    }

    private suspend fun staleSimilarArtists(key: String): List<SimilarArtist>? {
        val entry = dao.get(key) ?: return null
        return decodeSimilarArtists(entry.payload)
    }

    private suspend fun putCached(key: String, payload: String) {
        dao.put(LastFmCacheEntity(key = key, payload = payload, updatedAt = System.currentTimeMillis()))
        if (dao.count() > MAX_CACHE_ROWS) {
            dao.evictOlderThan(System.currentTimeMillis() - TTL_TAGS_MS)
        }
    }

    private fun decodeTags(payload: String): List<String> = runCatching {
        val array = JSONArray(payload)
        buildList {
            for (i in 0 until array.length()) add(array.getString(i))
        }
    }.getOrDefault(emptyList())

    private fun encodeSimilarTracks(list: List<SimilarTrack>): String {
        val array = JSONArray()
        list.forEach { item ->
            array.put(JSONObject().put("t", item.title).put("a", item.artist).put("m", item.match.toDouble()))
        }
        return array.toString()
    }

    private fun decodeSimilarTracks(payload: String): List<SimilarTrack> = runCatching {
        val array = JSONArray(payload)
        buildList {
            for (i in 0 until array.length()) {
                val o = array.getJSONObject(i)
                add(SimilarTrack(o.getString("t"), o.getString("a"), o.optDouble("m", 0.5).toFloat()))
            }
        }
    }.getOrDefault(emptyList())

    private fun encodeSimilarArtists(list: List<SimilarArtist>): String {
        val array = JSONArray()
        list.forEach { item ->
            array.put(JSONObject().put("n", item.name).put("m", item.match.toDouble()))
        }
        return array.toString()
    }

    private fun decodeSimilarArtists(payload: String): List<SimilarArtist> = runCatching {
        val array = JSONArray(payload)
        buildList {
            for (i in 0 until array.length()) {
                val o = array.getJSONObject(i)
                add(SimilarArtist(o.getString("n"), o.optDouble("m", 0.5).toFloat()))
            }
        }
    }.getOrDefault(emptyList())

    companion object {
        const val TTL_TAGS_MS = 30L * 24 * 60 * 60 * 1000
        const val TTL_SIMILAR_MS = 7L * 24 * 60 * 60 * 1000
        const val MAX_CACHE_ROWS = 4000
    }
}
