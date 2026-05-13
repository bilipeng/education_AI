package com.example.education_ai.ui.screens.analysis

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.education_ai.data.local.entity.KnowledgePointEntity
import com.example.education_ai.ui.components.AppTopBar
import com.example.education_ai.ui.components.charts.RadarChart
import com.example.education_ai.ui.components.charts.RadarChartData
import com.example.education_ai.ui.theme.BodyLg
import com.example.education_ai.ui.theme.BodyMd
import com.example.education_ai.ui.theme.Error
import com.example.education_ai.ui.theme.HeadlineLg
import com.example.education_ai.ui.theme.LabelSm
import com.example.education_ai.ui.theme.OnBackground
import com.example.education_ai.ui.theme.OnPrimary
import com.example.education_ai.ui.theme.OnSurface
import com.example.education_ai.ui.theme.OnSurfaceVariant
import com.example.education_ai.ui.theme.OutlineVariant
import com.example.education_ai.ui.theme.Primary
import com.example.education_ai.ui.theme.Secondary
import com.example.education_ai.ui.theme.SecondaryContainer
import com.example.education_ai.ui.theme.SurfaceContainer
import com.example.education_ai.ui.theme.SurfaceContainerHigh
import com.example.education_ai.ui.theme.SurfaceContainerLow
import com.example.education_ai.ui.theme.SurfaceContainerLowest
import com.example.education_ai.ui.theme.Tertiary
import com.example.education_ai.ui.theme.TertiaryContainer
import com.example.education_ai.ui.theme.TertiaryFixedDim
import com.example.education_ai.ui.theme.TitleLg

@Composable
fun AnalysisScreen(
    modifier: Modifier = Modifier,
    viewModel: AnalysisViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val exportedFile by viewModel.exportedFile.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(exportedFile) {
        exportedFile?.let {
            Toast.makeText(context, "PDF 已导出: ${it.name}", Toast.LENGTH_LONG).show()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AppTopBar(title = "学情报告")

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("学情报告", style = HeadlineLg, color = OnBackground)
                    Text("学习进度的综合分析。", style = BodyMd, color = OnSurfaceVariant)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { }, shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("本周", style = LabelSm)
                }
                Button(onClick = viewModel::exportPdf, shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("导出 PDF", style = LabelSm)
                }
            }

            // Stats Overview
            StatsOverviewCard(
                totalMistakes = state.totalMistakes,
                masteredCount = state.masteredCount,
                reviewDueCount = state.reviewDueCount,
            )

            // AI Advice
            AIAdviceCard(
                weakPoints = state.weakPoints,
                masteredCount = state.masteredCount,
            )

            // Subject Distribution
            if (state.subjectDistribution.isNotEmpty()) {
                SubjectDistributionCard(distribution = state.subjectDistribution)
            }

            // Knowledge Radar Chart
            if (state.knowledgePoints.isNotEmpty()) {
                KnowledgeRadarCard(knowledgePoints = state.knowledgePoints)
            }

            // Weak Knowledge
            if (state.weakPoints.isNotEmpty()) {
                WeakKnowledgeCard(weakPoints = state.weakPoints)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatsOverviewCard(
    totalMistakes: Int,
    masteredCount: Int,
    reviewDueCount: Int,
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.TrendingUp, contentDescription = null, tint = SecondaryContainer, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("学习概览", style = TitleLg, color = OnBackground)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                StatItem("总错题", "$totalMistakes", Primary)
                StatItem("已掌握", "$masteredCount", Secondary)
                StatItem("待复习", "$reviewDueCount", Error)
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = HeadlineLg.copy(fontSize = 36.sp), color = color)
        Text(label, style = LabelSm, color = OnSurfaceVariant)
    }
}

@Composable
private fun AIAdviceCard(
    weakPoints: List<KnowledgePointEntity>,
    masteredCount: Int,
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.TrendingUp, contentDescription = null, tint = Primary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("AI 助手建议", style = TitleLg, color = OnBackground)
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (weakPoints.isNotEmpty()) {
                AdviceItem(
                    icon = Icons.Outlined.Lightbulb,
                    iconTint = Secondary,
                    title = "重点关注",
                    description = "以下知识点掌握度较低：${weakPoints.take(3).joinToString("、") { it.name }}。建议优先复习。",
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (masteredCount > 0) {
                AdviceItem(
                    icon = Icons.Outlined.Psychology,
                    iconTint = TertiaryContainer,
                    title = "积极反馈",
                    description = "你已经掌握了 $masteredCount 道错题，继续加油！",
                )
            }
        }
    }
}

@Composable
private fun AdviceItem(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    description: String,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(SurfaceContainerLow)
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, style = LabelSm.copy(fontWeight = FontWeight.SemiBold), color = OnBackground)
            }
            Text(description, style = BodyMd, color = OnSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
private fun SubjectDistributionCard(distribution: Map<String, Int>) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Radar, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("科目分布", style = TitleLg, color = OnBackground)
            }
            Spacer(modifier = Modifier.height(16.dp))
            val total = distribution.values.sum().toFloat()
            val colors = listOf(Primary, Secondary, Tertiary, SecondaryContainer, TertiaryContainer)
            distribution.entries.forEachIndexed { index, (subject, count) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(colors[index % colors.size])
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(subject, style = BodyMd, color = OnSurface, modifier = Modifier.weight(1f))
                    Text("$count 题", style = LabelSm, color = OnSurfaceVariant)
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .width(100.dp)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(SurfaceContainer)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(count / total)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(colors[index % colors.size])
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeakKnowledgeCard(weakPoints: List<KnowledgePointEntity>) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = Error, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("薄弱知识点", style = TitleLg, color = OnBackground)
            }
            Spacer(modifier = Modifier.height(16.dp))
            weakPoints.forEach { point ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(point.name, style = BodyMd.copy(fontWeight = FontWeight.Medium), color = OnSurface)
                        Text(
                            "${point.subject} · 掌握度 ${(point.masteryLevel * 100).toInt()}%",
                            style = LabelSm,
                            color = OnSurfaceVariant,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(80.dp)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(SurfaceContainer)
                    ) {
                        val color = when {
                            point.masteryLevel < 0.4f -> Error
                            point.masteryLevel < 0.7f -> TertiaryFixedDim
                            else -> Secondary
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(point.masteryLevel)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(color)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KnowledgeRadarCard(knowledgePoints: List<com.example.education_ai.data.local.entity.KnowledgePointEntity>) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.ShowChart, contentDescription = null, tint = Primary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("知识掌握雷达图", style = TitleLg, color = OnBackground)
            }
            Spacer(modifier = Modifier.height(16.dp))

            val chartData = knowledgePoints.take(8).map { point ->
                RadarChartData(label = point.name, value = point.masteryLevel)
            }

            if (chartData.size >= 3) {
                RadarChart(
                    data = chartData,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(12.dp))

                chartData.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(item.label, style = BodyMd, color = OnSurface, modifier = Modifier.weight(1f))
                        Text("${(item.value * 100).toInt()}%", style = LabelSm, color = OnSurfaceVariant)
                    }
                }
            } else {
                Text("需要至少 3 个知识点才能显示雷达图", style = BodyMd, color = OnSurfaceVariant)
            }
        }
    }
}
