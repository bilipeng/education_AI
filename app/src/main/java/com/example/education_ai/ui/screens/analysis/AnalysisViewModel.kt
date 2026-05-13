package com.example.education_ai.ui.screens.analysis

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.education_ai.EducationAIApp
import com.example.education_ai.data.local.entity.KnowledgePointEntity
import com.example.education_ai.data.local.entity.MistakeEntity
import com.example.education_ai.util.PdfExporter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

data class AnalysisUiState(
    val totalMistakes: Int = 0,
    val masteredCount: Int = 0,
    val reviewDueCount: Int = 0,
    val weakPoints: List<KnowledgePointEntity> = emptyList(),
    val recentMistakes: List<MistakeEntity> = emptyList(),
    val subjectDistribution: Map<String, Int> = emptyMap(),
    val knowledgePoints: List<KnowledgePointEntity> = emptyList(),
    val isLoading: Boolean = true,
)

class AnalysisViewModel(application: Application) : AndroidViewModel(application) {
    private val container = (application as EducationAIApp).container
    private val mistakeRepo = container.mistakeRepository
    private val knowledgeRepo = container.knowledgeRepository

    private val _exportedFile = MutableStateFlow<File?>(null)
    val exportedFile: StateFlow<File?> = _exportedFile.asStateFlow()

    fun exportPdf() {
        val state = uiState.value
        viewModelScope.launch {
            try {
                val file = PdfExporter.exportReport(
                    context = getApplication(),
                    mistakes = state.recentMistakes,
                    knowledgePoints = state.knowledgePoints,
                    totalMistakes = state.totalMistakes,
                    masteredCount = state.masteredCount,
                    reviewDueCount = state.reviewDueCount,
                )
                _exportedFile.value = file
            } catch (_: Exception) { }
        }
    }

    val uiState: StateFlow<AnalysisUiState> = combine(
        mistakeRepo.getTotalCount(),
        mistakeRepo.getReviewDueCount(),
        knowledgeRepo.getWeakestPoints(5),
        mistakeRepo.getAllMistakes(),
        knowledgeRepo.getAllPoints(),
    ) { total, reviewDue, weakPoints, mistakes, allKnowledge ->
        val mastered = mistakes.count { it.isMastered }
        val distribution = mistakes.groupBy { it.subject }.mapValues { it.value.size }
        AnalysisUiState(
            totalMistakes = total,
            masteredCount = mastered,
            reviewDueCount = reviewDue,
            weakPoints = weakPoints,
            recentMistakes = mistakes.take(5),
            subjectDistribution = distribution,
            knowledgePoints = allKnowledge,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AnalysisUiState(),
    )
}
