package com.f19.designsystem.components.errorcard

import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier

@Composable
fun ErrorSnackbarHost(
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    SnackbarHost(
        hostState = snackbarHostState,
        modifier = modifier,
        snackbar = { data: SnackbarData ->
            Snackbar(
                containerColor = Color(0xFFD32F2F), // Màu đỏ
                contentColor = Color.White,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                action = {
                    data.visuals.actionLabel?.let {
                        Text(
                            it,
                            color = Color.Yellow
                        )
                    }
                }
            ) {
                Text(data.visuals.message)
            }
        }
    )
}
