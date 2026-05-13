package com.example.education_ai.data.repository

import com.example.education_ai.data.local.dao.StudySessionDao
import com.example.education_ai.data.local.entity.StudySessionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StudySessionRepository(private val dao: StudySessionDao) {

    fun getTodayStudyTimeMillis(): Flow<Long> {
        val todayStart = System.currentTimeMillis() - (System.currentTimeMillis() % (24 * 60 * 60 * 1000))
        return dao.getTotalStudyTimeSince(todayStart)
    }

    fun getTodayStudyTimeFormatted(): Flow<String> {
        return getTodayStudyTimeMillis().map { millis ->
            val hours = millis / (1000 * 60 * 60)
            val minutes = (millis % (1000 * 60 * 60)) / (1000 * 60)
            if (hours > 0) "${hours}h${minutes}m" else "${minutes}m"
        }
    }

    fun getTodaySessionCount(): Flow<Int> {
        val todayStart = System.currentTimeMillis() - (System.currentTimeMillis() % (24 * 60 * 60 * 1000))
        return dao.getSessionCountSince(todayStart)
    }

    fun getWeekStudyTimeMillis(): Flow<Long> {
        val weekStart = System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000
        return dao.getTotalStudyTimeSince(weekStart)
    }

    suspend fun startSession(subject: String? = null): Long {
        val session = StudySessionEntity(
            startTime = System.currentTimeMillis(),
            subject = subject,
        )
        dao.insert(session)
        return session.id
    }

    suspend fun endSession(id: Long) {
        dao.endSession(id, System.currentTimeMillis())
    }
}
