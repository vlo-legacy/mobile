package com.f19.truecaller

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun GlobalSnackBarHost(snackBarHostState: SnackbarHostState) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 60.dp),       // cách đáy 60dp
        contentAlignment = Alignment.BottomCenter
    ) {
        SnackbarHost(
            hostState = snackBarHostState,
            modifier = Modifier.padding(horizontal = 20.dp), // padding trái/ phải 20dp
            snackbar = { data ->
                val bgColor = when (data.visuals.actionLabel) {
                    "error"   -> Color(0xFFD32F2F)
                    "success" -> Color(0xFF25D366)
                    "info"    -> Color(0xFF323232)
                    else      -> Color(0xFF323232)
                }

                Snackbar(
                    containerColor = bgColor,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(12.dp),
                    action = {
                        data.visuals.actionLabel?.let { label ->
                            TextButton(onClick = { data.performAction() }) {
                                Text(text = label, color = Color.White)
                            }
                        }
                    }
                ) {
                    // Luôn hiện message ở đây, không đặt trong phần action
                    Text(text = data.visuals.message)
                }
            }
        )
    }
}
