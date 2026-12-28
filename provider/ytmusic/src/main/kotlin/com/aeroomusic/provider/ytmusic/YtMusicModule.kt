package com.aeroomusic.provider.ytmusic

import com.aeroomusic.domain.provider.MusicProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object YtMusicModule {
    @Provides
    @Singleton
    @Named("ytmusic")
    fun provideYtMusicProvider(provider: YtMusicProvider): MusicProvider = provider
}
