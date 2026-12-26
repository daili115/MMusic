package com.alger.music.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alger.music.data.model.Song
import com.alger.music.player.PlaybackController
import com.alger.music.util.MediaStoreUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 本地音乐页 ViewModel
 */
@HiltViewModel
class LocalMusicViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val playbackController: PlaybackController
) : ViewModel() {

    data class UiState(
        val localSongs: List<Song> = emptyList(),
        val isLoading: Boolean = false
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        scan()
    }

    /**
     * 扫描本地音乐
     */
    fun scan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = MediaStoreUtils.scanLocalMusic(context)
            val songs = MediaStoreUtils.toSongList(result.songs)
            _uiState.update { it.copy(localSongs = songs, isLoading = false) }
        }
    }

    /**
     * 播放全部本地音乐
     */
    fun playAll() {
        val songs = _uiState.value.localSongs
        if (songs.isNotEmpty()) {
            playbackController.playAll(songs)
        }
    }

    /**
     * 播放指定本地歌曲（携带本地音乐队列）
     */
    fun playSong(song: Song) {
        playbackController.playSong(song, _uiState.value.localSongs.ifEmpty { listOf(song) })
    }
}
