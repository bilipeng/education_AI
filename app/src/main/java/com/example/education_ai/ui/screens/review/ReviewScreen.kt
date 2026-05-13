package com.example.education_ai.ui.screens.review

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.education_ai.ui.components.AppTopBar
import com.example.education_ai.ui.theme.BodyLg
import com.example.education_ai.ui.theme.BodyMd
import com.example.education_ai.ui.theme.Error
import com.example.education_ai.ui.theme.HeadlineLg
import com.example.education_ai.ui.theme.OnBackground
import com.example.education_ai.ui.theme.OnPrimary
import com.example.education_ai.ui.theme.OnSurface
import com.example.education_ai.ui.theme.OnSurfaceVariant
import com.example.education_ai.ui.theme.Primary
import com.example.education_ai.ui.theme.Secondary
import com.example.education_ai.ui.theme.SurfaceContainerLowest
import com.example.education_ai.ui.theme.TitleLg

@Composable
fun ReviewScreen(
    mistakeId: Long? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReviewViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(mistakeId) {
        if (mistakeId != null && mistakeId > 0) {
            viewModel.loadSingle(mistakeId)
        } else {
            viewModel.loadReviewDue()
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(title = "复习模式")

        if (state.mistakes.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("没有待复习的错题", style = BodyLg, color = OnSurfaceVariant)
            }
            return
        }

        if (state.completed) {
            Box(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Secondary, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("复习完成！", style = HeadlineLg, color = OnBackground)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("你完成了 ${state.mistakes.size} 道题目的复习", style = BodyMd, color = OnSurfaceVariant)
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onBack,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                    ) {
                        Text("返回", style = BodyLg, color = OnPrimary)
                    }
                }
            }
            return
        }

        val current = state.mistakes[state.currentIndex]

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Progress
            Text(
                "第 ${state.currentIndex + 1} / ${state.mistakes.size} 题",
                style = BodyMd,
                color = OnSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Question card
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                modifier = Modifier.fillMaxWidth().weight(1f),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp).fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(current.subject, style = BodyMd, color = OnSurfaceVariant)
                    Text(current.questionText, style = TitleLg, color = OnSurface)

                    if (state.showAnswer) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("正确答案", style = BodyMd.copy(fontWeight = FontWeight.SemiBold), color = Secondary)
                        Text(current.correctAnswer, style = BodyLg, color = OnSurface)

                        if (!current.userAnswer.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("你的答案", style = BodyMd.copy(fontWeight = FontWeight.SemiBold), color = Error)
                            Text(current.userAnswer, style = BodyLg, color = OnSurface)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text("诊断", style = BodyMd.copy(fontWeight = FontWeight.SemiBold), color = OnSurface)
                        Text(current.diagnosis, style = BodyMd, color = OnSurfaceVariant)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action buttons
            if (!state.showAnswer) {
                Button(
                    onClick = viewModel::showAnswer,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                ) {
                    Icon(Icons.Filled.Visibility, contentDescription = null, tint = OnPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("查看答案", style = BodyLg.copy(fontWeight = FontWeight.SemiBold), color = OnPrimary)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = viewModel::markWrong,
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = null, tint = Error, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("还不会", style = BodyMd, color = Error)
                    }
                    Button(
                        onClick = viewModel::markCorrect,
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Secondary),
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = OnPrimary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("已掌握", style = BodyMd.copy(fontWeight = FontWeight.SemiBold), color = OnPrimary)
                    }
                }
            }
        }
    }
}
