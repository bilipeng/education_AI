package com.example.education_ai.data.ocr

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class MlKitOcrEngine(private val context: Context) : OcrEngine {

    private val chineseRecognizer = TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())
    private val latinRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    override suspend fun recognizeFromUri(imageUri: Uri, subject: OcrSubject): OcrResult {
        val image = InputImage.fromFilePath(context, imageUri)
        return recognize(image, subject)
    }

    override suspend fun recognizeFromBytes(imageBytes: ByteArray, subject: OcrSubject): OcrResult {
        val image = InputImage.fromByteArray(
            imageBytes, 0, 0, 0, InputImage.IMAGE_FORMAT_NV21,
        )
        return recognize(image, subject)
    }

    private suspend fun recognize(image: InputImage, subject: OcrSubject): OcrResult {
        val result = when (subject) {
            OcrSubject.ENGLISH -> recognizeWith(image, latinRecognizer)
            OcrSubject.MATH, OcrSubject.CHINESE, OcrSubject.AUTO -> recognizeWith(image, chineseRecognizer)
        }
        val processedText = when (subject) {
            OcrSubject.MATH -> postProcessMath(result.fullText)
            OcrSubject.ENGLISH -> postProcessEnglish(result.fullText)
            else -> result.fullText
        }
        val detected = if (subject == OcrSubject.AUTO) detectSubject(result.fullText) else subject
        return OcrResult(fullText = processedText, blocks = result.blocks, detectedSubject = detected)
    }

    private suspend fun recognizeWith(image: InputImage, recognizer: TextRecognizer): OcrResult =
        suspendCancellableCoroutine { cont ->
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    val blocks = visionText.textBlocks.map { block ->
                        TextBlock(text = block.text, confidence = block.lines.firstOrNull()?.confidence ?: 0f)
                    }
                    cont.resume(OcrResult(fullText = visionText.text, blocks = blocks))
                }
                .addOnFailureListener { e ->
                    cont.resumeWithException(e)
                }
        }

    private fun postProcessMath(text: String): String {
        var result = text
        // Common OCR misreads in math context
        result = result.replace("×", "*").replace("÷", "/")
        result = result.replace("。", ".")  // Chinese period in numbers
        result = result.replace("，", ",")  // Chinese comma in numbers
        result = result.replace("（", "(").replace("）", ")")
        result = result.replace("【", "[").replace("】", "]")
        // Fix common misreads: O→0, l→1 in numeric context
        result = result.replace(Regex("(?<=\\d)[Oo](?=\\d)"), "0")
        result = result.replace(Regex("(?<=\\d)[lI](?=\\d)"), "1")
        // Clean up extra whitespace around operators
        result = result.replace(Regex("\\s*([+\\-*/=])\\s*"), " $1 ")
        return result.trim()
    }

    private fun postProcessEnglish(text: String): String {
        var result = text
        // Fix common English OCR issues
        result = result.replace("。", ".")
        result = result.replace("，", ",")
        result = result.replace(""", "\"").replace(""", "\"")
        result = result.replace("'", "'").replace("'", "'")
        return result.trim()
    }

    private fun detectSubject(text: String): OcrSubject {
        val hasChinese = text.any { it.code in 0x4E00..0x9FFF }
        val hasEnglish = text.any { it in 'A'..'Z' || it in 'a'..'z' }
        val hasMathSymbols = text.contains(Regex("[+\\-*/=∫∑√∞≈≠≤≥]"))
        val hasEquation = text.contains(Regex("\\d+\\s*[+\\-*/=]\\s*\\d+"))

        return when {
            hasMathSymbols || hasEquation -> OcrSubject.MATH
            hasEnglish && !hasChinese -> OcrSubject.ENGLISH
            hasChinese -> OcrSubject.CHINESE
            else -> OcrSubject.CHINESE
        }
    }
}
