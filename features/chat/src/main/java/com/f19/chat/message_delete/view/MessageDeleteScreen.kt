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
import com.f19.chat.message_delete.viewmodel.MessageDeleteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageDeleteScreen(
    navController: NavController,
    viewModel: MessageDeleteViewModel
) {
    val state by viewModel.state.collectAsState()
    val otpOptions = listOf("1 ngày", "7 ngày", "15 ngày", "Không bao giờ")
    val spamOptions = listOf("1 ngày", "7 ngày", "15 ngày", "Không bao giờ")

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
        }
    }
}