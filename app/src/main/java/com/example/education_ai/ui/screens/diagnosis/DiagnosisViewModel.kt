package com.example.education_ai.ui.screens.diagnosis

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.education_ai.EducationAIApp
import com.example.education_ai.data.ai.AiDiagnosis
import com.example.education_ai.data.local.entity.MistakeEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DiagnosisUiState(
    val questionText: String = "",
    val imageUri: String? = null,
    val diagnosis: AiDiagnosis? = null,
    val isAnalyzing: Boolean = false,
    val error: String? = null,
    val savedToMistakes: Boolean = false,
    val userAnswer: String = "",
    val correctAnswer: String = "",
)

class DiagnosisViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as EducationAIApp).container
    private val aiService = container.aiService
    private val mistakeRepo = container.mistakeRepository

    private val _uiState = MutableStateFlow(DiagnosisUiState())
    val uiState: StateFlow<DiagnosisUiState> = _uiState.asStateFlow()

    fun setQuestion(questionText: String, imageUri: String?) {
        _uiState.value = _uiState.value.copy(
            questionText = questionText,
            imageUri = imageUri,
        )
    }

    fun updateUserAnswer(value: String) {
        _uiState.value = _uiState.value.copy(userAnswer = value)
    }

    fun updateCorrectAnswer(value: String) {
        _uiState.value = _uiState.value.copy(correctAnswer = value)
    }

    fun analyze() {
        val state = _uiState.value
        if (state.questionText.isBlank()) return

        viewModelScope.launch {
            _uiState.value = state.copy(isAnalyzing = true, error = null)
            try {
                val result = aiService.diagnose(
                    questionText = state.questionText,
                    userAnswer = state.userAnswer.ifBlank { null },
                    correctAnswer = state.correctAnswer.ifBlank { null },
                    subject = null,
                )
                _uiState.value = _uiState.value.copy(
                    diagnosis = result,
                    isAnalyzing = false,
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isAnalyzing = false,
                    error = "AI 分析失败: ${e.message}",
                )
            }
        }
    }

    fun saveToMistakes() {
        val state = _uiState.value
        val diagnosis = state.diagnosis ?: return

        viewModelScope.launch {
            try {
                val mistake = MistakeEntity(
                    subject = diagnosis.knowledgePoints.firstOrNull() ?: "未知",
                    questionText = state.questionText,
                    questionImageUri = state.imageUri,
                    userAnswer = state.userAnswer.ifBlank { null },
                    correctAnswer = state.correctAnswer.ifBlank { "待补充" },
                    diagnosis = "${diagnosis.errorTypeLabel}: ${diagnosis.analysis}",
                    knowledgePoints = diagnosis.knowledgePoints.joinToString(","),
                    difficulty = diagnosis.difficulty,
                    nextReviewAt = System.currentTimeMillis() + 24 * 60 * 60 * 1000,
                )
                mistakeRepo.addMistake(mistake)
                _uiState.value = _uiState.value.copy(savedToMistakes = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "保存失败: ${e.message}")
            }
        }
    }
}
