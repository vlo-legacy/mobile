package com.f19.chat.conversation.view.widget

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.chat.conversation.data_class.Seg
import com.f19.resource.R
import fzPoppins

@Composable
fun EmptyConversationState(
    selectedSeg: Seg,
    isDefaultSms: Boolean,
    smsRoleLauncher: androidx.activity.result.ActivityResultLauncher<android.content.Intent>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icon tương ứng với từng tab
        val iconRes = when (selectedSeg) {
            Seg.INBOX -> R.drawable.chat
            Seg.UNREAD -> R.drawable.chat
            Seg.OTP -> R.drawable.chat
            Seg.BLOCKED -> R.drawable.chat
        }
        
        // Text tương ứng với từng tab
        val (title, description) = when (selectedSeg) {
            Seg.INBOX -> "Hộp thư đến trống" to "Bạn chưa có cuộc trò chuyện nào"
            Seg.UNREAD -> "Không có tin nhắn chưa đọc" to "Tất cả tin nhắn đã được đọc"
            Seg.OTP -> "Không có tin nhắn OTP" to "Chưa có mã xác thực nào được gửi"
            Seg.BLOCKED -> "Không có số bị chặn" to "Bạn chưa chặn số điện thoại nào"
        }
        
        // Icon (nếu có) hoặc placeholder
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(
                    color = Color(0xFF24A85D).copy(alpha = 0.1f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Placeholder icon nếu không có icon cụ thể
            Text(
                text = when (selectedSeg) {
                    Seg.INBOX -> "📥"
                    Seg.UNREAD -> "📬"
                    Seg.OTP -> "🔐"
                    Seg.BLOCKED -> "🚫"
                },
                fontSize = 32.sp
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Title
        Text(
            text = title,
            style = TextStyle(
                fontSize = 18.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(600),
                color = Color(0xFF24A85D)
            ),
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Description
        Text(
            text = description,
            style = TextStyle(
                fontSize = 14.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = Color.Gray
            ),
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Action button tùy theo tab
        when (selectedSeg) {
            Seg.INBOX -> {
                // Nút tạo tin nhắn mới cho tab Hộp thư đến
                Button(
                    onClick = { /* TODO: Navigate to create message */ },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF24A85D)
                    ),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_pencil),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Tạo tin nhắn mới",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(500),
                            color = Color.White
                        )
                    )
                }
            }
            Seg.UNREAD -> {
                // Thông báo cho tab Chưa đọc
                Text(
                    text = "Tin nhắn mới sẽ xuất hiện ở đây",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = Color.Gray
                    ),
                    textAlign = TextAlign.Center
                )
            }
            Seg.OTP -> {
                // Thông báo cho tab OTP
                Text(
                    text = "Mã OTP sẽ xuất hiện ở đây khi được gửi",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = Color.Gray
                    ),
                    textAlign = TextAlign.Center
                )
            }
            Seg.BLOCKED -> {
                // Thông báo cho tab Chặn
                Text(
                    text = "Số điện thoại bị chặn sẽ xuất hiện ở đây",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = Color.Gray
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }
        
        // Hiển thị cảnh báo SMS mặc định nếu cần
        if (!isDefaultSms) {
            Spacer(modifier = Modifier.height(24.dp))
            // TODO: Import và sử dụng DefaultSmsWarning component
            Text(
                text = "Vui lòng đặt làm SMS mặc định để sử dụng đầy đủ tính năng",
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF856404)
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}
