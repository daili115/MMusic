package com.alger.music.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.alger.music.MusicApplication
import com.alger.music.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

/**
 * 下载服务
 * 用于后台下载歌曲
 */
class DownloadService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var notificationManager: NotificationManager? = null

    override fun onCreate() {
        super.onCreate()
        
        // 获取通知管理器
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        // 创建通知渠道
        createNotificationChannel()
        
        // 启动前台服务
        startForeground()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // 处理下载任务
        handleDownloadTask(intent)
        
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        // 取消所有协程
        serviceScope.cancel()
        
        // 停止前台服务
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        
        super.onDestroy()
    }

    /**
     * 创建通知渠道
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                MusicApplication.CHANNEL_DOWNLOAD,
                getString(R.string.notification_channel_download),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = getString(R.string.notification_channel_download_desc)
                setShowBadge(true)
            }
            
            notificationManager?.createNotificationChannel(channel)
        }
    }

    /**
     * 启动前台服务
     */
    private fun startForeground() {
        val notification = createDownloadNotification(
            getString(R.string.download_waiting),
            0
        )
        
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            notification,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            } else {
                0
            }
        )
    }

    /**
     * 处理下载任务
     */
    private fun handleDownloadTask(intent: Intent?) {
        // TODO: 实现下载任务处理逻辑
        // 从intent中获取下载任务信息
        // 执行下载操作
        // 更新通知进度
    }

    /**
     * 创建下载通知
     */
    private fun createDownloadNotification(title: String, progress: Int): Notification {
        return NotificationCompat.Builder(this, MusicApplication.CHANNEL_DOWNLOAD)
            .setSmallIcon(R.drawable.ic_music)
            .setContentTitle(title)
            .setContentText(getString(R.string.download_progress, progress))
            .setProgress(100, progress, false)
            .setOngoing(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
    }

    /**
     * 更新下载进度
     */
    fun updateProgress(title: String, progress: Int) {
        val notification = createDownloadNotification(title, progress)
        notificationManager?.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        private const val NOTIFICATION_ID = 1001
        
        /**
         * 启动下载服务
         */
        fun start(context: Context) {
            val intent = Intent(context, DownloadService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
        
        /**
         * 停止下载服务
         */
        fun stop(context: Context) {
            val intent = Intent(context, DownloadService::class.java)
            context.stopService(intent)
        }
    }
}