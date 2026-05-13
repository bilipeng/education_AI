package com.example.education_ai.ui.screens.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.education_ai.EducationAIApp
import com.example.education_ai.data.local.entity.UserEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: UserEntity? = null,
    val mistakeCount: Int = 0,
    val masteredCount: Int = 0,
    val logoutSuccess: Boolean = false,
)

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as EducationAIApp).container
    private val userRepo = container.userRepository
    private val mistakeRepo = container.mistakeRepository

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userRepo.currentUser.collect { user ->
                _uiState.value = _uiState.value.copy(user = user)
            }
        }
        viewModelScope.launch {
            mistakeRepo.getTotalCount().collect { count ->
                _uiState.value = _uiState.value.copy(mistakeCount = count)
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            userRepo.logout()
            _uiState.value = _uiState.value.copy(logoutSuccess = true)
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            val db = container.database
            val mistakes = db.mistakeDao().getAllMistakes().first()
            mistakes.forEach { db.mistakeDao().delete(it) }
        }
    }
}
