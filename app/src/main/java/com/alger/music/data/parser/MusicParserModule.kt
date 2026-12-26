package com.alger.music.data.parser

import android.content.Context
import com.alger.music.data.database.daos.MusicUrlCacheDao
import com.alger.music.data.network.ApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt依赖注入模块
 * 提供音乐解析器相关的依赖
 */
@Module
@InstallIn(SingletonComponent::class)
object MusicParserModule {
    
    /**
     * 提供CacheManager实例
     */
    @Provides
    @Singleton
    fun provideCacheManager(
        musicUrlCacheDao: MusicUrlCacheDao
    ): CacheManager {
        return CacheManager(musicUrlCacheDao)
    }
    
    /**
     * 提供LxMusicStrategy实例
     */
    @Provides
    @Singleton
    fun provideLxMusicStrategy(
        cacheManager: CacheManager
    ): LxMusicStrategy {
        return LxMusicStrategy(cacheManager)
    }
    
    /**
     * 提供CustomApiStrategy实例
     */
    @Provides
    @Singleton
    fun provideCustomApiStrategy(
        cacheManager: CacheManager,
        apiService: ApiService
    ): CustomApiStrategy {
        return CustomApiStrategy(cacheManager, apiService)
    }
    
    /**
     * 提供GDMusicStrategy实例
     */
    @Provides
    @Singleton
    fun provideGDMusicStrategy(
        cacheManager: CacheManager,
        gdStudioResolver: GDStudioResolver
    ): GDMusicStrategy {
        return GDMusicStrategy(cacheManager, gdStudioResolver)
    }
    
    /**
     * 提供UnblockMusicStrategy实例
     */
    @Provides
    @Singleton
    fun provideUnblockMusicStrategy(
        cacheManager: CacheManager,
        apiService: ApiService
    ): UnblockMusicStrategy {
        return UnblockMusicStrategy(cacheManager, apiService)
    }
    
    /**
     * 提供所有策略列表
     */
    @Provides
    @Singleton
    fun provideStrategies(
        lxMusicStrategy: LxMusicStrategy,
        customApiStrategy: CustomApiStrategy,
        gdMusicStrategy: GDMusicStrategy,
        unblockMusicStrategy: UnblockMusicStrategy
    ): List<MusicSourceStrategy> {
        return listOf(
            lxMusicStrategy,
            customApiStrategy,
            gdMusicStrategy,
            unblockMusicStrategy
        )
    }
    
    /**
     * 提供MusicSourceStrategyFactory实例
     */
    @Provides
    @Singleton
    fun provideMusicSourceStrategyFactory(
        strategies: List<@JvmSuppressWildcards MusicSourceStrategy>
    ): MusicSourceStrategyFactory {
        return MusicSourceStrategyFactory(strategies)
    }
    
    /**
     * 提供MusicParser实例
     */
    @Provides
    @Singleton
    fun provideMusicParser(
        cacheManager: CacheManager,
        strategyFactory: MusicSourceStrategyFactory,
        apiService: ApiService,
        @ApplicationContext context: Context
    ): MusicParser {
        return MusicParser(cacheManager, strategyFactory, apiService, context)
    }
}