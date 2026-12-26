package com.alger.music.download

import com.alger.music.data.database.daos.DownloadDao
import com.alger.music.data.database.entities.DownloadEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 下载数据仓库
 * 用于管理下载记录的持久化存储
 */
@Singleton
class DownloadRepository @Inject constructor(
    private val downloadDao: DownloadDao
) {
    /**
     * 保存下载记录
     */
    suspend fun saveDownload(progress: DownloadProgress) {
        val entity = progress.toEntity()
        downloadDao.insert(entity)
    }

    /**
     * 批量保存下载记录
     */
    suspend fun saveDownloads(progresses: List<DownloadProgress>) {
        val entities = progresses.map { it.toEntity() }
        downloadDao.insertAll(entities)
    }

    /**
     * 更新下载记录
     */
    suspend fun updateDownload(progress: DownloadProgress) {
        val entity = progress.toEntity()
        downloadDao.update(entity)
    }

    /**
     * 更新下载状态
     */
    suspend fun updateStatus(downloadId: String, status: DownloadStatus) {
        downloadDao.updateStatus(downloadId, status.toEntityStatus())
    }

    /**
     * 删除下载记录
     */
    suspend fun deleteDownload(downloadId: String) {
        downloadDao.deleteById(downloadId)
    }

    /**
     * 删除歌曲下载记录
     */
    suspend fun deleteDownloadBySongId(songId: String) {
        downloadDao.deleteBySongId(songId)
    }

    /**
     * 获取下载记录
     */
    suspend fun getDownload(downloadId: String): DownloadProgress? {
        return downloadDao.getById(downloadId)?.toProgress()
    }

    /**
     * 获取歌曲下载记录
     */
    suspend fun getDownloadBySongId(songId: String): DownloadProgress? {
        return downloadDao.getBySongId(songId)?.toProgress()
    }

    /**
     * 获取所有下载记录流
     */
    fun getAllDownloadsFlow(): Flow<List<DownloadProgress>> {
        return downloadDao.getAll().map { entities ->
            entities.map { it.toProgress() }
        }
    }

    /**
     * 获取指定状态的下载记录流
     */
    fun getDownloadsByStatusFlow(status: DownloadStatus): Flow<List<DownloadProgress>> {
        return downloadDao.getByStatus(status.toEntityStatus()).map { entities ->
            entities.map { it.toProgress() }
        }
    }

    /**
     * 获取多个状态的下载记录流
     */
    fun getDownloadsByStatusesFlow(statuses: List<DownloadStatus>): Flow<List<DownloadProgress>> {
        val entityStatuses = statuses.map { it.toEntityStatus() }
        return downloadDao.getByStatuses(entityStatuses).map { entities ->
            entities.map { it.toProgress() }
        }
    }

    /**
     * 获取正在下载的任务流
     */
    fun getActiveDownloadsFlow(): Flow<List<DownloadProgress>> {
        return getDownloadsByStatusesFlow(
            listOf(DownloadStatus.PENDING, DownloadStatus.DOWNLOADING)
        )
    }

    /**
     * 获取已完成的下载记录流
     */
    fun getCompletedDownloadsFlow(): Flow<List<DownloadProgress>> {
        return getDownloadsByStatusFlow(DownloadStatus.COMPLETED)
    }

    /**
     * 获取失败的下载记录流
     */
    fun getFailedDownloadsFlow(): Flow<List<DownloadProgress>> {
        return getDownloadsByStatusFlow(DownloadStatus.FAILED)
    }

    /**
     * 清空所有下载记录
     */
    suspend fun clearAllDownloads() {
        downloadDao.deleteAll()
    }

    /**
     * 检查歌曲是否已下载
     */
    suspend fun isSongDownloaded(songId: String): Boolean {
        val download = downloadDao.getBySongId(songId)
        return download != null && download.status == DownloadStatus.COMPLETED.toEntityStatus()
    }

    /**
     * 获取下载记录数量
     */
    suspend fun getDownloadCount(): Int {
        // 通过getAll获取数量
        return 0 // 实际实现需要添加查询方法
    }

    /**
     * DownloadProgress 转 DownloadEntity
     */
    private fun DownloadProgress.toEntity(): DownloadEntity {
        return DownloadEntity(
            id = downloadId,
            songId = songId,
            songName = songName,
            artistName = artistName,
            filePath = filePath ?: "",
            fileSize = totalBytes,
            downloadTime = downloadTime,
            status = status.toEntityStatus()
        )
    }

    /**
     * DownloadEntity 转 DownloadProgress
     */
    private fun DownloadEntity.toProgress(): DownloadProgress {
        return DownloadProgress(
            downloadId = id,
            songId = songId,
            songName = songName,
            artistName = artistName,
            filePath = filePath,
            totalBytes = fileSize,
            downloadTime = downloadTime,
            status = status.toDownloadStatus(),
            progress = if (status == 1) 100 else 0
        )
    }

    /**
     * DownloadStatus 转 Entity状态
     */
    private fun DownloadStatus.toEntityStatus(): Int {
        return when (this) {
            DownloadStatus.PENDING -> 0
            DownloadStatus.DOWNLOADING -> 0
            DownloadStatus.PAUSED -> 3
            DownloadStatus.COMPLETED -> 1
            DownloadStatus.FAILED -> 2
            DownloadStatus.CANCELLED -> 4
        }
    }

    /**
     * Entity状态转 DownloadStatus
     */
    private fun Int.toDownloadStatus(): DownloadStatus {
        return when (this) {
            0 -> DownloadStatus.DOWNLOADING
            1 -> DownloadStatus.COMPLETED
            2 -> DownloadStatus.FAILED
            3 -> DownloadStatus.PAUSED
            4 -> DownloadStatus.CANCELLED
            else -> DownloadStatus.PENDING
        }
    }
}