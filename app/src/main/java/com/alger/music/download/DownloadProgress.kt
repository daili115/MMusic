package com.alger.music.download

/**
 * 下载状态枚举
 */
enum class DownloadStatus {
    PENDING,      // 等待下载
    DOWNLOADING,  // 正在下载
    PAUSED,       // 已暂停
    COMPLETED,    // 已完成
    FAILED,       // 下载失败
    CANCELLED     // 已取消
}

/**
 * 下载进度数据类
 * 用于跟踪单个下载任务的状态和进度
 */
data class DownloadProgress(
    val downloadId: String,           // 下载任务唯一ID
    val songId: String,               // 歌曲ID
    val songName: String,             // 歌曲名称
    val artistName: String?,          // 歌手名称
    val albumName: String? = null,    // 专辑名称
    val coverUrl: String? = null,     // 封面图片URL
    val progress: Int = 0,            // 下载进度 (0-100)
    val downloadedBytes: Long = 0,    // 已下载字节数
    val totalBytes: Long = 0,         // 总字节数
    val status: DownloadStatus = DownloadStatus.PENDING,  // 下载状态
    val speed: Long = 0,              // 下载速度 (bytes/s)
    val error: String? = null,        // 错误信息
    val filePath: String? = null,     // 本地文件路径
    val url: String? = null,          // 下载URL
    val retryCount: Int = 0,          // 重试次数
    val downloadTime: Long = 0,       // 下载时间戳
    val isLyric: Boolean = false      // 是否是歌词文件
) {
    /**
     * 获取格式化的文件大小
     */
    fun getFormattedFileSize(): String {
        return formatBytes(totalBytes)
    }

    /**
     * 获取格式化的已下载大小
     */
    fun getFormattedDownloadedSize(): String {
        return formatBytes(downloadedBytes)
    }

    /**
     * 获取格式化的下载速度
     */
    fun getFormattedSpeed(): String {
        return "${formatBytes(speed)}/s"
    }

    /**
     * 格式化字节大小
     */
    private fun formatBytes(bytes: Long): String {
        return when {
            bytes >= 1024 * 1024 * 1024 -> String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024))
            bytes >= 1024 * 1024 -> String.format("%.2f MB", bytes / (1024.0 * 1024))
            bytes >= 1024 -> String.format("%.2f KB", bytes / 1024.0)
            bytes > 0 -> "$bytes B"
            else -> "未知"
        }
    }

    /**
     * 获取显示名称
     */
    fun getDisplayName(): String {
        val artist = artistName ?: "未知歌手"
        return "$songName - $artist"
    }

    /**
     * 是否可以重试
     */
    fun canRetry(): Boolean {
        return status == DownloadStatus.FAILED && retryCount < MAX_RETRY_COUNT
    }

    /**
     * 是否正在下载
     */
    fun isDownloading(): Boolean {
        return status == DownloadStatus.DOWNLOADING || status == DownloadStatus.PENDING
    }

    /**
     * 是否已完成
     */
    fun isCompleted(): Boolean {
        return status == DownloadStatus.COMPLETED
    }

    /**
     * 是否失败
     */
    fun isFailed(): Boolean {
        return status == DownloadStatus.FAILED
    }

    /**
     * 是否已暂停
     */
    fun isPaused(): Boolean {
        return status == DownloadStatus.PAUSED
    }

    /**
     * 是否已取消
     */
    fun isCancelled(): Boolean {
        return status == DownloadStatus.CANCELLED
    }

    companion object {
        const val MAX_RETRY_COUNT = 3  // 最大重试次数
    }
}

/**
 * 批量下载进度
 */
data class BatchDownloadProgress(
    val batchId: String,              // 批量下载ID
    val totalSongs: Int,              // 总歌曲数
    val completedSongs: Int = 0,      // 已完成歌曲数
    val failedSongs: Int = 0,         // 失败歌曲数
    val downloadingSongs: Int = 0,    // 正在下载歌曲数
    val pendingSongs: Int = 0,        // 等待下载歌曲数
    val downloads: List<DownloadProgress> = emptyList()  // 下载列表
) {
    /**
     * 获取整体进度
     */
    fun getOverallProgress(): Int {
        if (totalSongs == 0) return 0
        return (completedSongs * 100) / totalSongs
    }

    /**
     * 是否全部完成
     */
    fun isAllCompleted(): Boolean {
        return completedSongs + failedSongs == totalSongs
    }

    /**
     * 是否有正在下载的任务
     */
    fun hasActiveDownloads(): Boolean {
        return downloadingSongs > 0 || pendingSongs > 0
    }
}