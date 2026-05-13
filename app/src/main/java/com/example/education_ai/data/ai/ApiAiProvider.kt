package com.example.education_ai.data.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class ApiAiProvider(private var config: AiConfig) : AiProvider {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    fun updateConfig(newConfig: AiConfig) {
        config = newConfig
    }

    override suspend fun diagnose(
        questionText: String,
        userAnswer: String?,
        correctAnswer: String?,
        subject: String?,
    ): AiDiagnosis = withContext(Dispatchers.IO) {
        val systemPrompt = """你是一位专业的学习诊断AI助手。请分析学生的错题，给出诊断结果。

请严格按照以下JSON格式返回，不要包含任何其他内容：
{
  "errorType": "错误类型英文标识",
  "errorTypeLabel": "错误类型中文标签（如：概念错误/计算错误/粗心错误/审题错误/知识漏洞）",
  "knowledgePoints": ["涉及的知识点1", "涉及的知识点2"],
  "analysis": "详细的错因分析",
  "suggestion": "针对性的学习建议",
  "difficulty": 难度等级1-5的整数
}"""

        val userMessage = buildString {
            append("题目：$questionText")
            if (!subject.isNullOrBlank()) append("\n科目：$subject")
            if (!userAnswer.isNullOrBlank()) append("\n学生答案：$userAnswer")
            if (!correctAnswer.isNullOrBlank()) append("\n正确答案：$correctAnswer")
        }

        val requestBody = ChatRequest(
            model = config.modelName,
            messages = listOf(
                Message(role = "system", content = systemPrompt),
                Message(role = "user", content = userMessage),
            ),
            max_tokens = config.maxTokens,
            temperature = config.temperature,
        )

        val url = "${config.baseUrl.trimEnd('/')}/v1/chat/completions"
        val bodyJson = json.encodeToString(ChatRequest.serializer(), requestBody)

        val request = Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer ${config.apiKey}")
            .addHeader("Content-Type", "application/json")
            .post(bodyJson.toRequestBody("application/json".toMediaType()))
            .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string() ?: throw Exception("空响应")

        if (!response.isSuccessful) {
            throw Exception("API 请求失败 (${response.code}): $responseBody")
        }

        val chatResponse = json.decodeFromString(ChatResponse.serializer(), responseBody)
        val content = chatResponse.choices.firstOrNull()?.message?.content
            ?: throw Exception("AI 返回内容为空")

        parseDiagnosis(content)
    }

    private fun parseDiagnosis(content: String): AiDiagnosis {
        val jsonStr = content
            .replace("```json", "")
            .replace("```", "")
            .trim()

        return try {
            json.decodeFromString(AiDiagnosis.serializer(), jsonStr)
        } catch (e: Exception) {
            AiDiagnosis(
                errorType = "unknown",
                errorTypeLabel = "分析结果",
                knowledgePoints = emptyList(),
                analysis = content,
                suggestion = "请根据分析内容进行针对性复习。",
                difficulty = 3,
            )
        }
    }

    @Serializable
    private data class Message(val role: String, val content: String)

    @Serializable
    private data class ChatRequest(
        val model: String,
        val messages: List<Message>,
        val max_tokens: Int,
        val temperature: Double,
    )

    @Serializable
    private data class ChatResponse(val choices: List<Choice>)

    @Serializable
    private data class Choice(val message: MessageContent)

    @Serializable
    private data class MessageContent(val role: String, val content: String)
}
