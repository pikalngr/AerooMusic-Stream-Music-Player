package com.aeroomusic.provider.ytmusic.playback

import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.TransferListener
import androidx.media3.datasource.FileDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import com.music.bitchord.data.Http
import com.music.bitchord.data.innertube.StreamResolver
import java.io.IOException

/**
 * Media3 DataSource factory for streamed YouTube audio. Requests carry the headers of
 * the client that minted the stream URL; local downloaded files bypass HTTP entirely.
 */
@UnstableApi
class HeaderDataSourceFactory : DataSource.Factory {
    override fun createDataSource(): DataSource = HeaderDataSource()
}

@UnstableApi
private class HeaderDataSource : DataSource {
    private var upstream: DataSource? = null
    private var uri: Uri? = null

    override fun addTransferListener(transferListener: TransferListener) = Unit

    override fun open(dataSpec: DataSpec): Long {
        if (dataSpec.uri.scheme == "file") {
            val delegate = FileDataSource()
            delegate.addTransferListener(NoopListener)
            upstream = delegate
            uri = dataSpec.uri
            return delegate.open(dataSpec)
        }
        val headers = runCatching { StreamResolver.mediaHeadersFor(dataSpec.uri.toString()) }
            .getOrDefault(emptyMap())
        val spec = if (headers.isEmpty()) dataSpec else {
            dataSpec.buildUpon().setHttpRequestHeaders(headers).build()
        }
        val delegate = OkHttpDataSource.Factory(Http.client).createDataSource()
        delegate.addTransferListener(NoopListener)
        upstream = delegate
        uri = spec.uri
        return delegate.open(spec)
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int =
        upstream?.read(buffer, offset, length) ?: C.RESULT_END_OF_INPUT

    override fun getUri(): Uri? = uri

    override fun getResponseHeaders(): Map<String, List<String>> =
        upstream?.responseHeaders ?: emptyMap()

    override fun close() {
        try {
            upstream?.close()
        } finally {
            upstream = null
        }
    }

    private object NoopListener : TransferListener {
        override fun onTransferInitializing(
            source: DataSource,
            dataSpec: DataSpec,
            isNetwork: Boolean,
        ) = Unit

        override fun onTransferStart(
            source: DataSource,
            dataSpec: DataSpec,
            isNetwork: Boolean,
        ) = Unit

        override fun onBytesTransferred(
            source: DataSource,
            dataSpec: DataSpec,
            isNetwork: Boolean,
            bytesTransferred: Int,
        ) = Unit

        override fun onTransferEnd(
            source: DataSource,
            dataSpec: DataSpec,
            isNetwork: Boolean,
        ) = Unit
    }
}
