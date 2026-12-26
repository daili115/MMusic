package com.alger.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alger.music.data.model.DownloadInfo
import com.alger.music.data.model.DownloadStatus
import com.alger.music.data.model.Song
import com.alger.music.download.DownloadManager
import com.alger.music.download.DownloadProgress
import com.alger.music.player.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 下载管理页 ViewModel
 */
@HiltViewModel
class DownloadViewModel @Inject constructor(
    private val downloadManager: DownloadManager,
    private val playbackController: PlaybackController
) : ViewModel() {

    /**
     * 下载任务列表（DownloadProgress -> DownloadInfo 映射）
     */
    val downloads: StateFlow<List<DownloadInfo>> =
        downloadManager.getAllDownloadsFlow()
            .map { list -> list.map { it.toDownloadInfo() } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * 播放已下载完成的本地歌曲
     */
    fun playSong(info: DownloadInfo) {
        if (info.status != DownloadStatus.COMPLETED) return
        val song = Song(
            id = info.songId,
            name = info.songName,
            ar = if (info.artistName.isNotBlank()) {
                listOf(com.alger.music.data.model.Artist(id = 0, name = info.artistName))
            } else {
                emptyList()
            },
            al = info.albumName?.let {
                com.alger.music.data.model.Album(id = 0, name = it)
            },
            picUrl = info.coverUrl,
            playMusicUrl = "local://${info.localPath}",
            duration = info.duration
        )
        playbackController.playSong(song)
    }

    fun pause(info: DownloadInfo) {
        viewModelScope.launch { downloadManager.pauseDownload(info.id.toString()) }
    }

    fun resume(info: DownloadInfo) {
        viewModelScope.launch { downloadManager.resumeDownload(info.id.toString()) }
    }

    fun cancel(info: DownloadInfo) {
        viewModelScope.launch { downloadManager.cancelDownload(info.id.toString()) }
    }

    fun retry(info: DownloadInfo) {
        viewModelScope.launch { downloadManager.retryDownload(info.id.toString()) }
    }

    fun clearCompleted() {
        viewModelScope.launch {
            downloads.value
                .filter { it.status == DownloadStatus.COMPLETED }
                .forEach { downloadManager.deleteDownloadRecord(it.id.toString()) }
        }
    }
}

/**
 * download.DownloadProgress -> 展示用 DownloadInfo
 */
private fun DownloadProgress.toDownloadInfo(): DownloadInfo {
    return DownloadInfo(
        id = 0L,
        songId = songId.toLongOrNull() ?: 0L,
        songName = songName,
        artistName = artistName ?: "",
        albumName = albumName,
        coverUrl = coverUrl,
        localPath = filePath,
        progress = progress,
        status = runCatching { DownloadStatus.valueOf(status.name) }
            .getOrDefault(DownloadStatus.PENDING),
        fileSize = totalBytes,
        downloadedSize = downloadedBytes
    )
}
