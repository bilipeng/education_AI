package com.example.education_ai.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.education_ai.data.local.entity.MistakeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MistakeDao {

    @Query("SELECT * FROM mistakes ORDER BY createdAt DESC")
    fun getAllMistakes(): Flow<List<MistakeEntity>>

    @Query("SELECT * FROM mistakes WHERE subject = :subject ORDER BY createdAt DESC")
    fun getMistakesBySubject(subject: String): Flow<List<MistakeEntity>>

    @Query("SELECT * FROM mistakes WHERE id = :id")
    fun getMistakeById(id: Long): Flow<MistakeEntity?>

    @Query("SELECT * FROM mistakes WHERE questionText LIKE '%' || :query || '%' OR knowledgePoints LIKE '%' || :query || '%'")
    fun searchMistakes(query: String): Flow<List<MistakeEntity>>

    @Query("SELECT * FROM mistakes WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun getFavoriteMistakes(): Flow<List<MistakeEntity>>

    @Query("SELECT * FROM mistakes WHERE nextReviewAt <= :now AND isMastered = 0 ORDER BY nextReviewAt ASC")
    fun getReviewDueMistakes(now: Long): Flow<List<MistakeEntity>>

    @Query("SELECT COUNT(*) FROM mistakes")
    fun getTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM mistakes WHERE createdAt >= :since")
    fun getCountSince(since: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM mistakes WHERE isMastered = 0 AND nextReviewAt <= :now")
    fun getReviewDueCount(now: Long): Flow<Int>

    @Query("SELECT DISTINCT subject FROM mistakes")
    fun getAllSubjects(): Flow<List<String>>

    @Query("SELECT * FROM mistakes ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentMistakes(limit: Int): Flow<List<MistakeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(mistake: MistakeEntity)

    @Update
    suspend fun update(mistake: MistakeEntity)

    @Delete
    suspend fun delete(mistake: MistakeEntity)

    @Query("DELETE FROM mistakes WHERE id = :id")
    suspend fun deleteById(id: Long)
}
