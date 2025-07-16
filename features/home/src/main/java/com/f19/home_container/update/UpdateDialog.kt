package com.f19.home_container.update

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun UpdateDialog(
    updateMessage: String,
    updateRequired: Boolean,
    onUpdateClick: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {
            if (!updateRequired) {
                onDismiss()
            }
        },
        title = {
            Text(
                text = "📱 Cập nhật phiên bản",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        },
        text = {
            Text(
                text = updateMessage.ifEmpty { 
                    "Có phiên bản mới của ứng dụng. Vui lòng cập nhật để sử dụng các tính năng mới nhất." 
                },
                fontSize = 14.sp,
                color = Color.Black.copy(alpha = 0.8f)
            )
        },
        confirmButton = {
            Button(
                onClick = onUpdateClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50),
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Cập nhật ngay",
                    fontWeight = FontWeight.W600,
                    fontSize = 16.sp
                )
            }
        },
        dismissButton = if (!updateRequired) {
            {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = "Để sau",
                        color = Color.Gray,
                        fontSize = 16.sp
                    )
                }
            }
        } else null,
        containerColor = Color.White,
        titleContentColor = Color.Black,
        textContentColor = Color.Black
    )
} 