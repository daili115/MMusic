package com.alger.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alger.music.data.model.Song
import com.alger.music.data.repository.MusicRepository
import com.alger.music.player.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 我的收藏页 ViewModel
 */
@HiltViewModel
class FavoriteViewModel @Inject constructor(
    private val musicRepository: MusicRepository,
    private val playbackController: PlaybackController
) : ViewModel() {

    val favoriteSongs: StateFlow<List<Song>> =
        musicRepository.getFavoriteSongs()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    /**
     * 播放全部收藏歌曲
     */
    fun playAll() {
        val songs = favoriteSongs.value
        if (songs.isNotEmpty()) {
            playbackController.playAll(songs)
        }
    }

    /**
     * 播放指定歌曲（携带收藏队列）
     */
    fun playSong(song: Song) {
        playbackController.playSong(song, favoriteSongs.value.ifEmpty { listOf(song) })
    }

    /**
     * 取消收藏
     */
    fun removeFavorite(song: Song) {
        viewModelScope.launch {
            musicRepository.likeSong(song, like = false)
        }
    }
}
