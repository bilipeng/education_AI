package com.example.education_ai

import android.app.Application
import com.example.education_ai.data.ai.AiService
import com.example.education_ai.data.local.DatabaseSeeder
import com.example.education_ai.data.local.EducationDatabase
import com.example.education_ai.data.repository.KnowledgeRepository
import com.example.education_ai.data.repository.MistakeRepository
import com.example.education_ai.data.repository.StudySessionRepository
import com.example.education_ai.data.repository.UserRepository
import com.example.education_ai.service.ReviewReminderWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class EducationAIApp : Application() {
    lateinit var container: AppContainer
        private set

    private val applicationScope = CoroutineScope(SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        DatabaseSeeder.seed(container.database, applicationScope)
        ReviewReminderWorker.schedule(this)
    }
}

class AppContainer(context: Application) {
    val database = EducationDatabase.getInstance(context)

    val mistakeRepository = MistakeRepository(database.mistakeDao())
    val studySessionRepository = StudySessionRepository(database.studySessionDao())
    val knowledgeRepository = KnowledgeRepository(database.knowledgePointDao())
    val userRepository = UserRepository(database.userDao())
    val aiService = AiService(context)
}
