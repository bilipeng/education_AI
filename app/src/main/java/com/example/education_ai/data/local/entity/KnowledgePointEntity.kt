package com.example.education_ai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "knowledge_points")
data class KnowledgePointEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val subject: String,
    val parent: String? = null,
    val masteryLevel: Float = 0f,
    val totalAttempts: Int = 0,
    val correctAttempts: Int = 0,
)
