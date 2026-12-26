package com.alger.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alger.music.data.model.Song
import com.alger.music.data.repository.HistoryRepository
import com.alger.music.player.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * 最近播放页 ViewModel
 */
@HiltViewModel
class RecentPlayViewModel @Inject constructor(
    private val historyRepository: HistoryRepository,
    private val playbackController: PlaybackController
) : ViewModel() {

    val historySongs: StateFlow<List<Song>> =
        historyRepository.getPlayHistory()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * 播放全部历史歌曲
     */
    fun playAll() {
        val songs = historySongs.value
        if (songs.isNotEmpty()) {
            playbackController.playAll(songs)
        }
    }

    /**
     * 播放指定歌曲（携带历史队列）
     */
    fun playSong(song: Song) {
        playbackController.playSong(song, historySongs.value.ifEmpty { listOf(song) })
    }

    /**
     * 清空播放历史
     */
    fun clearHistory() {
        viewModelScope.launch {
            historyRepository.clearPlayHistory()
        }
    }

    /**
     * 移除单条播放历史
     */
    fun removeHistory(song: Song) {
        viewModelScope.launch {
            historyRepository.removePlayHistory(song)
        }
    }
}
