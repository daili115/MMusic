package com.alger.music.player

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt播放器模块
 * 提供ExoPlayer实例和MusicPlayer实例
 */
@Module
@InstallIn(SingletonComponent::class)
@UnstableApi
object PlayerModule {

    /**
     * 提供数据源工厂
     * @param context 应用上下文
     * @return DataSource.Factory
     */
    @Provides
    @Singleton
    fun provideDataSourceFactory(
        @ApplicationContext context: Context
    ): DataSource.Factory {
        return DefaultDataSource.Factory(
            context,
            DefaultHttpDataSource.Factory()
                .setAllowCrossProtocolRedirects(true)
                .setConnectTimeoutMs(15000)
                .setReadTimeoutMs(15000)
        )
    }

    /**
     * 提供ExoPlayer实例
     * @param context 应用上下文
     * @param dataSourceFactory 数据源工厂
     * @return ExoPlayer
     */
    @Provides
    @Singleton
    fun provideExoPlayer(
        @ApplicationContext context: Context,
        dataSourceFactory: DataSource.Factory
    ): ExoPlayer {
        return ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .build()
    }

    /**
     * 提供MusicPlayer实例
     * @param context 应用上下文
     * @param exoPlayer ExoPlayer实例
     * @return MusicPlayer
     */
    @Provides
    @Singleton
    @UnstableApi
    fun provideMusicPlayer(
        @ApplicationContext context: Context,
        exoPlayer: ExoPlayer
    ): MusicPlayer {
        return MusicPlayer.getInstance(context, exoPlayer)
    }

    /**
     * 提供音频焦点管理器
     * @param context 应用上下文
     * @return AudioFocusManager
     */
    @Provides
    @Singleton
    fun provideAudioFocusManager(
        @ApplicationContext context: Context
    ): AudioFocusManager {
        return AudioFocusManager(context)
    }

    /**
     * 提供MediaSession管理器
     * @param context 应用上下文
     * @param exoPlayer ExoPlayer实例
     * @return MediaSessionManager
     */
    @Provides
    @Singleton
    fun provideMediaSessionManager(
        @ApplicationContext context: Context,
        exoPlayer: ExoPlayer
    ): MediaSessionManager {
        return MediaSessionManager(context, exoPlayer)
    }
}