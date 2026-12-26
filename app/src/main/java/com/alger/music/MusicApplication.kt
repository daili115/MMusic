package com.alger.music

import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.media3.common.util.UnstableApi
import androidx.work.Configuration
import androidx.work.WorkManager
import com.alger.music.data.network.NetworkConfig
import com.alger.music.util.AuthInitializer
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 音乐应用Application类
 * 使用Hilt进行依赖注入
 * 实现WorkManager配置提供者
 */
@HiltAndroidApp
@UnstableApi
class MusicApplication : Application(), Configuration.Provider {

    // 应用级协程作用域
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    @Inject
    lateinit var authInitializer: AuthInitializer

    @Inject
    lateinit var apiService: com.alger.music.data.network.ApiService

    override fun onCreate() {
        super.onCreate()

        // 初始化应用
        initApplication()
    }

    /**
     * WorkManager配置
     */
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setMinimumLoggingLevel(if (BuildConfig.DEBUG) android.util.Log.DEBUG else android.util.Log.INFO)
            .build()

    /**
     * 初始化应用
     */
    private fun initApplication() {
        // 创建通知渠道
        createNotificationChannels()

        // 配置网络模块
        configureNetwork()

        // 恢复登录状态（Cookie持久化）
        applicationScope.launch {
            authInitializer.restore()
        }

        // 启动时预热网易云匿名 token（MUSIC_A）与连接，
        // 避免首次点击播放时额外增加一次注册握手导致迟迟不出声
        applicationScope.launch {
            try {
                apiService.getLoginStatus()
            } catch (_: Exception) {
                // 预热失败不影响使用，后续请求会自动重试
            }
        }
    }

    /**
     * 创建通知渠道
     */
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            
            // 播放控制通知渠道
            val playbackChannel = NotificationChannel(
                CHANNEL_PLAYBACK,
                getString(R.string.notification_channel_playback),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notification_channel_playback_desc)
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            
            // 下载通知渠道
            val downloadChannel = NotificationChannel(
                CHANNEL_DOWNLOAD,
                getString(R.string.notification_channel_download),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = getString(R.string.notification_channel_download_desc)
                setShowBadge(true)
            }
            
            // 错误通知渠道
            val errorChannel = NotificationChannel(
                CHANNEL_ERROR,
                getString(R.string.notification_channel_error),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = getString(R.string.notification_channel_error_desc)
                setShowBadge(true)
                enableVibration(true)
            }
            
            // 注册通知渠道
            notificationManager.createNotificationChannels(
                listOf(playbackChannel, downloadChannel, errorChannel)
            )
        }
    }

    /**
     * 配置网络模块
     */
    private fun configureNetwork() {
        // 配置网络日志
        NetworkConfig.isNetworkLogEnabled = BuildConfig.DEBUG
        
        // 配置超时时间
        NetworkConfig.connectTimeout = 30L
        NetworkConfig.readTimeout = 30L
        NetworkConfig.writeTimeout = 30L
        
        // 配置缓存
        NetworkConfig.isCacheEnabled = true
    }

    /**
     * 初始化其他模块
     */
    private fun initOtherModules() {
        // TODO: 初始化其他需要的模块
        // 例如：图片加载库、日志系统、崩溃报告系统等
    }

    override fun onTerminate() {
        super.onTerminate()
        
        // 取消所有协程
        applicationScope.cancel()
    }

    companion object {
        // 通知渠道ID
        const val CHANNEL_PLAYBACK = "music_playback"
        const val CHANNEL_DOWNLOAD = "music_download"
        const val CHANNEL_ERROR = "music_error"
        
        /**
         * 获取Application实例
         */
        fun getInstance(context: Context): MusicApplication {
            return context.applicationContext as MusicApplication
        }
    }
}