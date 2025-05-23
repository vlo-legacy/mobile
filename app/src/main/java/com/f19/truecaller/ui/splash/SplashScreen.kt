package com.f19.truecaller.ui.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    // LaunchedEffect để delay và gọi callback
    LaunchedEffect(Unit) {
        delay(1500L)  // giữ màn splash 1.5s
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color(0xFF001E5E)), // màu navy
        contentAlignment = Alignment.Center
    ) {
        // Logo text ở giữa
        Text(
            text = "VLO",
            style = MaterialTheme.typography.displayMedium.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        )
        // Phiên bản ở dưới chân màn hình
        Text(
            text = "Phiên bản: 1.0",
            style = MaterialTheme.typography.bodySmall.copy(color = Color.White),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        )
    }
}