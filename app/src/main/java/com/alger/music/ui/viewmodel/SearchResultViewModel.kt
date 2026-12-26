package com.alger.music.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alger.music.data.model.SearchResult
import com.alger.music.data.repository.SearchRepository
import com.alger.music.player.PlaybackController
import com.alger.music.ui.screens.SearchResultType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 搜索结果页 ViewModel
 */
@HiltViewModel
class SearchResultViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val searchRepository: SearchRepository,
    private val playbackController: PlaybackController
) : ViewModel() {

    val keyword: String = savedStateHandle["keyword"] ?: ""

    data class UiState(
        val searchResult: SearchResult = SearchResult(),
        val currentType: SearchResultType = SearchResultType.SONGS,
        val isLoading: Boolean = false
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        if (keyword.isNotBlank()) {
            search(keyword)
        }
    }

    /**
     * 按当前类型搜索
     */
    fun search(keywords: String = keyword) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val type = _uiState.value.currentType
            val result = when (type) {
                SearchResultType.SONGS -> searchRepository.searchSongs(keywords)
                SearchResultType.ARTISTS -> searchRepository.searchArtists(keywords)
                SearchResultType.ALBUMS -> searchRepository.searchAlbums(keywords)
                SearchResultType.PLAYLISTS -> searchRepository.searchPlaylists(keywords)
            }
            // 只替换当前类型的数据，保留其他 tab 已加载的列表和计数，
            // 避免切换 tab 后其他类型的计数被清零
            val current = _uiState.value.searchResult
            val fetched = result.getOrDefault(SearchResult())
            val merged = when (type) {
                SearchResultType.SONGS -> current.copy(
                    songs = fetched.songs, songCount = fetched.songCount
                )
                SearchResultType.ARTISTS -> current.copy(
                    artists = fetched.artists, artistCount = fetched.artistCount
                )
                SearchResultType.ALBUMS -> current.copy(
                    albums = fetched.albums, albumCount = fetched.albumCount
                )
                SearchResultType.PLAYLISTS -> current.copy(
                    playlists = fetched.playlists, playlistCount = fetched.playlistCount
                )
            }
            _uiState.update {
                it.copy(searchResult = merged, isLoading = false)
            }
        }
    }

    /**
     * 切换结果类型并重新搜索
     */
    fun changeType(type: SearchResultType) {
        if (type == _uiState.value.currentType) return
        _uiState.update { it.copy(currentType = type) }
        search()
    }

    /**
     * 播放搜索结果中的歌曲
     */
    fun playSong(song: com.alger.music.data.model.Song) {
        playbackController.playSong(song, _uiState.value.searchResult.songs)
    }
}
