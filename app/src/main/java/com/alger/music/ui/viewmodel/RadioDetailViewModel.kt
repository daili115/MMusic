package com.alger.music.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alger.music.data.model.Program
import com.alger.music.data.model.Radio
import com.alger.music.data.repository.PodcastRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 电台详情页 ViewModel
 */
@HiltViewModel
class RadioDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val podcastRepository: PodcastRepository
) : ViewModel() {

    private val radioId: Long = savedStateHandle.get<String>("radioId")?.toLongOrNull() ?: 0L

    data class UiState(
        val radio: Radio? = null,
        val programs: List<Program> = emptyList(),
        val isLoading: Boolean = false
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        if (radioId <= 0L) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val radioResult = podcastRepository.getRadioDetail(radioId)
            val programsResult = podcastRepository.getPrograms(radioId)
            _uiState.update {
                it.copy(
                    radio = radioResult.getOrNull(),
                    programs = programsResult.getOrDefault(emptyList()),
                    isLoading = false
                )
            }
        }
    }
}
