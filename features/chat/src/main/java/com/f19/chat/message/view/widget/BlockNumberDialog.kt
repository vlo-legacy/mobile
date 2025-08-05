package com.f19.chat.message.view.widget

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fzPoppins

/**
 * Dialog chung cho việc chặn và bỏ chặn số điện thoại
 * @param isBlocking true nếu đang chặn số, false nếu đang bỏ chặn số
 * @param phoneNumber Số điện thoại cần thao tác
 * @param onDismiss Callback khi đóng dialog
 * @param onConfirm Callback khi xác nhận thao tác
 */
@Composable
fun BlockNumberDialog(
    isBlocking: Boolean,
    phoneNumber: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val title = if (isBlocking) "Chặn số điện thoại" else "Bỏ chặn số điện thoại"
    val message = if (isBlocking) {
        "Bạn có chắc chắn muốn chặn số $phoneNumber? Số này sẽ bị chặn trong ứng dụng."
    } else {
        "Bạn có chắc chắn muốn bỏ chặn số $phoneNumber? Số này sẽ có thể gửi tin nhắn lại."
    }
    val confirmText = if (isBlocking) "Chặn số" else "Bỏ chặn"
    val confirmColor = if (isBlocking) Color(0xFFE53E3E) else Color(0xFF24A85D)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                text = title,
                style = TextStyle(
                    fontSize = 18.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(600),
                    color = Color(0xFF333333)
                )
            )
        },
        text = { 
            Text(
                text = message,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF666666)
                )
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = confirmColor
                )
            ) {
                Text(
                    text = confirmText,
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500),
                        color = Color.White
                    )
                )
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                )
            ) {
                Text(
                    text = "Hủy",
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500),
                        color = Color(0xFF666666)
                    )
                )
            }
        }
    )
} 