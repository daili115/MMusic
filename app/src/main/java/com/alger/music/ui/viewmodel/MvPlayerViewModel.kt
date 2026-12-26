package com.alger.music.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alger.music.data.model.Mv
import com.alger.music.data.repository.MvRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * MV播放页 ViewModel
 */
@HiltViewModel
class MvPlayerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val mvRepository: MvRepository
) : ViewModel() {

    private val mvId: Long = savedStateHandle.get<String>("mvId")?.toLongOrNull() ?: 0L

    data class UiState(
        val mv: Mv? = null,
        val playUrl: String? = null,
        val isLoading: Boolean = false,
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        if (mvId <= 0L) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val detailResult = mvRepository.getMvDetail(mvId)
            val urlResult = mvRepository.getMvUrl(mvId)
            _uiState.update {
                it.copy(
                    mv = detailResult.getOrNull(),
                    playUrl = urlResult.getOrNull(),
                    isLoading = false,
                    error = detailResult.exceptionOrNull()?.message
                )
            }
        }
    }
}
