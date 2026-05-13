package com.example.education_ai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.education_ai.data.local.dao.KnowledgePointDao
import com.example.education_ai.data.local.dao.MistakeDao
import com.example.education_ai.data.local.dao.StudySessionDao
import com.example.education_ai.data.local.dao.UserDao
import com.example.education_ai.data.local.entity.KnowledgePointEntity
import com.example.education_ai.data.local.entity.MistakeEntity
import com.example.education_ai.data.local.entity.StudySessionEntity
import com.example.education_ai.data.local.entity.UserEntity

@Database(
    entities = [
        MistakeEntity::class,
        StudySessionEntity::class,
        KnowledgePointEntity::class,
        UserEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class EducationDatabase : RoomDatabase() {
    abstract fun mistakeDao(): MistakeDao
    abstract fun studySessionDao(): StudySessionDao
    abstract fun knowledgePointDao(): KnowledgePointDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: EducationDatabase? = null

        fun getInstance(context: Context): EducationDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EducationDatabase::class.java,
                    "education_ai.db"
                ).fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
        }
    }
}
