package com.aeroomusic.provider.ytmusic

import com.aeroomusic.core.datastore.SettingsRepository
import com.aeroomusic.core.model.ProviderError
import com.aeroomusic.core.model.ProviderException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Unauthenticated InnerTube client for music.youtube.com (WEB_REMIX / client 67).
 * Config (visitor id, API key, client version) is scraped from the music home page
 * with BuildConfig values as a fallback. All calls are unauthenticated.
 */
@Singleton
class InnerTubeClient @Inject constructor(
    private val okHttp: OkHttpClient,
    private val settings: SettingsRepository,
) {
    private data class YtConfig(val visitorData: String, val apiKey: String, val clientVersion: String)

    @Volatile
    private var cachedConfig: YtConfig? = null

    private suspend fun config(): YtConfig {
        cachedConfig?.let { return it }
        val storedVisitor = runCatching { settings.settings.first().visitorData }.getOrNull()
        val fetched = runCatching { fetchConfig() }.getOrNull()
        val visitor = fetched?.visitorData?.takeIf { it.isNotBlank() }
            ?: storedVisitor?.takeIf { it.isNotBlank() }
            ?: BuildConfig.YTM_VISITOR_DATA
        val apiKey = fetched?.apiKey?.takeIf { it.isNotBlank() } ?: BuildConfig.YTM_API_KEY
        val version = fetched?.clientVersion?.takeIf { it.isNotBlank() } ?: BuildConfig.YTM_CLIENT_VERSION
        if (apiKey.isBlank()) {
            throw ProviderException(ProviderError.Unavailable)
        }
        if (fetched != null && fetched.visitorData.isNotBlank() && fetched.visitorData != storedVisitor) {
            runCatching { settings.setVisitorData(fetched.visitorData) }
        }
        return YtConfig(visitorData = visitor, apiKey = apiKey, clientVersion = version).also { cachedConfig = it }
    }

    private suspend fun fetchConfig(): YtConfig = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("https://music.youtube.com/")
            .header("User-Agent", USER_AGENT)
            .header("Accept-Language", "en-US,en;q=0.9")
            .build()
        okHttp.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("home page ${response.code}")
            val html = response.body.string().orEmpty()
            val visitor = Regex("\"VISITOR_DATA\":\"([^\"]+)\"").find(html)?.groupValues?.get(1).orEmpty()
            val apiKey = Regex("\"INNERTUBE_API_KEY\":\"([^\"]+)\"").find(html)?.groupValues?.get(1).orEmpty()
            val version = Regex("\"INNERTUBE_CLIENT_VERSION\":\"([^\"]+)\"").find(html)?.groupValues?.get(1).orEmpty()
            YtConfig(
                visitorData = visitor,
                apiKey = apiKey,
                clientVersion = version.ifBlank { BuildConfig.YTM_CLIENT_VERSION },
            )
        }
    }

    /**
     * POSTs to /youtubei/v1/[endpoint] with the shared WEB_REMIX context.
     * [extra] fills endpoint-specific top-level fields (query, browseId, videoId...).
     */
    suspend fun post(endpoint: String, extra: JSONObject.() -> Unit): JSONObject = withContext(Dispatchers.IO) {
        val cfg = config()
        val client = JSONObject()
            .put("clientName", "WEB_REMIX")
            .put("clientVersion", cfg.clientVersion)
            .put("hl", "en")
            .put("gl", "ID")
            .put("visitorData", cfg.visitorData)
            .put("platform", "DESKTOP")
        val context = JSONObject()
            .put("client", client)
            .put("user", JSONObject().put("lockedSafetyMode", false))
            .put("request", JSONObject().put("useSsl", true))
        val body = JSONObject().put("context", context).apply(extra)
        val url = "https://music.youtube.com/youtubei/v1/$endpoint?prettyPrint=false&key=${cfg.apiKey}"
        val request = Request.Builder()
            .url(url)
            .post(body.toString().toRequestBody(JSON_MEDIA_TYPE))
            .header("User-Agent", USER_AGENT)
            .header("Origin", "https://music.youtube.com")
            .header("Referer", "https://music.youtube.com/")
            .header("X-YouTube-Client-Name", "67")
            .header("X-YouTube-Client-Version", cfg.clientVersion)
            .header("X-Goog-Visitor-Id", cfg.visitorData)
            .header("Accept-Language", "en-US,en;q=0.9")
            .build()
        try {
            okHttp.newCall(request).execute().use { response ->
                if (response.code == 429) {
                    throw ProviderException(ProviderError.RateLimited(response.header("Retry-After")?.toLongOrNull()))
                }
                if (!response.isSuccessful) {
                    val error = if (response.code == 401 || response.code == 403) ProviderError.Forbidden else ProviderError.Unavailable
                    throw ProviderException(error)
                }
                val text = response.body.string().orEmpty()
                runCatching { JSONObject(text) }.getOrElse { throw ProviderException(ProviderError.Parse, it) }
            }
        } catch (e: ProviderException) {
            throw e
        } catch (e: SocketTimeoutException) {
            throw ProviderException(ProviderError.Timeout, e)
        } catch (e: IOException) {
            throw ProviderException(ProviderError.Network, e)
        }
    }

    companion object {
        private const val USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}
