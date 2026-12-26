package com.alger.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alger.music.data.model.Playlist
import com.alger.music.data.repository.PlaylistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 排行榜页 ViewModel
 */
@HiltViewModel
class TopListViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository
) : ViewModel() {

    data class UiState(
        val topLists: List<Playlist> = emptyList(),
        val isLoading: Boolean = false
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = playlistRepository.getTopList()
            _uiState.update {
                it.copy(
                    topLists = result.getOrDefault(emptyList()),
                    isLoading = false
                )
            }
        }
    }
}
