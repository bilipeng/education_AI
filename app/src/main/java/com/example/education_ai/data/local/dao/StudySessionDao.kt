package com.example.education_ai.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.education_ai.data.local.entity.StudySessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudySessionDao {

    @Query("SELECT * FROM study_sessions ORDER BY startTime DESC")
    fun getAllSessions(): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions WHERE startTime >= :since ORDER BY startTime DESC")
    fun getSessionsSince(since: Long): Flow<List<StudySessionEntity>>

    @Query("SELECT COALESCE(SUM(endTime - startTime), 0) FROM study_sessions WHERE startTime >= :since")
    fun getTotalStudyTimeSince(since: Long): Flow<Long>

    @Query("SELECT COUNT(*) FROM study_sessions WHERE startTime >= :since")
    fun getSessionCountSince(since: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: StudySessionEntity)

    @Query("UPDATE study_sessions SET endTime = :endTime WHERE id = :id")
    suspend fun endSession(id: Long, endTime: Long)
}
