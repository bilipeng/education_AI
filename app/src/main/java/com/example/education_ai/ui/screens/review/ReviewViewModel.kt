package com.example.education_ai.ui.screens.review

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.education_ai.EducationAIApp
import com.example.education_ai.data.local.entity.MistakeEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ReviewUiState(
    val mistakes: List<MistakeEntity> = emptyList(),
    val currentIndex: Int = 0,
    val showAnswer: Boolean = false,
    val completed: Boolean = false,
)

class ReviewViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as EducationAIApp).container
    private val mistakeRepo = container.mistakeRepository

    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()

    fun loadReviewDue() {
        viewModelScope.launch {
            mistakeRepo.getReviewDueMistakes().collect { mistakes ->
                _uiState.value = ReviewUiState(mistakes = mistakes)
            }
        }
    }

    fun loadSingle(mistakeId: Long) {
        viewModelScope.launch {
            mistakeRepo.getMistakeById(mistakeId).collect { mistake ->
                if (mistake != null) {
                    _uiState.value = ReviewUiState(mistakes = listOf(mistake))
                }
            }
        }
    }

    fun showAnswer() {
        _uiState.value = _uiState.value.copy(showAnswer = true)
    }

    fun markCorrect() {
        val state = _uiState.value
        val current = state.mistakes.getOrNull(state.currentIndex) ?: return
        viewModelScope.launch { mistakeRepo.markMastered(current) }
        advance()
    }

    fun markWrong() {
        advance()
    }

    private fun advance() {
        val state = _uiState.value
        val nextIndex = state.currentIndex + 1
        if (nextIndex >= state.mistakes.size) {
            _uiState.value = state.copy(completed = true)
        } else {
            _uiState.value = state.copy(currentIndex = nextIndex, showAnswer = false)
        }
    }
}
