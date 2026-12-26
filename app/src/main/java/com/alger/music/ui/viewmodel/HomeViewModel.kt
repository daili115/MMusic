package com.alger.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alger.music.data.model.Artist
import com.alger.music.data.model.Banner
import com.alger.music.data.model.Playlist
import com.alger.music.data.model.Song
import com.alger.music.data.repository.ArtistRepository
import com.alger.music.data.repository.HomeRepository
import com.alger.music.player.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 首页 ViewModel
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeRepository: HomeRepository,
    private val artistRepository: ArtistRepository,
    private val playbackController: PlaybackController
) : ViewModel() {

    data class UiState(
        val banners: List<Banner> = emptyList(),
        val playlists: List<Playlist> = emptyList(),
        val newSongs: List<Song> = emptyList(),
        val hotArtists: List<Artist> = emptyList(),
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
            try {
                val bannersDeferred = async { homeRepository.getBanners() }
                val playlistsDeferred = async { homeRepository.getRecommendPlaylists() }
                val songsDeferred = async { homeRepository.getRecommendSongs() }
                val artistsDeferred = async { artistRepository.getHotArtists(limit = 15) }

                _uiState.update {
                    it.copy(
                        banners = bannersDeferred.await().getOrDefault(emptyList()),
                        playlists = playlistsDeferred.await().getOrDefault(emptyList()),
                        newSongs = songsDeferred.await().getOrDefault(emptyList()),
                        hotArtists = artistsDeferred.await().getOrDefault(emptyList()),
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                android.util.Log.e("HomeViewModel", "首页数据加载失败", e)
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    /**
     * 播放推荐歌曲（携带完整队列）
     */
    fun playSong(song: Song) {
        playbackController.playSong(song, _uiState.value.newSongs)
    }

    /**
     * 播放私人FM（网易云匿名也可用）
     */
    fun playPersonalFM() {
        viewModelScope.launch {
            val songs = homeRepository.getPersonalFM().getOrDefault(emptyList())
            if (songs.isNotEmpty()) {
                playbackController.playAll(songs)
            }
        }
    }
}
