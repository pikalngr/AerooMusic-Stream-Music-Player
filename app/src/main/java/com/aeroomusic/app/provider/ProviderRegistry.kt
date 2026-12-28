package com.aeroomusic.app.provider

import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.domain.provider.MusicProvider
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/** Resolves the active provider. Only YouTube Music ships today. */
@Singleton
class ProviderRegistry @Inject constructor(
    @Named("ytmusic") private val ytMusic: MusicProvider,
) {
    fun get(@Suppress("UNUSED_PARAMETER") id: ProviderId): MusicProvider = ytMusic
}
