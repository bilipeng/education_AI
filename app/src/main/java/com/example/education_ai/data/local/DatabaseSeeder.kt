package com.example.education_ai.data.local

import com.example.education_ai.data.local.entity.KnowledgePointEntity
import com.example.education_ai.data.local.entity.MistakeEntity
import com.example.education_ai.data.local.entity.StudySessionEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object DatabaseSeeder {
    fun seed(database: EducationDatabase, scope: CoroutineScope) {
        scope.launch(Dispatchers.IO) {
            val existing = database.mistakeDao().getAllMistakes().first()
            if (existing.isNotEmpty()) return@launch

            // Seed mistakes
            val mistakes = listOf(
                MistakeEntity(
                    subject = "数学",
                    questionText = "解方程：3(x + 4) - 2x = 15",
                    correctAnswer = "x = 3",
                    userAnswer = "x = 5",
                    diagnosis = "计算错误：展开括号时分配错误",
                    knowledgePoints = "线性方程,括号展开",
                    difficulty = 2,
                ),
                MistakeEntity(
                    subject = "数学",
                    questionText = "已知三角形ABC中，AB=5，BC=12，AC=13，求三角形面积",
                    correctAnswer = "面积 = 30",
                    userAnswer = "面积 = 26",
                    diagnosis = "概念错误：未识别出直角三角形",
                    knowledgePoints = "勾股定理,三角形面积",
                    difficulty = 3,
                ),
                MistakeEntity(
                    subject = "英语",
                    questionText = "He ___ (go) to school every day.",
                    correctAnswer = "goes",
                    userAnswer = "go",
                    diagnosis = "语法错误：第三人称单数主谓一致",
                    knowledgePoints = "主谓一致,一般现在时",
                    difficulty = 2,
                ),
                MistakeEntity(
                    subject = "语文",
                    questionText = "春眠不觉晓，___。",
                    correctAnswer = "处处闻啼鸟",
                    userAnswer = "处处蚊子咬",
                    diagnosis = "记忆错误：古诗记忆不准确",
                    knowledgePoints = "古诗默写,春晓",
                    difficulty = 1,
                ),
                MistakeEntity(
                    subject = "数学",
                    questionText = "求内切圆阴影部分的面积，正方形边长为4",
                    correctAnswer = "16 - 4π",
                    userAnswer = "16 - 2π",
                    diagnosis = "概念错误：使用了错误的半径公式，内切圆半径应为边长的一半",
                    knowledgePoints = "几何,内切圆,面积计算",
                    difficulty = 4,
                ),
            )
            mistakes.forEach { database.mistakeDao().insert(it) }

            // Seed knowledge points
            val knowledgePoints = listOf(
                KnowledgePointEntity(name = "线性方程", subject = "数学", masteryLevel = 0.6f, totalAttempts = 5, correctAttempts = 3),
                KnowledgePointEntity(name = "勾股定理", subject = "数学", masteryLevel = 0.4f, totalAttempts = 3, correctAttempts = 1),
                KnowledgePointEntity(name = "主谓一致", subject = "英语", masteryLevel = 0.5f, totalAttempts = 4, correctAttempts = 2),
                KnowledgePointEntity(name = "古诗默写", subject = "语文", masteryLevel = 0.7f, totalAttempts = 10, correctAttempts = 7),
                KnowledgePointEntity(name = "内切圆", subject = "数学", masteryLevel = 0.3f, totalAttempts = 2, correctAttempts = 0),
                KnowledgePointEntity(name = "三角形面积", subject = "数学", masteryLevel = 0.5f, totalAttempts = 4, correctAttempts = 2),
                KnowledgePointEntity(name = "一般现在时", subject = "英语", masteryLevel = 0.6f, totalAttempts = 5, correctAttempts = 3),
            )
            knowledgePoints.forEach { database.knowledgePointDao().insert(it) }

            // Seed study sessions
            val now = System.currentTimeMillis()
            val sessions = listOf(
                StudySessionEntity(startTime = now - 2 * 60 * 60 * 1000, endTime = now - 1 * 60 * 60 * 1000, subject = "数学", questionsCount = 8, correctCount = 6),
                StudySessionEntity(startTime = now - 5 * 60 * 60 * 1000, endTime = now - 4 * 60 * 60 * 1000, subject = "英语", questionsCount = 5, correctCount = 4),
            )
            sessions.forEach { database.studySessionDao().insert(it) }
        }
    }
}
