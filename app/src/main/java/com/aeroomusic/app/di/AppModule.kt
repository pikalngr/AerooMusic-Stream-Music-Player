package com.aeroomusic.app.di

import com.aeroomusic.app.playback.PlaybackHistoryStore
import com.aeroomusic.data.lastfm.LastFmGenreRepository
import com.aeroomusic.domain.queue.AutoQueueEngine
import com.aeroomusic.domain.queue.PlaybackHistory
import com.aeroomusic.domain.queue.PlaybackQueueController
import com.aeroomusic.domain.queue.SkipFeedbackStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    @Provides
    @Singleton
    fun providePlaybackHistory(store: PlaybackHistoryStore): PlaybackHistory = store

    @Provides
    @Singleton
    fun provideAutoQueueEngine(repo: LastFmGenreRepository): AutoQueueEngine =
        AutoQueueEngine(tags = repo, similarity = repo)

    @Provides
    @Singleton
    fun provideQueueController(
        engine: AutoQueueEngine,
        history: PlaybackHistory,
    ): PlaybackQueueController = PlaybackQueueController(
        engine = engine,
        history = history,
        skipFeedback = SkipFeedbackStore(),
        batchSize = 8,
    )
}
