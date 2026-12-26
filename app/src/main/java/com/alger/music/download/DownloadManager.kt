package com.alger.music.download

import android.content.Context
import androidx.work.*
import com.alger.music.data.network.ApiService
import com.alger.music.data.parser.GDStudioResolver
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * 下载管理器
 * 使用WorkManager管理下载任务
 * 支持后台下载、暂停/恢复、取消、批量下载
 */
@Singleton
class DownloadManager @Inject constructor(
    private val context: Context,
    private val workManager: WorkManager,
    private val downloadRepository: DownloadRepository,
    private val downloadNotification: DownloadNotification,
    private val apiService: ApiService,
    private val gdStudioResolver: GDStudioResolver,
    @Named("downloadOkHttpClient") private val okHttpClient: OkHttpClient
) {
    // 活跃下载任务映射
    private val activeDownloads = mutableMapOf<String, WorkInfo>()

    // 批量下载任务映射
    private val batchDownloads = mutableMapOf<String, MutableList<String>>()

    /**
     * 下载单首歌曲
     * @param songId 歌曲ID
     * @param songName 歌曲名称
     * @param artistName 歌手名称
     * @param albumName 专辑名称（可选）
     * @param coverUrl 封面URL（可选）
     * @return 下载任务ID
     */
    suspend fun downloadSong(
        songId: Long,
        songName: String,
        artistName: String?,
        albumName: String? = null,
        coverUrl: String? = null
    ): String {
        // 获取歌曲下载URL：网易云只返回试听片段(freeTrialInfo)时改用 GD 音乐台完整音源
        val musicUrlData = apiService.getMusicUrl(songId)
        val neteaseUrl = musicUrlData.data?.url
        val musicUrl = if (
            musicUrlData.isSuccess &&
            !neteaseUrl.isNullOrEmpty() &&
            musicUrlData.data?.freeTrialInfo == null
        ) {
            neteaseUrl
        } else {
            gdStudioResolver.resolve(songId, "exhigh")?.url
        }

        if (musicUrl.isNullOrEmpty()) {
            throw Exception("无法获取歌曲下载链接")
        }

        // 创建下载任务
        val downloadId = UUID.randomUUID().toString()
        val filePath = getMusicFilePath(songName, artistName)

        val inputData = workDataOf(
            DownloadWorker.KEY_DOWNLOAD_ID to downloadId,
            DownloadWorker.KEY_SONG_ID to songId.toString(),
            DownloadWorker.KEY_SONG_NAME to songName,
            DownloadWorker.KEY_ARTIST_NAME to artistName,
            DownloadWorker.KEY_ALBUM_NAME to albumName,
            DownloadWorker.KEY_COVER_URL to coverUrl,
            DownloadWorker.KEY_URL to musicUrl,
            DownloadWorker.KEY_FILE_PATH to filePath,
            DownloadWorker.KEY_IS_LYRIC to false
        )

        // 创建下载请求
        val downloadRequest = OneTimeWorkRequestBuilder<DownloadWorker>()
            .setInputData(inputData)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(
                BackoffPolicy.LINEAR,
                WorkRequest.MIN_BACKOFF_MILLIS,
                TimeUnit.MILLISECONDS
            )
            .build()

        // 提交下载任务
        workManager.enqueue(downloadRequest)

        // 监听下载进度
        observeDownloadProgress(downloadRequest.id.toString(), downloadId)

        return downloadId
    }

    /**
     * 批量下载歌曲
     * @param songs 歌曲列表
     * @return 批量下载ID
     */
    suspend fun batchDownloadSongs(
        songs: List<SongDownloadRequest>
    ): String {
        val batchId = UUID.randomUUID().toString()
        val downloadIds = mutableListOf<String>()

        // 创建所有下载任务
        songs.forEach { song ->
            try {
                val downloadId = downloadSong(
                    songId = song.songId,
                    songName = song.songName,
                    artistName = song.artistName,
                    albumName = song.albumName,
                    coverUrl = song.coverUrl
                )
                downloadIds.add(downloadId)
            } catch (e: Exception) {
                // 单个歌曲下载失败不影响整体批量下载
                e.printStackTrace()
            }
        }

        // 记录批量下载
        batchDownloads[batchId] = downloadIds

        // 监听批量下载进度
        observeBatchProgress(batchId, downloadIds)

        return batchId
    }

    /**
     * 下载歌词文件
     * @param songId 歌曲ID
     * @param songName 歌曲名称
     * @param artistName 歌手名称
     * @return 下载任务ID
     */
    suspend fun downloadLyric(
        songId: Long,
        songName: String,
        artistName: String?
    ): String {
        // 获取歌词
        val lyricData = apiService.getMusicLrc(songId)
        val lyricContent = lyricData.data?.lrc?.lyric

        if (lyricContent.isNullOrEmpty()) {
            throw Exception("该歌曲没有歌词")
        }

        // 合并翻译歌词（如果有）
        val translationLyric = lyricData.data?.tlyric?.lyric
        val mergedLyric = if (!translationLyric.isNullOrEmpty()) {
            mergeLrcWithTranslation(lyricContent, translationLyric)
        } else {
            lyricContent
        }

        // 创建下载任务
        val downloadId = UUID.randomUUID().toString()
        val filePath = getLyricFilePath(songName, artistName)

        val inputData = workDataOf(
            DownloadWorker.KEY_DOWNLOAD_ID to downloadId,
            DownloadWorker.KEY_SONG_ID to songId.toString(),
            DownloadWorker.KEY_SONG_NAME to songName,
            DownloadWorker.KEY_ARTIST_NAME to artistName,
            DownloadWorker.KEY_URL to "",
            DownloadWorker.KEY_FILE_PATH to filePath,
            DownloadWorker.KEY_IS_LYRIC to true,
            DownloadWorker.KEY_LYRIC_CONTENT to mergedLyric
        )

        // 创建下载请求
        val downloadRequest = OneTimeWorkRequestBuilder<DownloadWorker>()
            .setInputData(inputData)
            .build()

        // 提交下载任务
        workManager.enqueue(downloadRequest)

        // 监听下载进度
        observeDownloadProgress(downloadRequest.id.toString(), downloadId)

        return downloadId
    }

    /**
     * 暂停下载
     * @param downloadId 下载任务ID
     */
    suspend fun pauseDownload(downloadId: String) {
        val workInfo = activeDownloads[downloadId]
        if (workInfo != null && workInfo.state == WorkInfo.State.RUNNING) {
            // 更新状态为暂停
            downloadRepository.updateStatus(downloadId, DownloadStatus.PAUSED)
            // 取消Worker任务
            workManager.cancelWorkById(workInfo.id)
        }
    }

    /**
     * 恢复下载
     * @param downloadId 下载任务ID
     */
    suspend fun resumeDownload(downloadId: String) {
        val progress = downloadRepository.getDownload(downloadId)
        if (progress != null && progress.isPaused()) {
            // 重新创建下载任务
            val inputData = workDataOf(
                DownloadWorker.KEY_DOWNLOAD_ID to downloadId,
                DownloadWorker.KEY_SONG_ID to progress.songId,
                DownloadWorker.KEY_SONG_NAME to progress.songName,
                DownloadWorker.KEY_ARTIST_NAME to progress.artistName,
                DownloadWorker.KEY_ALBUM_NAME to progress.albumName,
                DownloadWorker.KEY_COVER_URL to progress.coverUrl,
                DownloadWorker.KEY_URL to progress.url,
                DownloadWorker.KEY_FILE_PATH to progress.filePath,
                DownloadWorker.KEY_IS_LYRIC to progress.isLyric
            )

            val downloadRequest = OneTimeWorkRequestBuilder<DownloadWorker>()
                .setInputData(inputData)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()

            workManager.enqueue(downloadRequest)

            // 更新状态为下载中
            downloadRepository.updateStatus(downloadId, DownloadStatus.DOWNLOADING)

            // 监听下载进度
            observeDownloadProgress(downloadRequest.id.toString(), downloadId)
        }
    }

    /**
     * 取消下载
     * @param downloadId 下载任务ID
     */
    suspend fun cancelDownload(downloadId: String) {
        val workInfo = activeDownloads[downloadId]
        if (workInfo != null) {
            // 取消Worker任务
            workManager.cancelWorkById(workInfo.id)

            // 更新状态为已取消
            downloadRepository.updateStatus(downloadId, DownloadStatus.CANCELLED)

            // 取消通知
            downloadNotification.cancelNotification(downloadId)

            // 移除活跃下载记录
            activeDownloads.remove(downloadId)
        }
    }

    /**
     * 取消批量下载
     * @param batchId 批量下载ID
     */
    suspend fun cancelBatchDownload(batchId: String) {
        val downloadIds = batchDownloads[batchId]
        if (downloadIds != null) {
            // 取消所有子下载任务
            downloadIds.forEach { downloadId ->
                cancelDownload(downloadId)
            }

            // 移除批量下载记录
            batchDownloads.remove(batchId)

            // 取消批量通知
            downloadNotification.cancelNotification(batchId)
        }
    }

    /**
     * 重试下载
     * @param downloadId 下载任务ID
     */
    suspend fun retryDownload(downloadId: String) {
        val progress = downloadRepository.getDownload(downloadId)
        if (progress != null && progress.canRetry()) {
            // 重置重试计数
            val newProgress = progress.copy(
                retryCount = progress.retryCount + 1,
                status = DownloadStatus.PENDING
            )
            downloadRepository.updateDownload(newProgress)

            // 重新创建下载任务
            val inputData = workDataOf(
                DownloadWorker.KEY_DOWNLOAD_ID to downloadId,
                DownloadWorker.KEY_SONG_ID to progress.songId,
                DownloadWorker.KEY_SONG_NAME to progress.songName,
                DownloadWorker.KEY_ARTIST_NAME to progress.artistName,
                DownloadWorker.KEY_ALBUM_NAME to progress.albumName,
                DownloadWorker.KEY_COVER_URL to progress.coverUrl,
                DownloadWorker.KEY_URL to progress.url,
                DownloadWorker.KEY_FILE_PATH to progress.filePath,
                DownloadWorker.KEY_IS_LYRIC to progress.isLyric
            )

            val downloadRequest = OneTimeWorkRequestBuilder<DownloadWorker>()
                .setInputData(inputData)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()

            workManager.enqueue(downloadRequest)
            observeDownloadProgress(downloadRequest.id.toString(), downloadId)
        }
    }

    /**
     * 获取下载进度流
     * @param downloadId 下载任务ID
     */
    fun getDownloadProgressFlow(downloadId: String): Flow<DownloadProgress?> {
        return flow { emit(downloadRepository.getDownload(downloadId)) }
    }

    /**
     * 获取所有下载进度流
     */
    fun getAllDownloadsFlow(): Flow<List<DownloadProgress>> {
        return downloadRepository.getAllDownloadsFlow()
    }

    /**
     * 获取活跃下载流
     */
    fun getActiveDownloadsFlow(): Flow<List<DownloadProgress>> {
        return downloadRepository.getActiveDownloadsFlow()
    }

    /**
     * 获取已完成下载流
     */
    fun getCompletedDownloadsFlow(): Flow<List<DownloadProgress>> {
        return downloadRepository.getCompletedDownloadsFlow()
    }

    /**
     * 获取批量下载进度流
     * @param batchId 批量下载ID
     */
    fun getBatchProgressFlow(batchId: String): Flow<BatchDownloadProgress> {
        val downloadIds = batchDownloads[batchId] ?: emptyList()

        return downloadRepository.getAllDownloadsFlow().map { downloads ->
            val batchDownloads = downloads.filter { it.downloadId in downloadIds }
            val completed = batchDownloads.count { it.isCompleted() }
            val failed = batchDownloads.count { it.isFailed() }
            val downloading = batchDownloads.count { it.isDownloading() }
            val pending = batchDownloads.count { it.status == DownloadStatus.PENDING }

            BatchDownloadProgress(
                batchId = batchId,
                totalSongs = downloadIds.size,
                completedSongs = completed,
                failedSongs = failed,
                downloadingSongs = downloading,
                pendingSongs = pending,
                downloads = batchDownloads
            )
        }
    }

    /**
     * 删除下载记录
     * @param downloadId 下载任务ID
     */
    suspend fun deleteDownloadRecord(downloadId: String) {
        downloadRepository.deleteDownload(downloadId)
        activeDownloads.remove(downloadId)
    }

    /**
     * 清空所有下载记录
     */
    suspend fun clearAllDownloads() {
        downloadRepository.clearAllDownloads()
        activeDownloads.clear()
        batchDownloads.clear()
        downloadNotification.cancelAllNotifications()
    }

    /**
     * 检查歌曲是否已下载
     * @param songId 歌曲ID
     */
    suspend fun isSongDownloaded(songId: Long): Boolean {
        return downloadRepository.isSongDownloaded(songId.toString())
    }

    /**
     * 监听下载进度
     */
    private fun observeDownloadProgress(workId: String, downloadId: String) {
        workManager.getWorkInfoByIdLiveData(UUID.fromString(workId))
            .observeForever { workInfo ->
                if (workInfo != null) {
                    activeDownloads[downloadId] = workInfo

                    // 根据状态处理
                    when (workInfo.state) {
                        WorkInfo.State.SUCCEEDED -> {
                            activeDownloads.remove(downloadId)
                        }
                        WorkInfo.State.FAILED -> {
                            activeDownloads.remove(downloadId)
                        }
                        WorkInfo.State.CANCELLED -> {
                            activeDownloads.remove(downloadId)
                        }
                        else -> {
                            // RUNNING or ENQUEUED
                        }
                    }
                }
            }
    }

    /**
     * 监听批量下载进度
     */
    private fun observeBatchProgress(batchId: String, downloadIds: List<String>) {
        // 定期检查批量下载进度
        GlobalScope.launch {
            getBatchProgressFlow(batchId).collect { batchProgress ->
                if (batchProgress.hasActiveDownloads()) {
                    downloadNotification.showBatchProgressNotification(batchProgress)
                } else if (batchProgress.isAllCompleted()) {
                    downloadNotification.showBatchCompleteNotification(batchProgress)
                    batchDownloads.remove(batchId)
                }
            }
        }
    }

    /**
     * 获取音乐文件路径
     */
    private fun getMusicFilePath(songName: String, artistName: String?): String {
        val downloadDir = context.getExternalFilesDir("music") ?: context.filesDir
        val fileName = "${songName} - ${artistName ?: "未知歌手"}.mp3"
        return "${downloadDir.absolutePath}/downloads/$fileName"
    }

    /**
     * 获取歌词文件路径
     */
    private fun getLyricFilePath(songName: String, artistName: String?): String {
        val downloadDir = context.getExternalFilesDir("music") ?: context.filesDir
        val fileName = "${songName} - ${artistName ?: "未知歌手"}.lrc"
        return "${downloadDir.absolutePath}/downloads/$fileName"
    }

    /**
     * 合并原文歌词和翻译歌词
     */
    private fun mergeLrcWithTranslation(originalText: String, translationText: String): String {
        val originalMap = parseLrcText(originalText)
        val translationMap = parseLrcText(translationText)

        val mergedLines = mutableListOf<String>()

        for ((timeTag, content) in originalMap.entries) {
            mergedLines.add("$timeTag$content")
            val translated = translationMap[timeTag]
            if (translated != null) {
                mergedLines.add("$timeTag$translated")
            }
        }

        // 按时间排序
        mergedLines.sortBy { line ->
            val timeTag = Regex("\\[\\d{2}:\\d{2}(\\.\\d{1,3})?\\]").find(line)?.value ?: ""
            timeTag
        }

        return mergedLines.joinToString("\n")
    }

    /**
     * 解析LRC文本为Map
     */
    private fun parseLrcText(text: String): Map<String, String> {
        val map = mutableMapOf<String, String>()
        for (line in text.split("\n")) {
            val tags = Regex("\\[\\d{2}:\\d{2}(\\.\\d{1,3})?\\]").findAll(line).map { it.value }.toList()
            if (tags.isEmpty()) continue

            val content = line.replace(Regex("\\[\\d{2}:\\d{2}(\\.\\d{1,3})?\\]"), "").trim()
            if (content.isEmpty()) continue

            for (tag in tags) {
                map[tag] = content
            }
        }
        return map
    }
}

/**
 * 歌曲下载请求
 */
data class SongDownloadRequest(
    val songId: Long,
    val songName: String,
    val artistName: String?,
    val albumName: String? = null,
    val coverUrl: String? = null
)