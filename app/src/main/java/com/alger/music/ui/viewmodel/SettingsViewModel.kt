package com.alger.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alger.music.data.repository.UserRepository
import com.alger.music.util.AppSettings
import com.alger.music.util.SettingsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 设置页 ViewModel
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsManager: SettingsManager,
    private val userRepository: UserRepository
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsManager.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    fun setAutoPlay(enabled: Boolean) {
        viewModelScope.launch { settingsManager.setAutoPlay(enabled) }
    }

    fun setEnableMusicUnblock(enabled: Boolean) {
        viewModelScope.launch { settingsManager.setEnableMusicUnblock(enabled) }
    }

    fun setMusicQuality(quality: String) {
        viewModelScope.launch { settingsManager.setMusicQuality(quality) }
    }

    fun setThemeMode(mode: Int) {
        viewModelScope.launch { settingsManager.setThemeMode(mode) }
    }

    fun setUseSerifFont(enabled: Boolean) {
        viewModelScope.launch { settingsManager.setUseSerifFont(enabled) }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch { settingsManager.setLanguage(language) }
    }

    /**
     * 退出登录
     */
    fun logout(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            userRepository.logout()
            onDone()
        }
    }
}
