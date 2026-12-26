package com.alger.music.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alger.music.data.model.Playlist
import com.alger.music.data.model.Song
import com.alger.music.data.repository.PlaylistRepository
import com.alger.music.player.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 歌单详情页 ViewModel
 */
@HiltViewModel
class PlaylistDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val playlistRepository: PlaylistRepository,
    private val playbackController: PlaybackController
) : ViewModel() {

    private val playlistId: Long = savedStateHandle.get<String>("playlistId")?.toLongOrNull() ?: 0L

    data class UiState(
        val playlist: Playlist? = null,
        val isLoading: Boolean = false,
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        if (playlistId <= 0L) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = playlistRepository.getPlaylistDetail(playlistId)
            _uiState.update {
                it.copy(
                    playlist = result.getOrNull(),
                    isLoading = false,
                    error = result.exceptionOrNull()?.message
                )
            }
        }
    }

    /**
     * 播放全部歌曲
     */
    fun playAll() {
        val tracks = _uiState.value.playlist?.tracks ?: return
        playbackController.playAll(tracks)
    }

    /**
     * 播放指定歌曲（携带歌单曲目队列）
     */
    fun playSong(song: Song) {
        val tracks = _uiState.value.playlist?.tracks ?: listOf(song)
        playbackController.playSong(song, tracks)
    }
}
