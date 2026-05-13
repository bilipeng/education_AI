package com.example.education_ai.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.education_ai.data.local.entity.KnowledgePointEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KnowledgePointDao {

    @Query("SELECT * FROM knowledge_points ORDER BY masteryLevel ASC")
    fun getAllPoints(): Flow<List<KnowledgePointEntity>>

    @Query("SELECT * FROM knowledge_points WHERE subject = :subject ORDER BY masteryLevel ASC")
    fun getPointsBySubject(subject: String): Flow<List<KnowledgePointEntity>>

    @Query("SELECT * FROM knowledge_points ORDER BY masteryLevel ASC LIMIT :limit")
    fun getWeakestPoints(limit: Int): Flow<List<KnowledgePointEntity>>

    @Query("SELECT * FROM knowledge_points WHERE subject = :subject ORDER BY masteryLevel ASC LIMIT :limit")
    fun getWeakestPointsBySubject(subject: String, limit: Int): Flow<List<KnowledgePointEntity>>

    @Query("SELECT DISTINCT subject FROM knowledge_points")
    fun getAllSubjects(): Flow<List<String>>

    @Query("SELECT * FROM knowledge_points WHERE name = :name LIMIT 1")
    fun getPointByName(name: String): Flow<KnowledgePointEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(point: KnowledgePointEntity)

    @Update
    suspend fun update(point: KnowledgePointEntity)
}
