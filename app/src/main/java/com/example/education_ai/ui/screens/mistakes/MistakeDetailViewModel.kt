package com.example.education_ai.ui.screens.mistakes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.education_ai.EducationAIApp
import com.example.education_ai.data.local.entity.MistakeEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MistakeDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as EducationAIApp).container
    private val mistakeRepo = container.mistakeRepository

    private val _mistake = MutableStateFlow<MistakeEntity?>(null)
    val mistake: StateFlow<MistakeEntity?> = _mistake.asStateFlow()

    fun loadMistake(id: Long) {
        viewModelScope.launch {
            mistakeRepo.getMistakeById(id).collect { _mistake.value = it }
        }
    }

    fun toggleFavorite() {
        val m = _mistake.value ?: return
        viewModelScope.launch { mistakeRepo.toggleFavorite(m) }
    }

    fun markMastered() {
        val m = _mistake.value ?: return
        viewModelScope.launch { mistakeRepo.markMastered(m) }
    }
}
