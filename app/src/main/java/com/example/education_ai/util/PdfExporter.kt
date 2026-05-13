package com.example.education_ai.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import com.example.education_ai.data.local.entity.KnowledgePointEntity
import com.example.education_ai.data.local.entity.MistakeEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExporter {

    fun exportReport(
        context: Context,
        mistakes: List<MistakeEntity>,
        knowledgePoints: List<KnowledgePointEntity>,
        totalMistakes: Int,
        masteredCount: Int,
        reviewDueCount: Int,
    ): File {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        var page = document.startPage(pageInfo)
        var canvas: Canvas = page.canvas
        var y = 60f

        val titlePaint = Paint().apply {
            textSize = 24f
            isFakeBoldText = true
            color = 0xFF004AC6.toInt()
        }
        val headerPaint = Paint().apply {
            textSize = 16f
            isFakeBoldText = true
            color = 0xFF1C1B1F.toInt()
        }
        val bodyPaint = Paint().apply {
            textSize = 12f
            color = 0xFF49454F.toInt()
        }
        val linePaint = Paint().apply {
            color = 0xFFE0E0E0.toInt()
            strokeWidth = 1f
        }

        fun checkNewPage(needed: Float) {
            if (y + needed > 800) {
                document.finishPage(page)
                val newPageInfo = PdfDocument.PageInfo.Builder(595, 842, document.pages.size + 1).create()
                page = document.startPage(newPageInfo)
                canvas = page.canvas
                y = 60f
            }
        }

        // Title
        canvas.drawText("AI 学习监督官 — 学情报告", 40f, y, titlePaint)
        y += 30f
        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
        canvas.drawText("生成时间: $dateStr", 40f, y, bodyPaint)
        y += 30f
        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 30f

        // Stats
        canvas.drawText("学习概览", 40f, y, headerPaint)
        y += 25f
        canvas.drawText("总错题数: $totalMistakes", 60f, y, bodyPaint)
        y += 20f
        canvas.drawText("已掌握: $masteredCount", 60f, y, bodyPaint)
        y += 20f
        canvas.drawText("待复习: $reviewDueCount", 60f, y, bodyPaint)
        y += 30f

        // Knowledge points
        if (knowledgePoints.isNotEmpty()) {
            checkNewPage(30f + knowledgePoints.size * 20f)
            canvas.drawText("知识点掌握度", 40f, y, headerPaint)
            y += 25f
            knowledgePoints.forEach { point ->
                val pct = (point.masteryLevel * 100).toInt()
                canvas.drawText("${point.name} (${point.subject}): $pct%", 60f, y, bodyPaint)
                y += 20f
            }
            y += 20f
        }

        // Mistakes
        if (mistakes.isNotEmpty()) {
            checkNewPage(30f)
            canvas.drawText("错题记录", 40f, y, headerPaint)
            y += 25f

            mistakes.forEach { mistake ->
                checkNewPage(80f)
                canvas.drawText("科目: ${mistake.subject}", 60f, y, bodyPaint)
                y += 18f
                val question = mistake.questionText.take(60)
                canvas.drawText("题目: $question", 60f, y, bodyPaint)
                y += 18f
                canvas.drawText("诊断: ${mistake.diagnosis.take(60)}", 60f, y, bodyPaint)
                y += 18f
                canvas.drawText("知识点: ${mistake.knowledgePoints}", 60f, y, bodyPaint)
                y += 25f
                canvas.drawLine(60f, y, 555f, y, linePaint)
                y += 15f
            }
        }

        document.finishPage(page)

        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
        val fileName = "学情报告_${dateStr.replace(":", "-")}.pdf"
        val file = File(dir, fileName)
        FileOutputStream(file).use { document.writeTo(it) }
        document.close()

        return file
    }
}
