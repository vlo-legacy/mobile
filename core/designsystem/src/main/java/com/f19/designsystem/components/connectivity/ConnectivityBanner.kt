package com.f19.designsystem.components.connectivity

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarDuration
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun ConnectivitySnackbar(
    modifier: Modifier = Modifier
) {
    val status by rememberNetworkStatus()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(status) {
        if (status == NetworkStatus.Offline) {
            // Khi mất mạng → hiện 1.5s rồi ẩn
            snackbarHostState.showSnackbar(
                message = "Mất kết nối internet",
                duration = SnackbarDuration.Short
            )
            delay(1500)
        } else {
            // Khi có lại → hiện 1.5s rồi ẩn
            snackbarHostState.showSnackbar(
                message = "Đã kết nối lại",
                duration = SnackbarDuration.Short
            )
            delay(1500)
        }
    }

    val isOffline = status == NetworkStatus.Offline

    // Chỉ hiển thị top snackbar, không có banner
    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier
            .padding(top = 60.dp) // Cách top 60dp để không bị che bởi status bar
    ) { snackbarData ->
        Snackbar(
            snackbarData = snackbarData,
            containerColor = if (isOffline) Color(0xFFD32F2F) else Color(0xFF2E7D32),
            contentColor = Color.White,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}
