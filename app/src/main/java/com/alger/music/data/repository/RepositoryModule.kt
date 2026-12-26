package com.alger.music.data.repository

import android.content.Context
import com.alger.music.data.parser.GDStudioResolver
import com.alger.music.data.parser.MusicParser
import com.alger.music.util.SettingsManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt Repository模块
 * 提供所有Repository实例的依赖注入
 */
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    
    /**
     * 提供SettingsManager实例
     */
    @Provides
    @Singleton
    fun provideSettingsManager(
        @ApplicationContext context: Context
    ): SettingsManager {
        return SettingsManager(context)
    }
    
    /**
     * 提供MusicRepository实例
     */
    @Provides
    @Singleton
    fun provideMusicRepository(
        apiService: com.alger.music.data.network.ApiService,
        songDao: com.alger.music.data.database.daos.SongDao,
        lyricCacheDao: com.alger.music.data.database.daos.LyricCacheDao,
        musicParser: MusicParser,
        settingsManager: SettingsManager,
        gdStudioResolver: GDStudioResolver
    ): MusicRepository {
        return MusicRepository(
            apiService,
            songDao,
            lyricCacheDao,
            musicParser,
            settingsManager,
            gdStudioResolver
        )
    }
    
    /**
     * 提供UserRepository实例
     */
    @Provides
    @Singleton
    fun provideUserRepository(
        apiService: com.alger.music.data.network.ApiService,
        userDao: com.alger.music.data.database.daos.UserDao,
        cookieManager: com.alger.music.data.network.CookieManager,
        sessionStore: com.alger.music.data.network.SessionStore
    ): UserRepository {
        return UserRepository(apiService, userDao, cookieManager, sessionStore)
    }
    
    /**
     * 提供PlaylistRepository实例
     */
    @Provides
    @Singleton
    fun providePlaylistRepository(
        apiService: com.alger.music.data.network.ApiService,
        playlistDao: com.alger.music.data.database.daos.PlaylistDao
    ): PlaylistRepository {
        return PlaylistRepository(apiService, playlistDao)
    }
    
    /**
     * 提供SearchRepository实例
     */
    @Provides
    @Singleton
    fun provideSearchRepository(
        apiService: com.alger.music.data.network.ApiService,
        searchHistoryDao: com.alger.music.data.database.daos.SearchHistoryDao
    ): SearchRepository {
        return SearchRepository(apiService, searchHistoryDao)
    }
    
    /**
     * 提供ArtistRepository实例
     */
    @Provides
    @Singleton
    fun provideArtistRepository(
        apiService: com.alger.music.data.network.ApiService
    ): ArtistRepository {
        return ArtistRepository(apiService)
    }
    
    /**
     * 提供AlbumRepository实例
     */
    @Provides
    @Singleton
    fun provideAlbumRepository(
        apiService: com.alger.music.data.network.ApiService
    ): AlbumRepository {
        return AlbumRepository(apiService)
    }
    
    /**
     * 提供HomeRepository实例
     */
    @Provides
    @Singleton
    fun provideHomeRepository(
        apiService: com.alger.music.data.network.ApiService
    ): HomeRepository {
        return HomeRepository(apiService)
    }
    
    /**
     * 提供PodcastRepository实例
     */
    @Provides
    @Singleton
    fun providePodcastRepository(
        apiService: com.alger.music.data.network.ApiService
    ): PodcastRepository {
        return PodcastRepository(apiService)
    }
    
    /**
     * 提供MvRepository实例
     */
    @Provides
    @Singleton
    fun provideMvRepository(
        apiService: com.alger.music.data.network.ApiService
    ): MvRepository {
        return MvRepository(apiService)
    }
    
    /**
     * 提供SettingsRepository实例
     */
    @Provides
    @Singleton
    fun provideSettingsRepository(
        settingsDao: com.alger.music.data.database.daos.SettingsDao
    ): SettingsRepository {
        return SettingsRepository(settingsDao)
    }
    
    /**
     * 提供HistoryRepository实例
     */
    @Provides
    @Singleton
    fun provideHistoryRepository(
        songDao: com.alger.music.data.database.daos.SongDao,
        searchHistoryDao: com.alger.music.data.database.daos.SearchHistoryDao
    ): HistoryRepository {
        return HistoryRepository(songDao, searchHistoryDao)
    }
}