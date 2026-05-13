package com.example.education_ai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.education_ai.ui.theme.LabelSm
import com.example.education_ai.ui.theme.OnPrimary
import com.example.education_ai.ui.theme.Primary
import com.example.education_ai.ui.theme.SurfaceContainerLow

@Composable
fun TagChip(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = SurfaceContainerLow,
    contentColor: Color = Primary,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = LabelSm,
            color = contentColor,
        )
    }
}
