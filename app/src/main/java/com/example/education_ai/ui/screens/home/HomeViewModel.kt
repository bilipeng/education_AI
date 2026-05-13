package com.example.education_ai.ui.screens.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.education_ai.EducationAIApp
import com.example.education_ai.data.local.entity.MistakeEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val studyTime: String = "0m",
    val todayMistakes: Int = 0,
    val totalMistakes: Int = 0,
    val reviewDueCount: Int = 0,
    val recentMistakes: List<MistakeEntity> = emptyList(),
    val isLoading: Boolean = true,
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val container = (application as EducationAIApp).container
    private val mistakeRepo = container.mistakeRepository
    private val studyRepo = container.studySessionRepository

    val uiState: StateFlow<HomeUiState> = combine(
        studyRepo.getTodayStudyTimeFormatted(),
        mistakeRepo.getTodayCount(),
        mistakeRepo.getTotalCount(),
        mistakeRepo.getReviewDueCount(),
        mistakeRepo.getRecentMistakes(3),
    ) { studyTime, todayMistakes, totalMistakes, reviewDue, recent ->
        HomeUiState(
            studyTime = studyTime,
            todayMistakes = todayMistakes,
            totalMistakes = totalMistakes,
            reviewDueCount = reviewDue,
            recentMistakes = recent,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(),
    )
}
