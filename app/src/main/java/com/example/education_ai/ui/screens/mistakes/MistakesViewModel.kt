package com.example.education_ai.ui.screens.mistakes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.education_ai.EducationAIApp
import com.example.education_ai.data.local.entity.MistakeEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MistakesViewModel(application: Application) : AndroidViewModel(application) {
    private val container = (application as EducationAIApp).container
    private val mistakeRepo = container.mistakeRepository

    private val _selectedSubject = MutableStateFlow<String?>(null)
    val selectedSubject: StateFlow<String?> = _selectedSubject

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val subjects: StateFlow<List<String>> = mistakeRepo.getAllSubjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mistakes: StateFlow<List<MistakeEntity>> = _selectedSubject
        .flatMapLatest { subject ->
            if (subject == null) {
                mistakeRepo.getAllMistakes()
            } else {
                mistakeRepo.getMistakesBySubject(subject)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectSubject(subject: String?) {
        _selectedSubject.value = subject
    }

    fun search(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavorite(mistake: MistakeEntity) {
        viewModelScope.launch {
            mistakeRepo.toggleFavorite(mistake)
        }
    }

    fun deleteMistake(id: Long) {
        viewModelScope.launch {
            mistakeRepo.deleteMistake(id)
        }
    }
}
