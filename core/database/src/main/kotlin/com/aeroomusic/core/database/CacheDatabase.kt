package com.aeroomusic.core.database

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Entity(tableName = "lastfm_cache")
data class LastFmCacheEntity(
    @PrimaryKey val key: String,
    val payload: String,
    val updatedAt: Long,
)

@Dao
interface LastFmCacheDao {
    @Query("SELECT * FROM lastfm_cache WHERE `key` = :key LIMIT 1")
    suspend fun get(key: String): LastFmCacheEntity?

    @Upsert
    suspend fun put(entity: LastFmCacheEntity)

    @Query("DELETE FROM lastfm_cache WHERE updatedAt < :cutoff")
    suspend fun evictOlderThan(cutoff: Long)

    @Query("SELECT COUNT(*) FROM lastfm_cache")
    suspend fun count(): Int
}

@Database(entities = [LastFmCacheEntity::class], version = 1, exportSchema = false)
abstract class AeroDatabase : RoomDatabase() {
    abstract fun lastFmCacheDao(): LastFmCacheDao
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AeroDatabase =
        Room.databaseBuilder(context, AeroDatabase::class.java, "aeroomusic.db")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun provideLastFmCacheDao(db: AeroDatabase): LastFmCacheDao = db.lastFmCacheDao()
}
