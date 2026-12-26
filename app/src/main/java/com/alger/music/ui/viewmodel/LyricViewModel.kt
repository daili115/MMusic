package com.alger.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alger.music.data.model.Lyric
import com.alger.music.data.repository.MusicRepository
import com.alger.music.player.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 歌词页 ViewModel
 * 监听当前播放歌曲变化并加载对应歌词
 */
@HiltViewModel
class LyricViewModel @Inject constructor(
    private val playbackController: PlaybackController,
    private val musicRepository: MusicRepository
) : ViewModel() {

    private val _lyric = MutableStateFlow<Lyric?>(null)
    val lyric: StateFlow<Lyric?> = _lyric.asStateFlow()

    /** 当前已请求歌词的歌曲 ID，避免播放进度刷新时重复请求 */
    private var currentSongId: Long? = null

    /** 正在进行的歌词加载任务 */
    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            playbackController.playerState.collect { state ->
                val song = state.currentSong ?: return@collect
                val songId = song.sourceId?.toLongOrNull() ?: song.id.toLongOrNull() ?: return@collect
                if (songId == currentSongId) return@collect

                currentSongId = songId
                loadLyric(songId)
            }
        }
    }

    private fun loadLyric(songId: Long) {
        // 切换歌曲时取消上一首的加载，避免旧请求的结果覆盖新歌歌词
        loadJob?.cancel()
        _lyric.value = null

        loadJob = viewModelScope.launch {
            val result = musicRepository.getLyric(songId)
            // 加载过程中歌曲已切换，丢弃过期结果
            if (currentSongId != songId) return@launch
            result.getOrNull()?.let { _lyric.value = it }
        }
    }
}
