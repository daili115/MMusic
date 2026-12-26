package com.alger.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alger.music.data.model.Song
import com.alger.music.data.repository.HomeRepository
import com.alger.music.player.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 每日推荐页 ViewModel
 */
@HiltViewModel
class DailyRecommendViewModel @Inject constructor(
    private val homeRepository: HomeRepository,
    private val playbackController: PlaybackController
) : ViewModel() {

    data class UiState(
        val songs: List<Song> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = homeRepository.getDailyRecommend()
            _uiState.update {
                it.copy(
                    songs = result.getOrDefault(emptyList()),
                    isLoading = false,
                    error = result.exceptionOrNull()?.message
                )
            }
        }
    }

    /**
     * 播放全部每日推荐
     */
    fun playAll() {
        val songs = _uiState.value.songs
        if (songs.isNotEmpty()) {
            playbackController.playAll(songs)
        }
    }

    /**
     * 播放指定歌曲（携带每日推荐队列）
     */
    fun playSong(song: Song) {
        playbackController.playSong(song, _uiState.value.songs.ifEmpty { listOf(song) })
    }
}
