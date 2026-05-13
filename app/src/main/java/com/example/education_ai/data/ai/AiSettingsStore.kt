package com.example.education_ai.data.ai

import android.content.Context
import android.content.SharedPreferences

class AiSettingsStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("ai_settings", Context.MODE_PRIVATE)

    fun getConfig(): AiConfig = AiConfig(
        providerType = AiProviderType.entries.getOrElse(
            prefs.getInt(KEY_PROVIDER_TYPE, 0)
        ) { AiProviderType.API },
        apiKey = prefs.getString(KEY_API_KEY, "") ?: "",
        baseUrl = prefs.getString(KEY_BASE_URL, "https://api.openai.com") ?: "https://api.openai.com",
        modelName = prefs.getString(KEY_MODEL_NAME, "gpt-4o-mini") ?: "gpt-4o-mini",
        maxTokens = prefs.getInt(KEY_MAX_TOKENS, 1024),
        temperature = prefs.getFloat(KEY_TEMPERATURE, 0.3f).toDouble(),
    )

    fun saveConfig(config: AiConfig) {
        prefs.edit().apply {
            putInt(KEY_PROVIDER_TYPE, config.providerType.ordinal)
            putString(KEY_API_KEY, config.apiKey)
            putString(KEY_BASE_URL, config.baseUrl)
            putString(KEY_MODEL_NAME, config.modelName)
            putInt(KEY_MAX_TOKENS, config.maxTokens)
            putFloat(KEY_TEMPERATURE, config.temperature.toFloat())
            apply()
        }
    }

    fun getGemmaModelPath(): String = prefs.getString(KEY_GEMMA_MODEL_PATH, "") ?: ""

    fun saveGemmaModelPath(path: String) {
        prefs.edit().putString(KEY_GEMMA_MODEL_PATH, path).apply()
    }

    companion object {
        private const val KEY_PROVIDER_TYPE = "provider_type"
        private const val KEY_API_KEY = "api_key"
        private const val KEY_BASE_URL = "base_url"
        private const val KEY_MODEL_NAME = "model_name"
        private const val KEY_MAX_TOKENS = "max_tokens"
        private const val KEY_TEMPERATURE = "temperature"
        private const val KEY_GEMMA_MODEL_PATH = "gemma_model_path"
    }
}
