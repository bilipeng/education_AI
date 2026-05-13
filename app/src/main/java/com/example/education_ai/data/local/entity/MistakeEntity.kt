package com.example.education_ai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mistakes")
data class MistakeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val subject: String,
    val questionText: String,
    val questionImageUri: String? = null,
    val userAnswer: String? = null,
    val correctAnswer: String,
    val diagnosis: String,
    val knowledgePoints: String,
    val difficulty: Int = 3,
    val reviewCount: Int = 0,
    val isFavorite: Boolean = false,
    val isMastered: Boolean = false,
    val nextReviewAt: Long = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)
