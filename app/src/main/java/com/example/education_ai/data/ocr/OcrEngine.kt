package com.example.education_ai.data.ocr

import android.net.Uri

enum class OcrSubject {
    CHINESE,   // 中文为主（语文、历史等）
    MATH,      // 数学（含公式）
    ENGLISH,   // 英语
    AUTO,      // 自动识别
}

data class OcrResult(
    val fullText: String,
    val blocks: List<TextBlock>,
    val detectedSubject: OcrSubject = OcrSubject.AUTO,
)

data class TextBlock(
    val text: String,
    val confidence: Float = 0f,
)

interface OcrEngine {
    suspend fun recognizeFromUri(imageUri: Uri, subject: OcrSubject = OcrSubject.AUTO): OcrResult
    suspend fun recognizeFromBytes(imageBytes: ByteArray, subject: OcrSubject = OcrSubject.AUTO): OcrResult
}
