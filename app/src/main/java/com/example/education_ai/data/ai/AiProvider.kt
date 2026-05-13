package com.example.education_ai.data.ai

interface AiProvider {
    suspend fun diagnose(
        questionText: String,
        userAnswer: String?,
        correctAnswer: String?,
        subject: String?,
    ): AiDiagnosis
}
