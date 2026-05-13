package com.example.education_ai.ui.screens.home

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
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PictureInPicture
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.education_ai.ui.components.AppTopBar
import com.example.education_ai.ui.components.StatCard
import com.example.education_ai.ui.theme.BodyLg
import com.example.education_ai.ui.theme.BodyMd
import com.example.education_ai.ui.theme.Error
import com.example.education_ai.ui.theme.HeadlineLg
import com.example.education_ai.ui.theme.LabelSm
import com.example.education_ai.ui.theme.OnPrimary
import com.example.education_ai.ui.theme.OnSurface
import com.example.education_ai.ui.theme.OnSurfaceVariant
import com.example.education_ai.ui.theme.Primary
import com.example.education_ai.ui.theme.SecondaryContainer
import com.example.education_ai.ui.theme.Tertiary
import com.example.education_ai.ui.theme.TitleLg
import com.example.education_ai.service.FloatingWindowService

@Composable
fun HomeScreen(
    onNavigateToScan: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AppTopBar(title = "AI 学习监督官")

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            WelcomeSection()

            StatsSection(
                studyTime = state.studyTime,
                todayMistakes = state.todayMistakes,
                reviewDueCount = state.reviewDueCount,
            )

            AISuggestionAndActionsSection(
                reviewDueCount = state.reviewDueCount,
                onNavigateToScan = onNavigateToScan,
            )

            RecentActivitySection(mistakes = state.recentMistakes)

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun WelcomeSection() {
    Column {
        Text(
            text = "你好，同学",
            style = HeadlineLg,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "继续加油学习！",
            style = BodyLg,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun StatsSection(
    studyTime: String,
    todayMistakes: Int,
    reviewDueCount: Int,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            StatCard(
                icon = Icons.Filled.Timer,
                iconTint = SecondaryContainer,
                label = "学习时长",
                value = studyTime,
                subtitle = "今日",
                modifier = Modifier.weight(1f).height(120.dp),
            )
            StatCard(
                icon = Icons.Filled.Cancel,
                iconTint = Error,
                label = "今日错题",
                value = "$todayMistakes",
                subtitle = "道题",
                modifier = Modifier.weight(1f).height(120.dp),
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            StatCard(
                icon = Icons.Filled.CheckCircle,
                iconTint = Primary,
                label = "待复习",
                value = "$reviewDueCount",
                subtitle = "道题",
                modifier = Modifier.weight(1f).height(120.dp),
            )
            StatCard(
                icon = Icons.Filled.LocalFireDepartment,
                iconTint = Tertiary,
                label = "连续天数",
                value = "1",
                subtitle = "加油！",
                modifier = Modifier.weight(1f).height(120.dp),
            )
        }
    }
}

@Composable
private fun AISuggestionAndActionsSection(
    reviewDueCount: Int,
    onNavigateToScan: () -> Unit = {},
) {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // AI Suggestion Card
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(modifier = Modifier.padding(20.dp)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "AI 智能建议",
                        style = TitleLg,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    val suggestion = if (reviewDueCount > 0) {
                        "你有 $reviewDueCount 道错题需要复习，建议今晚重点回顾这些题目。"
                    } else {
                        "暂无待复习的错题，继续保持！"
                    }
                    Text(
                        text = suggestion,
                        style = BodyMd,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    Button(
                        onClick = { },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                    ) {
                        Text(
                            text = "开始复习",
                            style = LabelSm,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }
        }

        // Quick Actions
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "快捷操作",
                    style = TitleLg,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(16.dp))
                QuickActionButton(
                    icon = Icons.Outlined.DocumentScanner,
                    label = "OCR 拍照识题",
                    onClick = onNavigateToScan,
                )
                QuickActionButton(
                    icon = Icons.Outlined.PictureInPicture,
                    label = "开启悬浮监督",
                    onClick = {
                        if (Settings.canDrawOverlays(context)) {
                            FloatingWindowService.start(context)
                        } else {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}"),
                            )
                            context.startActivity(intent)
                        }
                    },
                )
                QuickActionButton(
                    icon = Icons.Outlined.Assessment,
                    label = "查看完整报告",
                    onClick = { },
                )
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        border = ButtonDefaults.outlinedButtonBorder(enabled = true),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = BodyMd,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun RecentActivitySection(
    mistakes: List<com.example.education_ai.data.local.entity.MistakeEntity>,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "最近记录",
            style = TitleLg,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (mistakes.isEmpty()) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "还没有记录，去拍照识题吧！",
                    style = BodyMd,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(20.dp),
                )
            }
        } else {
            mistakes.forEach { mistake ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${mistake.subject} · ${mistake.questionText.take(20)}",
                                style = BodyMd,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            val timeAgo = formatTimeAgo(mistake.createdAt)
                            Text(
                                text = timeAgo,
                                style = LabelSm,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatTimeAgo(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    val minutes = diff / (1000 * 60)
    val hours = diff / (1000 * 60 * 60)
    val days = diff / (1000 * 60 * 60 * 24)
    return when {
        minutes < 1 -> "刚刚"
        minutes < 60 -> "${minutes} 分钟前"
        hours < 24 -> "${hours} 小时前"
        else -> "${days} 天前"
    }
}
