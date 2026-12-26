package com.alger.music.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alger.music.data.model.Artist
import com.alger.music.data.model.Song
import com.alger.music.data.repository.ArtistRepository
import com.alger.music.player.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 歌手详情页 ViewModel
 */
@HiltViewModel
class ArtistDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val artistRepository: ArtistRepository,
    private val playbackController: PlaybackController
) : ViewModel() {

    private val artistId: Long = savedStateHandle.get<String>("artistId")?.toLongOrNull() ?: 0L

    data class UiState(
        val artist: Artist? = null,
        val topSongs: List<Song> = emptyList(),
        val albums: List<com.alger.music.data.model.Album> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        if (artistId <= 0L) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            // 详情与专辑并行加载，任一失败不影响另一部分展示
            val detailDeferred = async { artistRepository.getArtistDetail(artistId) }
            val albumsDeferred = async { artistRepository.getArtistAlbums(artistId) }

            val result = detailDeferred.await()
            val pair = result.getOrNull()
            val albums = albumsDeferred.await().getOrDefault(emptyList())

            // 主接口没带简介时单独补拉一次，保证歌手介绍不缺失
            var artist = pair?.first
            if (artist != null && artist.briefDesc.isNullOrBlank()) {
                val desc = artistRepository.getArtistDesc(artistId).getOrNull()
                if (!desc.isNullOrBlank()) {
                    artist = artist.copy(briefDesc = desc)
                }
            }

            _uiState.update {
                it.copy(
                    artist = artist,
                    topSongs = pair?.second ?: emptyList(),
                    albums = albums,
                    isLoading = false,
                    error = result.exceptionOrNull()?.message
                )
            }
        }
    }

    /**
     * 关注/取消关注歌手
     */
    fun toggleFollow() {
        val artist = _uiState.value.artist ?: return
        val target = !artist.followed
        viewModelScope.launch {
            val result = artistRepository.setArtistFollowed(artistId, target)
            if (result.isSuccess) {
                _uiState.update { state ->
                    state.copy(artist = state.artist?.copy(followed = target))
                }
            }
        }
    }

    /**
     * 播放全部热门歌曲
     */
    fun playAll() {
        val songs = _uiState.value.topSongs
        if (songs.isNotEmpty()) {
            playbackController.playAll(songs)
        }
    }

    /**
     * 播放指定歌曲（携带热门歌曲队列）
     */
    fun playSong(song: Song) {
        playbackController.playSong(song, _uiState.value.topSongs.ifEmpty { listOf(song) })
    }
}
