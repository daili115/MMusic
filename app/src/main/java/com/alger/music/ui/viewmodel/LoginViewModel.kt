package com.alger.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alger.music.data.repository.UserRepository
import com.alger.music.ui.screens.LoginType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 登录页 ViewModel
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    data class UiState(
        val currentType: LoginType = LoginType.QR_CODE,
        val isLoading: Boolean = false,
        val qrCodeData: String? = null,
        val qrMessage: String = "",
        val errorMessage: String? = null,
        val loginSuccess: Boolean = false
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private var qrPollingJob: Job? = null
    private var qrKey: String? = null

    init {
        refreshQrCode()
    }

    /**
     * 切换登录方式
     */
    fun changeType(type: LoginType) {
        _uiState.update { it.copy(currentType = type, errorMessage = null) }
    }

    /**
     * 刷新二维码并开始轮询扫码状态
     */
    fun refreshQrCode() {
        qrPollingJob?.cancel()
        _uiState.update { it.copy(isLoading = true, qrMessage = "正在生成二维码...", errorMessage = null) }
        viewModelScope.launch {
            val keyResult = userRepository.getQrKey()
            val key = keyResult.getOrNull()
            if (key == null) {
                _uiState.update { it.copy(isLoading = false, qrMessage = "二维码生成失败") }
                return@launch
            }
            qrKey = key
            val qrResult = userRepository.createQr(key)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    qrCodeData = qrResult.getOrNull(),
                    qrMessage = "请使用网易云音乐扫码"
                )
            }
            startPolling(key)
        }
    }

    private fun startPolling(key: String) {
        qrPollingJob = viewModelScope.launch {
            while (isActive) {
                delay(2000)
                val response = userRepository.checkQr(key).getOrNull() ?: continue
                when (response.code) {
                    800 -> {
                        _uiState.update { it.copy(qrMessage = "二维码已过期，请刷新") }
                        return@launch
                    }
                    801 -> _uiState.update { it.copy(qrMessage = "等待扫码...") }
                    802 -> _uiState.update { it.copy(qrMessage = "已扫码，请在手机上确认") }
                    803 -> {
                        // 授权成功，用返回的 Cookie 完成登录
                        val cookie = response.cookie
                        val profile = if (cookie != null) {
                            userRepository.loginByCookie(cookie).getOrNull()
                        } else {
                            null
                        }
                        _uiState.update {
                            if (profile != null) {
                                it.copy(loginSuccess = true)
                            } else {
                                it.copy(qrMessage = "登录失败，请重试")
                            }
                        }
                        return@launch
                    }
                }
            }
        }
    }

    /**
     * 手机号密码登录
     */
    fun loginByPhone(phone: String, password: String) {
        if (phone.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "请输入手机号和密码") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = userRepository.loginByPhone(phone, password)
            val profile = result.getOrNull()
            _uiState.update {
                if (profile != null) {
                    it.copy(isLoading = false, loginSuccess = true)
                } else {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "登录失败"
                    )
                }
            }
        }
    }

    /**
     * Cookie 登录
     */
    fun loginByCookie(cookie: String) {
        if (cookie.isBlank()) {
            _uiState.update { it.copy(errorMessage = "请输入 Cookie") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = userRepository.loginByCookie(cookie)
            val profile = result.getOrNull()
            _uiState.update {
                if (profile != null) {
                    it.copy(isLoading = false, loginSuccess = true)
                } else {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Cookie登录失败"
                    )
                }
            }
        }
    }

    override fun onCleared() {
        qrPollingJob?.cancel()
        super.onCleared()
    }
}
