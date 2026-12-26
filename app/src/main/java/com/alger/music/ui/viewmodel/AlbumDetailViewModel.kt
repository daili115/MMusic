package com.alger.music.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alger.music.data.model.Album
import com.alger.music.data.model.Song
import com.alger.music.data.repository.AlbumRepository
import com.alger.music.player.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 专辑详情页 ViewModel
 */
@HiltViewModel
class AlbumDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val albumRepository: AlbumRepository,
    private val playbackController: PlaybackController
) : ViewModel() {

    private val albumId: Long = savedStateHandle.get<String>("albumId")?.toLongOrNull() ?: 0L

    data class UiState(
        val album: Album? = null,
        val isLoading: Boolean = false,
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        if (albumId <= 0L) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = albumRepository.getAlbumDetail(albumId)
            val pair = result.getOrNull()
            // 接口返回的歌曲列表在 Pair.second，必须回填进 album.songs，
            // 否则详情页拿不到曲目，一直显示"暂无音乐"
            val album = pair?.first?.let { album ->
                album.copy(songs = pair.second.takeIf { it.isNotEmpty() } ?: album.songs)
            }
            _uiState.update {
                it.copy(
                    album = album,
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
        val songs = _uiState.value.album?.songs ?: return
        playbackController.playAll(songs)
    }

    /**
     * 播放指定歌曲（携带专辑曲目队列）
     */
    fun playSong(song: Song) {
        val songs = _uiState.value.album?.songs ?: listOf(song)
        playbackController.playSong(song, songs)
    }
}
