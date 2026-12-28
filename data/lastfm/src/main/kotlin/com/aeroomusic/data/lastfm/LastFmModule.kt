package com.aeroomusic.data.lastfm

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LastFmModule {
    @Provides
    @Singleton
    fun provideLastFmClient(okHttpClient: OkHttpClient): LastFmClient =
        LastFmClient(client = okHttpClient, apiKey = BuildConfig.LASTFM_API_KEY)
}
