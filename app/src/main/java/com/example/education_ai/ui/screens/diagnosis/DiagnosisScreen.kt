package com.example.education_ai.ui.screens.diagnosis

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.education_ai.ui.components.AppTopBar
import com.example.education_ai.ui.theme.BodyLg
import com.example.education_ai.ui.theme.BodyMd
import com.example.education_ai.ui.theme.Error
import com.example.education_ai.ui.theme.OnBackground
import com.example.education_ai.ui.theme.OnPrimary
import com.example.education_ai.ui.theme.OnSurface
import com.example.education_ai.ui.theme.OnSurfaceVariant
import com.example.education_ai.ui.theme.Primary
import com.example.education_ai.ui.theme.Secondary
import com.example.education_ai.ui.theme.SurfaceContainer
import com.example.education_ai.ui.theme.SurfaceContainerLowest
import com.example.education_ai.ui.theme.Tertiary
import com.example.education_ai.ui.theme.TitleLg

@Composable
fun DiagnosisScreen(
    questionText: String,
    imageUri: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DiagnosisViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(questionText) {
        viewModel.setQuestion(questionText, imageUri)
        viewModel.analyze()
    }

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(title = "AI 诊断")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Question card
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("题目内容", style = TitleLg, color = OnBackground)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(state.questionText, style = BodyMd, color = OnSurface)
                }
            }

            // User answer input
            OutlinedTextField(
                value = state.userAnswer,
                onValueChange = viewModel::updateUserAnswer,
                label = { Text("你的答案（可选）") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
            )

            OutlinedTextField(
                value = state.correctAnswer,
                onValueChange = viewModel::updateCorrectAnswer,
                label = { Text("正确答案（可选）") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
            )

            // Re-analyze button
            OutlinedButton(
                onClick = viewModel::analyze,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = !state.isAnalyzing,
            ) {
                Icon(Icons.Outlined.SmartToy, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("重新分析", style = BodyMd)
            }

            // Loading
            if (state.isAnalyzing) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Primary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("AI 正在分析...", style = BodyMd, color = OnSurfaceVariant)
                    }
                }
            }

            // Error
            if (state.error != null) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = Error, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(state.error!!, color = Error, style = BodyMd)
                    }
                }
            }

            // Diagnosis result
            state.diagnosis?.let { diagnosis ->
                DiagnosisResultCard(diagnosis)

                // Save button
                Button(
                    onClick = viewModel::saveToMistakes,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                    enabled = !state.savedToMistakes,
                ) {
                    Icon(
                        if (state.savedToMistakes) Icons.Filled.CheckCircle else Icons.Filled.Save,
                        contentDescription = null,
                        tint = OnPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (state.savedToMistakes) "已保存到错题本" else "保存到错题本",
                        style = BodyLg.copy(fontWeight = FontWeight.SemiBold),
                        color = OnPrimary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DiagnosisResultCard(diagnosis: com.example.education_ai.data.ai.AiDiagnosis) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.SmartToy, contentDescription = null, tint = Primary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("AI 诊断结果", style = TitleLg, color = OnBackground)
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Error type
            DiagnosisItem(label = "错误类型", value = diagnosis.errorTypeLabel, icon = Icons.Filled.Warning, tint = Tertiary)

            // Knowledge points
            if (diagnosis.knowledgePoints.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text("涉及知识点", style = BodyMd.copy(fontWeight = FontWeight.SemiBold), color = OnSurface)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    diagnosis.knowledgePoints.forEach { point ->
                        Box(
                            modifier = Modifier
                                .padding(bottom = 4.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(SurfaceContainer)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(point, style = BodyMd, color = OnSurface)
                        }
                    }
                }
            }

            // Analysis
            Spacer(modifier = Modifier.height(12.dp))
            DiagnosisItem(label = "详细分析", value = diagnosis.analysis, icon = Icons.Filled.Lightbulb, tint = Secondary)

            // Suggestion
            Spacer(modifier = Modifier.height(12.dp))
            DiagnosisItem(label = "学习建议", value = diagnosis.suggestion, icon = Icons.Filled.Lightbulb, tint = Primary)

            // Difficulty
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("难度等级：", style = BodyMd, color = OnSurfaceVariant)
                Text("⭐".repeat(diagnosis.difficulty.coerceIn(1, 5)), style = BodyMd)
            }
        }
    }
}

@Composable
private fun DiagnosisItem(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: androidx.compose.ui.graphics.Color,
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, style = BodyMd.copy(fontWeight = FontWeight.SemiBold), color = OnSurface)
        }
        Text(value, style = BodyMd, color = OnSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
    }
}
