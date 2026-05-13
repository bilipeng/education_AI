package com.example.education_ai.data.ai

enum class AiProviderType {
    API,
    LOCAL_GEMMA,
}

data class AiConfig(
    val providerType: AiProviderType = AiProviderType.API,
    val apiKey: String = "",
    val baseUrl: String = "https://api.openai.com",
    val modelName: String = "gpt-4o-mini",
    val maxTokens: Int = 1024,
    val temperature: Double = 0.3,
)
