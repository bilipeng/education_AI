package com.example.education_ai.ui.screens.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.education_ai.EducationAIApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val isLogin: Boolean = true,
    val username: String = "",
    val password: String = "",
    val nickname: String = "",
    val grade: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val loginSuccess: Boolean = false,
)

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as EducationAIApp).container
    private val userRepo = container.userRepository

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun updateUsername(value: String) {
        _uiState.value = _uiState.value.copy(username = value, error = null)
    }

    fun updatePassword(value: String) {
        _uiState.value = _uiState.value.copy(password = value, error = null)
    }

    fun updateNickname(value: String) {
        _uiState.value = _uiState.value.copy(nickname = value, error = null)
    }

    fun updateGrade(value: String) {
        _uiState.value = _uiState.value.copy(grade = value, error = null)
    }

    fun toggleMode() {
        _uiState.value = _uiState.value.copy(
            isLogin = !_uiState.value.isLogin,
            error = null,
        )
    }

    fun submit() {
        val state = _uiState.value
        if (state.username.isBlank() || state.password.isBlank()) {
            _uiState.value = state.copy(error = "请输入用户名和密码")
            return
        }
        if (!state.isLogin && state.password.length < 6) {
            _uiState.value = state.copy(error = "密码至少6位")
            return
        }

        viewModelScope.launch {
            _uiState.value = state.copy(isLoading = true, error = null)
            try {
                if (state.isLogin) {
                    userRepo.login(state.username, state.password)
                } else {
                    userRepo.register(state.username, state.password, state.nickname, state.grade)
                }
                _uiState.value = _uiState.value.copy(isLoading = false, loginSuccess = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "操作失败",
                )
            }
        }
    }

    fun tryAutoLogin() {
        viewModelScope.launch {
            val restored = userRepo.restoreSession()
            if (restored) {
                _uiState.value = _uiState.value.copy(loginSuccess = true)
            }
        }
    }
}
