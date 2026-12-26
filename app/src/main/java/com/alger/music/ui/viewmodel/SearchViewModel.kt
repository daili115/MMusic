package com.alger.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alger.music.data.model.HotSearch
import com.alger.music.data.repository.SearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 搜索页 ViewModel
 */
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchRepository: SearchRepository
) : ViewModel() {

    data class UiState(
        val hotSearches: List<HotSearch> = emptyList(),
        val searchHistory: List<String> = emptyList(),
        val isLoading: Boolean = false
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadHotSearches()
        observeSearchHistory()
    }

    private fun loadHotSearches() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = searchRepository.getHotSearchList()
            _uiState.update {
                it.copy(
                    hotSearches = result.getOrDefault(emptyList()),
                    isLoading = false
                )
            }
        }
    }

    private fun observeSearchHistory() {
        viewModelScope.launch {
            searchRepository.getAllSearchHistory().collect { history ->
                _uiState.update { it.copy(searchHistory = history) }
            }
        }
    }

    fun removeHistory(keyword: String) {
        viewModelScope.launch {
            searchRepository.deleteSearchHistory(keyword)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            searchRepository.clearSearchHistory()
        }
    }
}
