package com.example.education_ai.data.repository

import com.example.education_ai.data.local.dao.KnowledgePointDao
import com.example.education_ai.data.local.entity.KnowledgePointEntity
import kotlinx.coroutines.flow.Flow

class KnowledgeRepository(private val dao: KnowledgePointDao) {

    fun getAllPoints(): Flow<List<KnowledgePointEntity>> = dao.getAllPoints()

    fun getPointsBySubject(subject: String): Flow<List<KnowledgePointEntity>> =
        dao.getPointsBySubject(subject)

    fun getWeakestPoints(limit: Int = 5): Flow<List<KnowledgePointEntity>> =
        dao.getWeakestPoints(limit)

    fun getWeakestPointsBySubject(subject: String, limit: Int = 5): Flow<List<KnowledgePointEntity>> =
        dao.getWeakestPointsBySubject(subject, limit)

    fun getAllSubjects(): Flow<List<String>> = dao.getAllSubjects()

    suspend fun addPoint(point: KnowledgePointEntity) = dao.insert(point)

    suspend fun updatePoint(point: KnowledgePointEntity) = dao.update(point)

    suspend fun updateMastery(name: String, isCorrect: Boolean) {
        val existing = dao.getPointByName(name)
        existing.collect { point ->
            if (point != null) {
                val newTotal = point.totalAttempts + 1
                val newCorrect = point.correctAttempts + if (isCorrect) 1 else 0
                dao.update(
                    point.copy(
                        totalAttempts = newTotal,
                        correctAttempts = newCorrect,
                        masteryLevel = newCorrect.toFloat() / newTotal,
                    )
                )
            }
            return@collect
        }
    }
}
