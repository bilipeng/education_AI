package com.example.education_ai.ui.screens.scan

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.education_ai.data.ocr.MlKitOcrEngine
import com.example.education_ai.data.ocr.OcrResult
import com.example.education_ai.data.ocr.OcrSubject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ScanUiState(
    val imageUri: Uri? = null,
    val ocrResult: OcrResult? = null,
    val isProcessing: Boolean = false,
    val error: String? = null,
    val selectedSubject: OcrSubject = OcrSubject.AUTO,
)

class ScanViewModel(application: Application) : AndroidViewModel(application) {

    private val ocrEngine = MlKitOcrEngine(application)

    private val _uiState = MutableStateFlow(ScanUiState())
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    fun onImageSelected(uri: Uri) {
        _uiState.value = _uiState.value.copy(imageUri = uri, ocrResult = null, error = null)
        processImage(uri)
    }

    fun onSubjectSelected(subject: OcrSubject) {
        _uiState.value = _uiState.value.copy(selectedSubject = subject)
        // Re-process if image is already selected
        _uiState.value.imageUri?.let { processImage(it) }
    }

    private fun processImage(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isProcessing = true, error = null)
            try {
                val result = ocrEngine.recognizeFromUri(uri, _uiState.value.selectedSubject)
                _uiState.value = _uiState.value.copy(
                    ocrResult = result,
                    isProcessing = false,
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isProcessing = false,
                    error = "识别失败: ${e.message}",
                )
            }
        }
    }

    fun clear() {
        _uiState.value = ScanUiState()
    }
}
