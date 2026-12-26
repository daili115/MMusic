package com.alger.music.download

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * 下载Worker
 * 使用WorkManager执行后台下载任务
 * 支持进度更新、失败重试（最多3次）
 */
@HiltWorker
class DownloadWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted private val workerParams: WorkerParameters,
    private val downloadRepository: DownloadRepository,
    private val downloadNotification: DownloadNotification,
    private val okHttpClient: OkHttpClient
) : CoroutineWorker(context, workerParams) {

    companion object {
        // Worker输入参数键
        const val KEY_DOWNLOAD_ID = "download_id"
        const val KEY_SONG_ID = "song_id"
        const val KEY_SONG_NAME = "song_name"
        const val KEY_ARTIST_NAME = "artist_name"
        const val KEY_ALBUM_NAME = "album_name"
        const val KEY_COVER_URL = "cover_url"
        const val KEY_URL = "url"
        const val KEY_FILE_PATH = "file_path"
        const val KEY_IS_LYRIC = "is_lyric"
        const val KEY_LYRIC_CONTENT = "lyric_content"

        // Worker输出参数键
        const val KEY_PROGRESS = "progress"
        const val KEY_STATUS = "status"
        const val KEY_ERROR = "error"

        // 进度更新间隔（毫秒）
        const val PROGRESS_UPDATE_INTERVAL = 500L
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        // 获取输入参数
        val downloadId = inputData.getString(KEY_DOWNLOAD_ID) ?: UUID.randomUUID().toString()
        val songId = inputData.getString(KEY_SONG_ID) ?: ""
        val songName = inputData.getString(KEY_SONG_NAME) ?: "未知歌曲"
        val artistName = inputData.getString(KEY_ARTIST_NAME)
        val albumName = inputData.getString(KEY_ALBUM_NAME)
        val coverUrl = inputData.getString(KEY_COVER_URL)
        val url = inputData.getString(KEY_URL)
        val filePath = inputData.getString(KEY_FILE_PATH)
        val isLyric = inputData.getBoolean(KEY_IS_LYRIC, false)
        val lyricContent = inputData.getString(KEY_LYRIC_CONTENT)

        // 检查必要参数
        if (url.isNullOrEmpty() && !isLyric) {
            return@withContext Result.failure()
        }

        // 创建下载进度对象
        var progress = DownloadProgress(
            downloadId = downloadId,
            songId = songId,
            songName = songName,
            artistName = artistName,
            albumName = albumName,
            coverUrl = coverUrl,
            url = url,
            filePath = filePath,
            status = DownloadStatus.DOWNLOADING,
            downloadTime = System.currentTimeMillis(),
            isLyric = isLyric,
            retryCount = runAttemptCount
        )

        // 保存初始状态到数据库
        downloadRepository.saveDownload(progress)

        // 显示下载开始通知
        downloadNotification.showProgressNotification(progress)

        try {
            if (isLyric) {
                // 下载歌词文件
                progress = downloadLyric(progress, lyricContent, filePath)
            } else {
                // 下载音乐文件
                progress = downloadFile(progress, url!!, filePath!!)
            }

            // 更新完成状态
            progress = progress.copy(
                status = DownloadStatus.COMPLETED,
                progress = 100
            )
            downloadRepository.updateDownload(progress)
            downloadNotification.showCompleteNotification(progress)

            // 设置输出数据
            setProgressAsync(workDataOf(
                KEY_PROGRESS to 100,
                KEY_STATUS to DownloadStatus.COMPLETED.name
            ))

            Result.success(workDataOf(
                KEY_DOWNLOAD_ID to downloadId,
                KEY_STATUS to DownloadStatus.COMPLETED.name
            ))

        } catch (e: Exception) {
            // 处理下载失败
            val errorMessage = e.message ?: "下载失败"
            progress = progress.copy(
                status = DownloadStatus.FAILED,
                error = errorMessage
            )
            downloadRepository.updateDownload(progress)
            downloadNotification.showErrorNotification(progress)

            // 设置输出数据
            setProgressAsync(workDataOf(
                KEY_PROGRESS to progress.progress,
                KEY_STATUS to DownloadStatus.FAILED.name,
                KEY_ERROR to errorMessage
            ))

            // 检查是否可以重试
            if (runAttemptCount < DownloadProgress.MAX_RETRY_COUNT) {
                Result.retry()
            } else {
                Result.failure(workDataOf(
                    KEY_DOWNLOAD_ID to downloadId,
                    KEY_STATUS to DownloadStatus.FAILED.name,
                    KEY_ERROR to errorMessage
                ))
            }
        }
    }

    /**
     * 下载文件
     */
    private suspend fun downloadFile(
        progress: DownloadProgress,
        url: String,
        filePath: String
    ): DownloadProgress {
        val file = File(filePath)

        // 检查文件是否已存在
        if (file.exists()) {
            val existingSize = file.length()
            // 如果文件已存在且大小大于0，检查是否需要续传
            if (existingSize > 0) {
                return downloadWithResume(progress, url, file, existingSize)
            }
        }

        // 创建文件目录
        file.parentFile?.mkdirs()

        // 开始下载
        val request = Request.Builder()
            .url(url)
            .build()

        val response = okHttpClient.newCall(request).execute()

        if (!response.isSuccessful) {
            throw Exception("HTTP错误: ${response.code}")
        }

        val responseBody = response.body ?: throw Exception("响应体为空")
        val totalBytes = responseBody.contentLength()
        var downloadedBytes = 0L
        var lastUpdateTime = System.currentTimeMillis()
        var lastUpdateBytes = 0L

        // 更新总大小
        var currentProgress = progress.copy(totalBytes = totalBytes)
        downloadRepository.updateDownload(currentProgress)

        // 使用流下载文件
        FileOutputStream(file).use { output ->
            responseBody.byteStream().use { input ->
                val buffer = ByteArray(8192)
                var bytesRead: Int

                while (input.read(buffer).also { bytesRead = it } != -1) {
                    output.write(buffer, 0, bytesRead)
                    downloadedBytes += bytesRead

                    // 计算进度
                    val currentPercent = if (totalBytes > 0) {
                        (downloadedBytes * 100 / totalBytes).toInt()
                    } else {
                        0
                    }

                    // 计算下载速度
                    val currentTime = System.currentTimeMillis()
                    val timeDiff = currentTime - lastUpdateTime
                    if (timeDiff >= PROGRESS_UPDATE_INTERVAL) {
                        val bytesDiff = downloadedBytes - lastUpdateBytes
                        val speed = (bytesDiff * 1000 / timeDiff)

                        currentProgress = currentProgress.copy(
                            progress = currentPercent,
                            downloadedBytes = downloadedBytes,
                            speed = speed
                        )

                        // 更新进度通知
                        downloadNotification.updateProgressNotification(currentProgress)

                        // 更新Worker进度
                        setProgressAsync(workDataOf(
                            KEY_PROGRESS to currentPercent,
                            KEY_STATUS to DownloadStatus.DOWNLOADING.name
                        ))

                        lastUpdateTime = currentTime
                        lastUpdateBytes = downloadedBytes
                    }
                }
            }
        }

        return currentProgress.copy(
            downloadedBytes = downloadedBytes,
            filePath = filePath
        )
    }

    /**
     * 断点续传下载
     */
    private suspend fun downloadWithResume(
        progress: DownloadProgress,
        url: String,
        file: File,
        existingSize: Long
    ): DownloadProgress {
        val request = Request.Builder()
            .url(url)
            .header("Range", "bytes=$existingSize-")
            .build()

        val response = okHttpClient.newCall(request).execute()

        // 检查是否支持断点续传
        val isPartialContent = response.code == 206
        val totalBytes = if (isPartialContent) {
            existingSize + (response.body?.contentLength() ?: 0)
        } else {
            response.body?.contentLength() ?: 0
        }

        if (!response.isSuccessful && response.code != 206) {
            throw Exception("HTTP错误: ${response.code}")
        }

        val responseBody = response.body ?: throw Exception("响应体为空")
        var downloadedBytes = existingSize
        var lastUpdateTime = System.currentTimeMillis()
        var lastUpdateBytes = existingSize

        var currentProgress = progress.copy(
            totalBytes = totalBytes,
            downloadedBytes = existingSize,
            progress = if (totalBytes > 0) (existingSize * 100 / totalBytes).toInt() else 0
        )
        downloadRepository.updateDownload(currentProgress)

        // 续传下载
        FileOutputStream(file, true).use { output ->
            responseBody.byteStream().use { input ->
                val buffer = ByteArray(8192)
                var bytesRead: Int

                while (input.read(buffer).also { bytesRead = it } != -1) {
                    output.write(buffer, 0, bytesRead)
                    downloadedBytes += bytesRead

                    val currentPercent = if (totalBytes > 0) {
                        (downloadedBytes * 100 / totalBytes).toInt()
                    } else {
                        0
                    }

                    val currentTime = System.currentTimeMillis()
                    val timeDiff = currentTime - lastUpdateTime
                    if (timeDiff >= PROGRESS_UPDATE_INTERVAL) {
                        val bytesDiff = downloadedBytes - lastUpdateBytes
                        val speed = (bytesDiff * 1000 / timeDiff)

                        currentProgress = currentProgress.copy(
                            progress = currentPercent,
                            downloadedBytes = downloadedBytes,
                            speed = speed
                        )

                        downloadNotification.updateProgressNotification(currentProgress)
                        setProgressAsync(workDataOf(
                            KEY_PROGRESS to currentPercent,
                            KEY_STATUS to DownloadStatus.DOWNLOADING.name
                        ))

                        lastUpdateTime = currentTime
                        lastUpdateBytes = downloadedBytes
                    }
                }
            }
        }

        return currentProgress.copy(
            downloadedBytes = downloadedBytes,
            filePath = file.absolutePath
        )
    }

    /**
     * 下载歌词文件
     */
    private suspend fun downloadLyric(
        progress: DownloadProgress,
        lyricContent: String?,
        filePath: String?
    ): DownloadProgress {
        if (lyricContent.isNullOrEmpty()) {
            throw Exception("歌词内容为空")
        }

        val lyricFilePath = filePath ?: getLyricFilePath(progress)
        val file = File(lyricFilePath)

        // 创建文件目录
        file.parentFile?.mkdirs()

        // 写入歌词内容
        file.writeText(lyricContent)

        return progress.copy(
            filePath = lyricFilePath,
            totalBytes = file.length(),
            downloadedBytes = file.length()
        )
    }

    /**
     * 获取歌词文件路径
     */
    private fun getLyricFilePath(progress: DownloadProgress): String {
        val downloadDir = getDownloadDirectory()
        val fileName = "${progress.getDisplayName()}.lrc"
        return File(downloadDir, fileName).absolutePath
    }

    /**
     * 获取下载目录
     */
    private fun getDownloadDirectory(): File {
        val downloadDir = File(
            context.getExternalFilesDir("music") ?: context.filesDir,
            "downloads"
        )
        if (!downloadDir.exists()) {
            downloadDir.mkdirs()
        }
        return downloadDir
    }

    /**
     * 获取音乐文件路径
     */
    fun getMusicFilePath(songName: String, artistName: String?, format: String = "mp3"): String {
        val downloadDir = getDownloadDirectory()
        val fileName = "${songName} - ${artistName ?: "未知歌手"}.$format"
        return File(downloadDir, fileName).absolutePath
    }
}