package com.f19.auth.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.Alignment
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
@Composable
fun GradientButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    val gradient = Brush.horizontalGradient(listOf(Color(0xFFE040FB), Color(0xFF9C27B0)))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(brush = gradient, shape = RoundedCornerShape(24.dp))
            .clickable(enabled) { if (enabled) onClick() }
            .alpha(if (enabled) 1f else 0.5f),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}