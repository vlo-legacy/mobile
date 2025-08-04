package com.f19.chat.message_delete.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.ui.platform.LocalContext
import com.f19.chat.message_delete.util.MessageDeleteUtil
import com.f19.chat.message_delete.viewmodel.MessageDeleteViewModel
import android.content.Context
import android.util.Log

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageDeleteScreen(
    navController: NavController,
    viewModel: MessageDeleteViewModel
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val otpOptions = listOf("1 phút", "1 ngày", "7 ngày", "15 ngày", "Không bao giờ")
    val spamOptions = listOf("1 phút", "1 ngày", "7 ngày", "15 ngày", "Không bao giờ")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Tin nhắn tự xoá",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF333333),
                            letterSpacing = 0.25.sp,
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // --- Section OTP ---
            Text(
                text = "TỰ ĐỘNG XÓA TIN NHẮN OTP TRONG THỜI GIAN",
                style = TextStyle(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight(600),
                    color = Color(0xFF606060)
                )
            )
            Spacer(Modifier.height(5.dp))
            otpOptions.forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.setOtpDeleteOption(option)
                        } ,// Thêm padding start để thẳng hàng
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = state.otpDeleteOption == option,
                        onClick = { viewModel.setOtpDeleteOption(option) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = Color(0xFF24A85D), // Màu xanh lá khi được chọn
                            unselectedColor = Color(0xFF999999) // Màu xám khi không chọn
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = option,
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal,
                            color = if (state.otpDeleteOption == option) Color(0xFF24A85D) else Color(0xFF999999) // Màu xanh lá khi được chọn
                        )
                    )
                }
            }

            Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFF0F0F0))

            // --- Section Spam ---
            Text(
                text = "TỰ ĐỘNG XÓA TIN NHẮN SPAM TRONG THỜI GIAN",
                style = TextStyle(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight(600),
                    color = Color(0xFF606060)
                )
            )
            Spacer(Modifier.height(5.dp))
            spamOptions.forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.setSpamDeleteOption(option)
                        } ,// Thêm padding start để thẳng hàng
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = state.spamDeleteOption == option,
                        onClick = { viewModel.setSpamDeleteOption(option) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = Color(0xFF24A85D), // Màu xanh lá khi được chọn
                            unselectedColor = Color(0xFF999999) // Màu xám khi không chọn
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = option,
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal,
                            color = if (state.spamDeleteOption == option) Color(0xFF24A85D) else Color(0xFF999999) // Màu xanh lá khi được chọn
                        )
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Test button - Tạo tin nhắn test trực tiếp
            Button(
                onClick = { 
                    // Test trực tiếp trên màn hình này
                    testAutoDelete(context, state.otpDeleteOption, state.spamDeleteOption)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))
            ) {
                Text("🧪 Test Auto Delete (1 phút)")
            }
        }
    }
}

// Function test tự động xóa
private fun testAutoDelete(context: Context, otpOption: String, spamOption: String) {
    Log.d("TestAutoDelete", "=== TEST AUTO DELETE ===")
    Log.d("TestAutoDelete", "OTP Option: '$otpOption'")
    Log.d("TestAutoDelete", "Spam Option: '$spamOption'")
    
    // Tạo tin nhắn OTP test
    val otpMessageId = "test_otp_${System.currentTimeMillis()}"
    MessageDeleteUtil.scheduleMessageDelete(context, otpMessageId, "OTP", otpOption)
    Log.d("TestAutoDelete", "✅ Created OTP test message: $otpMessageId, will delete in: $otpOption")
    
    // Tạo tin nhắn Spam test
    val spamMessageId = "test_spam_${System.currentTimeMillis()}"
    MessageDeleteUtil.scheduleMessageDelete(context, spamMessageId, "SPAM", spamOption)
    Log.d("TestAutoDelete", "✅ Created SPAM test message: $spamMessageId, will delete in: $spamOption")
    
    // Hiển thị thông báo
    android.widget.Toast.makeText(
        context,
        "Đã tạo tin nhắn test!\nOTP: $otpOption\nSpam: $spamOption\nKiểm tra log để theo dõi",
        android.widget.Toast.LENGTH_LONG
    ).show()
}