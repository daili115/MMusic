package com.alger.music.data.database

import android.content.Context
import androidx.room.Room
import com.alger.music.data.database.daos.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt数据库模块
 * 提供Database实例和各个Dao实例
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    private const val DATABASE_NAME = "alger_music_db"
    
    /**
     * 提供AppDatabase实例
     */
    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            DATABASE_NAME
        ).build()
    }
    
    /**
     * 提供SongDao实例
     */
    @Provides
    @Singleton
    fun provideSongDao(database: AppDatabase): SongDao {
        return database.songDao()
    }
    
    /**
     * 提供PlaylistDao实例
     */
    @Provides
    @Singleton
    fun providePlaylistDao(database: AppDatabase): PlaylistDao {
        return database.playlistDao()
    }
    
    /**
     * 提供DownloadDao实例
     */
    @Provides
    @Singleton
    fun provideDownloadDao(database: AppDatabase): DownloadDao {
        return database.downloadDao()
    }
    
    /**
     * 提供LyricCacheDao实例
     */
    @Provides
    @Singleton
    fun provideLyricCacheDao(database: AppDatabase): LyricCacheDao {
        return database.lyricCacheDao()
    }
    
    /**
     * 提供SearchHistoryDao实例
     */
    @Provides
    @Singleton
    fun provideSearchHistoryDao(database: AppDatabase): SearchHistoryDao {
        return database.searchHistoryDao()
    }
    
    /**
     * 提供UserDao实例
     */
    @Provides
    @Singleton
    fun provideUserDao(database: AppDatabase): UserDao {
        return database.userDao()
    }
    
    /**
     * 提供SettingsDao实例
     */
    @Provides
    @Singleton
    fun provideSettingsDao(database: AppDatabase): SettingsDao {
        return database.settingsDao()
    }

    /**
     * 提供MusicUrlCacheDao实例
     */
    @Provides
    @Singleton
    fun provideMusicUrlCacheDao(database: AppDatabase): com.alger.music.data.database.daos.MusicUrlCacheDao {
        return database.musicUrlCacheDao()
    }
}