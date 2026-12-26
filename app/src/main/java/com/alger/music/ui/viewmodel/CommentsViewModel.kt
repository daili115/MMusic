package com.alger.music.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alger.music.data.network.Comment
import com.alger.music.data.repository.MusicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 歌曲评论页 ViewModel
 */
@HiltViewModel
class CommentsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val musicRepository: MusicRepository
) : ViewModel() {

    private val songId: Long = savedStateHandle.get<String>("songId")?.toLongOrNull() ?: 0L

    data class UiState(
        val comments: List<Comment> = emptyList(),
        val hotComments: List<Comment> = emptyList(),
        val total: Int = 0,
        val isLoading: Boolean = false,
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        if (songId <= 0L) {
            _uiState.update { it.copy(error = "歌曲信息无效") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = musicRepository.getMusicComments(songId, limit = 50)
            val data = result.getOrNull()
            _uiState.update {
                it.copy(
                    comments = data?.comments ?: emptyList(),
                    hotComments = data?.hotComments ?: emptyList(),
                    total = data?.total ?: 0,
                    isLoading = false,
                    error = result.exceptionOrNull()?.message
                )
            }
        }
    }
}
