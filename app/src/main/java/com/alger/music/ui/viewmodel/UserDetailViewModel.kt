package com.alger.music.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alger.music.data.model.Playlist
import com.alger.music.data.model.UserDetail
import com.alger.music.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 用户详情页 ViewModel
 */
@HiltViewModel
class UserDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val userRepository: UserRepository
) : ViewModel() {

    private val userId: Long = savedStateHandle.get<String>("userId")?.toLongOrNull() ?: 0L

    data class UiState(
        val userDetail: UserDetail? = null,
        val playlists: List<Playlist> = emptyList(),
        val isLoading: Boolean = false
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        if (userId <= 0L) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val detailResult = userRepository.getUserDetail(userId)
            val playlistsResult = userRepository.getUserPlaylists(userId)
            _uiState.update {
                it.copy(
                    userDetail = detailResult.getOrNull(),
                    playlists = playlistsResult.getOrDefault(emptyList()),
                    isLoading = false
                )
            }
        }
    }
}
