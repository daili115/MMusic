package com.alger.music.download

import android.content.Context
import androidx.work.WorkManager
import com.alger.music.data.database.daos.DownloadDao
import com.alger.music.data.network.ApiService
import com.alger.music.data.parser.GDStudioResolver
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

/**
 * Hilt下载模块
 * 提供下载相关的依赖注入配置
 */
@Module
@InstallIn(SingletonComponent::class)
object DownloadModule {

    /**
     * 提供下载通知管理器
     */
    @Provides
    @Singleton
    fun provideDownloadNotification(
        @ApplicationContext context: Context
    ): DownloadNotification {
        return DownloadNotification(context)
    }

    /**
     * 提供下载数据仓库
     */
    @Provides
    @Singleton
    fun provideDownloadRepository(
        downloadDao: DownloadDao
    ): DownloadRepository {
        return DownloadRepository(downloadDao)
    }

    /**
     * 提供下载专用的OkHttpClient
     * 配置适合下载的HTTP客户端（更长的超时时间）
     */
    @Provides
    @Singleton
    @Named("downloadOkHttpClient")
    fun provideDownloadOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(120, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .retryOnConnectionFailure(true)
            .build()
    }

    /**
     * 提供WorkManager实例
     * 使用已通过Application.Configuration.Provider初始化的WorkManager
     */
    @Provides
    @Singleton
    fun provideWorkManager(
        @ApplicationContext context: Context
    ): WorkManager {
        // WorkManager已通过Application的Configuration.Provider初始化
        return WorkManager.getInstance(context)
    }

    /**
     * 提供下载管理器
     */
    @Provides
    @Singleton
    fun provideDownloadManager(
        @ApplicationContext context: Context,
        workManager: WorkManager,
        downloadRepository: DownloadRepository,
        downloadNotification: DownloadNotification,
        downloadOkHttpClient: OkHttpClient,
        apiService: ApiService,
        gdStudioResolver: GDStudioResolver
    ): DownloadManager {
        return DownloadManager(
            context = context,
            workManager = workManager,
            downloadRepository = downloadRepository,
            downloadNotification = downloadNotification,
            apiService = apiService,
            gdStudioResolver = gdStudioResolver,
            okHttpClient = downloadOkHttpClient
        )
    }
}