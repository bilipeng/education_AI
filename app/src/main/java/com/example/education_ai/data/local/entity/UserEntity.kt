package com.example.education_ai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: Long,
    val username: String,
    val nickname: String = "",
    val grade: String = "",
    val avatarUrl: String = "",
    val isVip: Boolean = false,
    val token: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)
