package com.example.education_ai.ui.screens.scan

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.education_ai.data.ocr.OcrSubject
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
import com.example.education_ai.ui.theme.TitleLg

@Composable
fun ScanScreen(
    onNavigateToDiagnosis: (questionText: String, imageUri: String?) -> Unit,
    modifier: Modifier = Modifier,
    initialImageUri: String? = null,
    viewModel: ScanViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(initialImageUri) {
        if (!initialImageUri.isNullOrBlank()) {
            viewModel.onImageSelected(Uri.parse(initialImageUri))
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.onImageSelected(it) }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        // For simplicity, we use gallery. Camera preview would need CameraX setup.
    }

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(title = "拍照识题")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = { galleryLauncher.launch("image/*") },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("从相册选择", style = BodyMd)
                }
                Button(
                    onClick = { galleryLauncher.launch("image/*") },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                ) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = OnPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("拍照", style = BodyMd, color = OnPrimary)
                }
            }

            // Subject selector
            SubjectSelector(
                selected = state.selectedSubject,
                onSelect = viewModel::onSubjectSelected,
            )

            // Image preview
            if (state.imageUri != null) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AsyncImage(
                        model = state.imageUri,
                        contentDescription = "题目图片",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop,
                    )
                }
            }

            // Processing indicator
            if (state.isProcessing) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Primary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("正在识别文字...", style = BodyMd, color = OnSurfaceVariant)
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
                    Text(
                        state.error!!,
                        color = Error,
                        style = BodyMd,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }

            // OCR Result
            state.ocrResult?.let { result ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = Secondary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("识别结果", style = TitleLg, color = OnBackground)
                            Spacer(modifier = Modifier.width(8.dp))
                            val subjectLabel = when (result.detectedSubject) {
                                OcrSubject.MATH -> "数学"
                                OcrSubject.ENGLISH -> "英语"
                                OcrSubject.CHINESE -> "中文"
                                OcrSubject.AUTO -> "自动"
                            }
                            com.example.education_ai.ui.components.TagChip(text = subjectLabel)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            result.fullText,
                            style = BodyMd.copy(fontWeight = FontWeight.Medium),
                            color = OnSurface,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                onNavigateToDiagnosis(result.fullText, state.imageUri?.toString())
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Primary),
                        ) {
                            Text("AI 诊断分析", style = BodyLg.copy(fontWeight = FontWeight.SemiBold), color = OnPrimary)
                        }
                    }
                }
            }

            // Empty state
            if (state.imageUri == null && !state.isProcessing) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Filled.CameraAlt,
                            contentDescription = null,
                            tint = OnSurfaceVariant,
                            modifier = Modifier.size(48.dp),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("拍照或从相册选择题目图片", style = BodyMd, color = OnSurfaceVariant)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SubjectSelector(
    selected: OcrSubject,
    onSelect: (OcrSubject) -> Unit,
) {
    val subjects = listOf(
        OcrSubject.AUTO to "自动识别",
        OcrSubject.MATH to "数学",
        OcrSubject.ENGLISH to "英语",
        OcrSubject.CHINESE to "中文",
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        subjects.forEach { (subject, label) ->
            FilterChip(
                selected = selected == subject,
                onClick = { onSelect(subject) },
                label = { Text(label, style = com.example.education_ai.ui.theme.LabelSm) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Primary,
                    selectedLabelColor = OnPrimary,
                ),
            )
        }
    }
}
