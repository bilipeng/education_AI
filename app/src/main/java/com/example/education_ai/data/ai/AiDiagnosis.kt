package com.example.education_ai.data.ai

import kotlinx.serialization.Serializable

@Serializable
data class AiDiagnosis(
    val errorType: String,
    val errorTypeLabel: String,
    val knowledgePoints: List<String>,
    val analysis: String,
    val suggestion: String,
    val difficulty: Int = 3,
)
