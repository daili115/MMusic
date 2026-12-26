package com.alger.music.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.alger.music.data.database.daos.*
import com.alger.music.data.database.entities.*

/**
 * Room数据库主类
 * 版本号: 2
 */
@Database(
    entities = [
        SongEntity::class,
        PlaylistEntity::class,
        DownloadEntity::class,
        LyricCacheEntity::class,
        SearchHistoryEntity::class,
        UserEntity::class,
        SettingsEntity::class,
        MusicUrlCacheEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun songDao(): SongDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun downloadDao(): DownloadDao
    abstract fun lyricCacheDao(): LyricCacheDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun userDao(): UserDao
    abstract fun settingsDao(): SettingsDao
    abstract fun musicUrlCacheDao(): MusicUrlCacheDao
}