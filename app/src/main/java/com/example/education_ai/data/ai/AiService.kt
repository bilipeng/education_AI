package com.example.education_ai.data.ai

import android.content.Context

class AiService(context: Context) {

    private val settingsStore = AiSettingsStore(context)
    private val apiProvider = ApiAiProvider(settingsStore.getConfig())
    private val gemmaProvider = GemmaProvider(context)

    private val activeProvider: AiProvider
        get() = when (settingsStore.getConfig().providerType) {
            AiProviderType.API -> apiProvider
            AiProviderType.LOCAL_GEMMA -> gemmaProvider
        }

    fun getConfig(): AiConfig = settingsStore.getConfig()

    fun saveConfig(config: AiConfig) {
        settingsStore.saveConfig(config)
        apiProvider.updateConfig(config)
    }

    fun getGemmaModelPath(): String = settingsStore.getGemmaModelPath()

    fun saveGemmaModelPath(path: String) {
        settingsStore.saveGemmaModelPath(path)
    }

    suspend fun initializeGemma() {
        val path = settingsStore.getGemmaModelPath()
        if (path.isNotBlank()) {
            gemmaProvider.initialize(path)
        }
    }

    suspend fun diagnose(
        questionText: String,
        userAnswer: String? = null,
        correctAnswer: String? = null,
        subject: String? = null,
    ): AiDiagnosis = activeProvider.diagnose(questionText, userAnswer, correctAnswer, subject)
}
