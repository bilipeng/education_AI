package com.example.education_ai.data.ai

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class GemmaProvider(private val context: Context) : AiProvider {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private var isInitialized = false

    suspend fun initialize(modelPath: String) = withContext(Dispatchers.IO) {
        // TODO: Initialize MediaPipe LLM Inference with Gemma model
        // val options = LlmInference.LlmInferenceOptions.builder()
        //     .setModelPath(modelPath)
        //     .setMaxTokens(1024)
        //     .build()
        // llmInference = LlmInference.createFromOptions(context, options)
        isInitialized = true
    }

    override suspend fun diagnose(
        questionText: String,
        userAnswer: String?,
        correctAnswer: String?,
        subject: String?,
    ): AiDiagnosis = withContext(Dispatchers.IO) {
        if (!isInitialized) {
            return@withContext AiDiagnosis(
                errorType = "not_initialized",
                errorTypeLabel = "模型未加载",
                knowledgePoints = emptyList(),
                analysis = "本地 Gemma 模型尚未加载。请先在设置中下载或选择模型文件。",
                suggestion = "请在设置中配置本地模型路径。",
                difficulty = 3,
            )
        }

        val prompt = buildPrompt(questionText, userAnswer, correctAnswer, subject)

        // TODO: Replace with actual MediaPipe LLM Inference call
        // val result = llmInference.generateResponse(prompt)
        // return parseDiagnosis(result)

        // Placeholder response for now
        AiDiagnosis(
            errorType = "placeholder",
            errorTypeLabel = "本地模型占位",
            knowledgePoints = listOf("待分析"),
            analysis = "本地 Gemma 模型推理结果将在此显示。当前为占位响应，需要加载模型文件后才能使用。",
            suggestion = "请在设置中配置 Gemma 模型文件路径以启用本地推理。",
            difficulty = 3,
        )
    }

    private fun buildPrompt(
        questionText: String,
        userAnswer: String?,
        correctAnswer: String?,
        subject: String?,
    ): String = """请分析以下错题并返回JSON格式诊断结果。

题目：$questionText
${if (!subject.isNullOrBlank()) "科目：$subject" else ""}
${if (!userAnswer.isNullOrBlank()) "学生答案：$userAnswer" else ""}
${if (!correctAnswer.isNullOrBlank()) "正确答案：$correctAnswer" else ""}

返回格式：
{"errorType":"类型","errorTypeLabel":"中文标签","knowledgePoints":["知识点"],"analysis":"分析","suggestion":"建议","difficulty":3}"""

    private fun parseDiagnosis(response: String): AiDiagnosis {
        val jsonStr = response
            .replace("```json", "")
            .replace("```", "")
            .trim()
            .let { s ->
                val start = s.indexOf('{')
                val end = s.lastIndexOf('}')
                if (start >= 0 && end > start) s.substring(start, end + 1) else s
            }

        return try {
            json.decodeFromString(AiDiagnosis.serializer(), jsonStr)
        } catch (e: Exception) {
            AiDiagnosis(
                errorType = "parse_error",
                errorTypeLabel = "解析结果",
                knowledgePoints = emptyList(),
                analysis = response,
                suggestion = "请根据分析内容复习。",
                difficulty = 3,
            )
        }
    }
}
