package com.example.education_ai.ui.screens.mistakes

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.education_ai.data.local.entity.MistakeEntity
import com.example.education_ai.ui.components.AppTopBar
import com.example.education_ai.ui.theme.BodyMd
import com.example.education_ai.ui.theme.ErrorContainer
import com.example.education_ai.ui.theme.LabelSm
import com.example.education_ai.ui.theme.OnErrorContainer
import com.example.education_ai.ui.theme.OnSurface
import com.example.education_ai.ui.theme.OnSurfaceVariant
import com.example.education_ai.ui.theme.Outline
import com.example.education_ai.ui.theme.Primary
import com.example.education_ai.ui.theme.SecondaryContainer
import com.example.education_ai.ui.theme.SurfaceContainer
import com.example.education_ai.ui.theme.SurfaceContainerHigh
import com.example.education_ai.ui.theme.SurfaceContainerLowest
import com.example.education_ai.ui.theme.TitleLg

@Composable
fun MistakesScreen(
    onMistakeClick: (Long) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: MistakesViewModel = viewModel(),
) {
    val mistakes by viewModel.mistakes.collectAsState()
    val selectedSubject by viewModel.selectedSubject.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(title = "错题本")

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Search Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.search(it) },
                        placeholder = { Text("搜索知识点...", style = BodyMd, color = Outline) },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = Outline)
                        },
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                    IconButton(
                        onClick = { },
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = "筛选", tint = OnSurfaceVariant)
                    }
                }
            }

            // Subject Tabs
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    FilterChip(
                        selected = selectedSubject == null,
                        onClick = { viewModel.selectSubject(null) },
                        label = { Text("全部", style = LabelSm) },
                        shape = RoundedCornerShape(24.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            labelColor = OnSurfaceVariant,
                        ),
                    )
                    subjects.forEach { subject ->
                        FilterChip(
                            selected = selectedSubject == subject,
                            onClick = { viewModel.selectSubject(subject) },
                            label = { Text(subject, style = LabelSm) },
                            shape = RoundedCornerShape(24.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                labelColor = OnSurfaceVariant,
                            ),
                        )
                    }
                }
            }

            // Empty state
            if (mistakes.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "还没有错题，去拍照识题吧！",
                            style = BodyMd,
                            color = OnSurfaceVariant,
                        )
                    }
                }
            }

            // Mistake Cards
            items(mistakes, key = { it.id }) { mistake ->
                MistakeCard(
                    mistake = mistake,
                    onToggleFavorite = { viewModel.toggleFavorite(mistake) },
                    onClick = { onMistakeClick(mistake.id) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MistakeCard(
    mistake: MistakeEntity,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit = {},
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Tags + Favorite
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(SurfaceContainerHigh)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = mistake.subject,
                            style = LabelSm.copy(fontSize = 11.sp),
                            color = OnSurface,
                        )
                    }
                    if (mistake.difficulty >= 4) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(ErrorContainer.copy(alpha = 0.5f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "高难度",
                                style = LabelSm.copy(fontSize = 11.sp),
                                color = OnErrorContainer,
                            )
                        }
                    }
                }
                IconButton(onClick = onToggleFavorite, modifier = Modifier.size(24.dp)) {
                    Icon(
                        imageVector = if (mistake.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = if (mistake.isFavorite) Primary else Outline,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Question + AI Diagnosis
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = mistake.subject,
                        style = LabelSm,
                        color = OnSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mistake.questionText,
                        style = BodyMd.copy(fontWeight = FontWeight.Medium),
                        color = OnSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    // AI Diagnosis chip with gradient border
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Primary, SecondaryContainer)
                                )
                            )
                            .padding(1.5.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .background(SurfaceContainerLowest)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SmartToy,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = mistake.diagnosis,
                                style = LabelSm,
                                color = OnSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
