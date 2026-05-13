package com.example.education_ai.data.repository

import com.example.education_ai.data.local.dao.MistakeDao
import com.example.education_ai.data.local.entity.MistakeEntity
import kotlinx.coroutines.flow.Flow

class MistakeRepository(private val dao: MistakeDao) {

    fun getAllMistakes(): Flow<List<MistakeEntity>> = dao.getAllMistakes()

    fun getMistakesBySubject(subject: String): Flow<List<MistakeEntity>> =
        dao.getMistakesBySubject(subject)

    fun getMistakeById(id: Long): Flow<MistakeEntity?> = dao.getMistakeById(id)

    fun searchMistakes(query: String): Flow<List<MistakeEntity>> = dao.searchMistakes(query)

    fun getFavoriteMistakes(): Flow<List<MistakeEntity>> = dao.getFavoriteMistakes()

    fun getReviewDueMistakes(): Flow<List<MistakeEntity>> =
        dao.getReviewDueMistakes(System.currentTimeMillis())

    fun getTotalCount(): Flow<Int> = dao.getTotalCount()

    fun getTodayCount(): Flow<Int> {
        val todayStart = System.currentTimeMillis() - (System.currentTimeMillis() % (24 * 60 * 60 * 1000))
        return dao.getCountSince(todayStart)
    }

    fun getReviewDueCount(): Flow<Int> = dao.getReviewDueCount(System.currentTimeMillis())

    fun getAllSubjects(): Flow<List<String>> = dao.getAllSubjects()

    fun getRecentMistakes(limit: Int = 5): Flow<List<MistakeEntity>> = dao.getRecentMistakes(limit)

    suspend fun addMistake(mistake: MistakeEntity) = dao.insert(mistake)

    suspend fun updateMistake(mistake: MistakeEntity) = dao.update(mistake)

    suspend fun deleteMistake(id: Long) = dao.deleteById(id)

    suspend fun toggleFavorite(mistake: MistakeEntity) {
        dao.update(mistake.copy(isFavorite = !mistake.isFavorite, updatedAt = System.currentTimeMillis()))
    }

    suspend fun markMastered(mistake: MistakeEntity) {
        dao.update(mistake.copy(isMastered = true, updatedAt = System.currentTimeMillis()))
    }
}
