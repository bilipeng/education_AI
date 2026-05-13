package com.example.education_ai.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.education_ai.EducationAIApp
import com.example.education_ai.data.ai.AiConfig
import com.example.education_ai.data.ai.AiProviderType
import com.example.education_ai.ui.components.AppTopBar
import com.example.education_ai.ui.theme.BodyLg
import com.example.education_ai.ui.theme.BodyMd
import com.example.education_ai.ui.theme.OnBackground
import com.example.education_ai.ui.theme.OnPrimary
import com.example.education_ai.ui.theme.OnSurface
import com.example.education_ai.ui.theme.OnSurfaceVariant
import com.example.education_ai.ui.theme.Primary
import com.example.education_ai.ui.theme.Secondary
import com.example.education_ai.ui.theme.SurfaceContainerLowest
import com.example.education_ai.ui.theme.TitleLg

private val presetModels = listOf(
    "gpt-4o-mini" to "OpenAI GPT-4o Mini",
    "gpt-4o" to "OpenAI GPT-4o",
    "claude-sonnet-4-20250514" to "Claude Sonnet 4",
    "gemini-2.0-flash" to "Gemini 2.0 Flash",
    "qwen-turbo" to "通义千问 Turbo",
    "deepseek-chat" to "DeepSeek Chat",
)

private val presetBaseUrl = listOf(
    "https://api.openai.com" to "OpenAI 官方",
    "https://api.anthropic.com" to "Anthropic (Claude)",
    "https://generativelanguage.googleapis.com" to "Google (Gemini)",
    "https://dashscope.aliyuncs.com/compatible-mode" to "阿里通义千问",
    "https://api.deepseek.com" to "DeepSeek",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiSettingsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val container = (context.applicationContext as EducationAIApp).container
    val aiService = container.aiService

    var providerType by remember { mutableStateOf(AiProviderType.API) }
    var apiKey by remember { mutableStateOf("") }
    var baseUrl by remember { mutableStateOf("https://api.openai.com") }
    var modelName by remember { mutableStateOf("gpt-4o-mini") }
    var saved by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val config = aiService.getConfig()
        providerType = config.providerType
        apiKey = config.apiKey
        baseUrl = config.baseUrl
        modelName = config.modelName
    }

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(title = "AI 模型设置")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Provider type
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("模型来源", style = TitleLg, color = OnBackground)
                    Spacer(modifier = Modifier.height(12.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = providerType == AiProviderType.API,
                            onClick = { providerType = AiProviderType.API },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        ) { Text("云端 API") }
                        SegmentedButton(
                            selected = providerType == AiProviderType.LOCAL_GEMMA,
                            onClick = { providerType = AiProviderType.LOCAL_GEMMA },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        ) { Text("本地 Gemma") }
                    }
                }
            }

            if (providerType == AiProviderType.API) {
                // API Key
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("API 配置", style = TitleLg, color = OnBackground)
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = apiKey,
                            onValueChange = { apiKey = it },
                            label = { Text("API Key") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Base URL dropdown
                        var baseUrlExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = baseUrlExpanded,
                            onExpandedChange = { baseUrlExpanded = !baseUrlExpanded },
                        ) {
                            OutlinedTextField(
                                value = baseUrl,
                                onValueChange = { baseUrl = it },
                                label = { Text("请求地址 (Base URL)") },
                                modifier = Modifier.fillMaxWidth().menuAnchor(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(baseUrlExpanded) },
                            )
                            ExposedDropdownMenu(
                                expanded = baseUrlExpanded,
                                onDismissRequest = { baseUrlExpanded = false },
                            ) {
                                presetBaseUrl.forEach { (url, name) ->
                                    DropdownMenuItem(
                                        text = { Text("$name\n$url", style = BodyMd) },
                                        onClick = {
                                            baseUrl = url
                                            baseUrlExpanded = false
                                        },
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Model name dropdown
                        var modelExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = modelExpanded,
                            onExpandedChange = { modelExpanded = !modelExpanded },
                        ) {
                            OutlinedTextField(
                                value = modelName,
                                onValueChange = { modelName = it },
                                label = { Text("模型名称") },
                                modifier = Modifier.fillMaxWidth().menuAnchor(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(modelExpanded) },
                            )
                            ExposedDropdownMenu(
                                expanded = modelExpanded,
                                onDismissRequest = { modelExpanded = false },
                            ) {
                                presetModels.forEach { (model, name) ->
                                    DropdownMenuItem(
                                        text = { Text("$name ($model)") },
                                        onClick = {
                                            modelName = model
                                            modelExpanded = false
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Gemma local model
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.SmartToy, contentDescription = null, tint = Secondary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("本地 Gemma 模型", style = TitleLg, color = OnBackground)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "使用 Google AI Edge / LiteRT 在手机端运行 Gemma 模型，无需联网。\n\n请将量化后的 .tflite 模型文件放入手机存储，然后在下方填入路径。",
                            style = BodyMd,
                            color = OnSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        var modelPath by remember { mutableStateOf(aiService.getGemmaModelPath()) }
                        OutlinedTextField(
                            value = modelPath,
                            onValueChange = { modelPath = it },
                            label = { Text("模型文件路径") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            placeholder = { Text("/storage/emulated/0/Download/gemma.tflite") },
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                aiService.saveGemmaModelPath(modelPath)
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Secondary),
                        ) {
                            Text("保存路径", color = OnPrimary, style = BodyMd)
                        }
                    }
                }
            }

            // Save button
            Button(
                onClick = {
                    aiService.saveConfig(
                        AiConfig(
                            providerType = providerType,
                            apiKey = apiKey,
                            baseUrl = baseUrl,
                            modelName = modelName,
                        )
                    )
                    saved = true
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = OnPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (saved) "已保存" else "保存设置",
                    style = BodyLg.copy(fontWeight = FontWeight.SemiBold),
                    color = OnPrimary,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
