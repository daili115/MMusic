package com.alger.music.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 下载状态枚举
 */
enum class DownloadStatus {
    PENDING,
    DOWNLOADING,
    PAUSED,
    COMPLETED,
    ERROR,
    CANCELLED
}

/**
 * 下载信息
 */
@Parcelize
data class DownloadInfo(
    val id: Long = 0,
    val songId: Long = 0,
    val songName: String = "",
    val artistName: String = "",
    val albumName: String? = null,
    val coverUrl: String? = null,
    val url: String? = null,
    val localPath: String? = null,
    val progress: Int = 0,
    val status: DownloadStatus = DownloadStatus.PENDING,
    val downloadTime: Long = 0,
    val fileSize: Long = 0,
    val downloadedSize: Long = 0,
    val errorMessage: String? = null,
    val duration: Long = 0,
    val bitrate: Int = 0,
    val format: String? = null
) : Parcelable {

    /**
     * 获取格式化的文件大小
     */
    fun getFormattedFileSize(): String {
        return when {
            fileSize >= 1024 * 1024 * 1024 -> String.format("%.2f GB", fileSize / (1024.0 * 1024 * 1024))
            fileSize >= 1024 * 1024 -> String.format("%.2f MB", fileSize / (1024.0 * 1024))
            fileSize >= 1024 -> String.format("%.2f KB", fileSize / 1024.0)
            else -> "$fileSize B"
        }
    }

    /**
     * 获取格式化的下载速度
     */
    fun getFormattedDownloadedSize(): String {
        return when {
            downloadedSize >= 1024 * 1024 * 1024 -> String.format("%.2f GB", downloadedSize / (1024.0 * 1024 * 1024))
            downloadedSize >= 1024 * 1024 -> String.format("%.2f MB", downloadedSize / (1024.0 * 1024))
            downloadedSize >= 1024 -> String.format("%.2f KB", downloadedSize / 1024.0)
            else -> "$downloadedSize B"
        }
    }
}