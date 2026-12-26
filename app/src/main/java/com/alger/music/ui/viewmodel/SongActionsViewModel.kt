package com.alger.music.ui.viewmodel

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alger.music.data.model.Song
import com.alger.music.data.repository.MusicRepository
import com.alger.music.download.DownloadManager
import com.alger.music.player.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 歌曲通用操作 ViewModel
 *
 * 供各页面的歌曲「更多」菜单复用：下一首播放、收藏、下载。
 */
@HiltViewModel
class SongActionsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val musicRepository: MusicRepository,
    private val downloadManager: DownloadManager,
    private val playbackController: PlaybackController
) : ViewModel() {

    /** 添加到播放队列（下一首播放） */
    fun addToQueue(song: Song) {
        playbackController.addToQueue(song)
        toast("已添加到播放队列")
    }

    /** 收藏/取消收藏（自动从本地库识别当前状态，无需调用方传入） */
    fun toggleFavorite(song: Song) {
        viewModelScope.launch {
            val target = !musicRepository.isFavorite(song.id)
            musicRepository.likeSong(song, like = target)
                .onSuccess { toast(if (target) "已收藏" else "已取消收藏") }
                .onFailure { toast("操作失败，请稍后重试") }
        }
    }

    /** 下载歌曲 */
    fun download(song: Song) {
        viewModelScope.launch {
            runCatching {
                downloadManager.downloadSong(
                    songId = song.id,
                    songName = song.name,
                    artistName = song.getArtistName().ifBlank { null },
                    albumName = song.al?.name,
                    coverUrl = song.picUrl
                )
            }.onSuccess {
                toast("已开始下载")
            }.onFailure {
                toast("下载失败：${it.message ?: "未知错误"}")
            }
        }
    }

    private fun toast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}
