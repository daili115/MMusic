package com.alger.music.download

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.alger.music.MainActivity
import com.alger.music.MusicApplication
import com.alger.music.R
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 下载通知管理类
 * 用于管理下载进度、完成、失败等通知
 */
@Singleton
class DownloadNotification @Inject constructor(
    private val context: Context
) {
    private val notificationManager: NotificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    // 下载进度通知ID映射
    private val progressNotificationIds = mutableMapOf<String, Int>()
    private var nextNotificationId = NOTIFICATION_ID_START

    init {
        createNotificationChannel()
    }

    /**
     * 创建通知渠道
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // 下载进度通知渠道
            val progressChannel = NotificationChannel(
                CHANNEL_DOWNLOAD_PROGRESS,
                context.getString(R.string.notification_channel_download),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = context.getString(R.string.notification_channel_download_desc)
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }

            // 下载完成通知渠道
            val completeChannel = NotificationChannel(
                CHANNEL_DOWNLOAD_COMPLETE,
                context.getString(R.string.notification_channel_download_complete),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_channel_download_complete_desc)
                setShowBadge(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }

            // 下载失败通知渠道
            val errorChannel = NotificationChannel(
                CHANNEL_DOWNLOAD_ERROR,
                context.getString(R.string.notification_channel_download_error),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_download_error_desc)
                setShowBadge(true)
                enableVibration(true)
            }

            notificationManager.createNotificationChannels(
                listOf(progressChannel, completeChannel, errorChannel)
            )
        }
    }

    /**
     * 获取或创建通知ID
     */
    private fun getOrCreateNotificationId(downloadId: String): Int {
        return progressNotificationIds.getOrPut(downloadId) {
            nextNotificationId++
        }
    }

    /**
     * 显示下载进度通知
     */
    fun showProgressNotification(progress: DownloadProgress) {
        val notificationId = getOrCreateNotificationId(progress.downloadId)
        val notification = createProgressNotification(progress)
        notificationManager.notify(notificationId, notification)
    }

    /**
     * 更新下载进度通知
     */
    fun updateProgressNotification(progress: DownloadProgress) {
        showProgressNotification(progress)
    }

    /**
     * 显示下载完成通知
     */
    fun showCompleteNotification(progress: DownloadProgress) {
        val notificationId = getOrCreateNotificationId(progress.downloadId)

        // 取消进度通知
        notificationManager.cancel(notificationId)

        // 显示完成通知
        val completeNotification = createCompleteNotification(progress)
        notificationManager.notify(notificationId, completeNotification)

        // 5秒后自动取消完成通知
        scheduleNotificationCancel(notificationId, 5000)
    }

    /**
     * 显示下载失败通知
     */
    fun showErrorNotification(progress: DownloadProgress) {
        val notificationId = getOrCreateNotificationId(progress.downloadId)

        // 取消进度通知
        notificationManager.cancel(notificationId)

        // 显示失败通知
        val errorNotification = createErrorNotification(progress)
        notificationManager.notify(notificationId, errorNotification)

        // 清理通知ID映射
        progressNotificationIds.remove(progress.downloadId)
    }

    /**
     * 显示批量下载进度通知
     */
    fun showBatchProgressNotification(batchProgress: BatchDownloadProgress) {
        val notification = createBatchProgressNotification(batchProgress)
        notificationManager.notify(NOTIFICATION_ID_BATCH, notification)
    }

    /**
     * 显示批量下载完成通知
     */
    fun showBatchCompleteNotification(batchProgress: BatchDownloadProgress) {
        // 取消批量进度通知
        notificationManager.cancel(NOTIFICATION_ID_BATCH)

        // 显示批量完成通知
        val notification = createBatchCompleteNotification(batchProgress)
        notificationManager.notify(NOTIFICATION_ID_BATCH, notification)

        // 5秒后自动取消
        scheduleNotificationCancel(NOTIFICATION_ID_BATCH, 5000)
    }

    /**
     * 取消下载通知
     */
    fun cancelNotification(downloadId: String) {
        val notificationId = progressNotificationIds.remove(downloadId)
        if (notificationId != null) {
            notificationManager.cancel(notificationId)
        }
    }

    /**
     * 取消所有下载通知
     */
    fun cancelAllNotifications() {
        progressNotificationIds.values.forEach { notificationManager.cancel(it) }
        progressNotificationIds.clear()
        notificationManager.cancel(NOTIFICATION_ID_BATCH)
    }

    /**
     * 创建下载进度通知
     */
    private fun createProgressNotification(progress: DownloadProgress): Notification {
        val intent = createDownloadIntent()
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, CHANNEL_DOWNLOAD_PROGRESS)
            .setSmallIcon(R.drawable.ic_download)
            .setContentTitle(progress.getDisplayName())
            .setContentText(
                context.getString(
                    R.string.download_progress_text,
                    progress.getFormattedDownloadedSize(),
                    progress.getFormattedFileSize(),
                    progress.progress
                )
            )
            .setProgress(100, progress.progress, false)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(pendingIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .build()
    }

    /**
     * 创建下载完成通知
     */
    private fun createCompleteNotification(progress: DownloadProgress): Notification {
        val intent = createDownloadIntent()
        val pendingIntent = PendingIntent.getActivity(
            context,
            1,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, CHANNEL_DOWNLOAD_COMPLETE)
            .setSmallIcon(R.drawable.ic_download_complete)
            .setContentTitle(context.getString(R.string.download_complete_title))
            .setContentText(progress.getDisplayName())
            .setOngoing(false)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
    }

    /**
     * 创建下载失败通知
     */
    private fun createErrorNotification(progress: DownloadProgress): Notification {
        val intent = createDownloadIntent()
        val pendingIntent = PendingIntent.getActivity(
            context,
            2,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, CHANNEL_DOWNLOAD_ERROR)
            .setSmallIcon(R.drawable.ic_download_error)
            .setContentTitle(context.getString(R.string.download_failed_title))
            .setContentText(
                context.getString(
                    R.string.download_failed_text,
                    progress.getDisplayName(),
                    progress.error ?: context.getString(R.string.download_error_unknown)
                )
            )
            .setOngoing(false)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
    }

    /**
     * 创建批量下载进度通知
     */
    private fun createBatchProgressNotification(batchProgress: BatchDownloadProgress): Notification {
        val intent = createDownloadIntent()
        val pendingIntent = PendingIntent.getActivity(
            context,
            3,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, CHANNEL_DOWNLOAD_PROGRESS)
            .setSmallIcon(R.drawable.ic_download)
            .setContentTitle(context.getString(R.string.download_batch_title))
            .setContentText(
                context.getString(
                    R.string.download_batch_progress,
                    batchProgress.completedSongs,
                    batchProgress.totalSongs
                )
            )
            .setProgress(100, batchProgress.getOverallProgress(), false)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(pendingIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .build()
    }

    /**
     * 创建批量下载完成通知
     */
    private fun createBatchCompleteNotification(batchProgress: BatchDownloadProgress): Notification {
        val intent = createDownloadIntent()
        val pendingIntent = PendingIntent.getActivity(
            context,
            4,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val successText = context.getString(
            R.string.download_batch_complete,
            batchProgress.completedSongs,
            batchProgress.totalSongs
        )
        val failedText = if (batchProgress.failedSongs > 0) {
            " ${context.getString(R.string.download_batch_failed, batchProgress.failedSongs)}"
        } else ""

        return NotificationCompat.Builder(context, CHANNEL_DOWNLOAD_COMPLETE)
            .setSmallIcon(R.drawable.ic_download_complete)
            .setContentTitle(context.getString(R.string.download_batch_complete_title))
            .setContentText(successText + failedText)
            .setOngoing(false)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
    }

    /**
     * 创建跳转到下载页面的Intent
     */
    private fun createDownloadIntent(): Intent {
        return Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("navigate_to", "download")
        }
    }

    /**
     * 安排通知取消
     */
    private fun scheduleNotificationCancel(notificationId: Int, delayMs: Long) {
        // 使用Handler延迟取消通知
        android.os.Handler(context.mainLooper).postDelayed({
            notificationManager.cancel(notificationId)
        }, delayMs)
    }

    companion object {
        // 通知渠道ID
        const val CHANNEL_DOWNLOAD_PROGRESS = "download_progress"
        const val CHANNEL_DOWNLOAD_COMPLETE = "download_complete"
        const val CHANNEL_DOWNLOAD_ERROR = "download_error"

        // 通知ID
        const val NOTIFICATION_ID_START = 2000
        const val NOTIFICATION_ID_BATCH = 3000
    }
}