package com.f19.chat.message_lock.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.chat.message_lock.event.MessageLockEvent
import com.f19.chat.message_lock.viewmodel.MessageLockViewModel
import com.f19.chat.message_setting.event.MessageSettingEvent
import com.f19.designsystem.components.button.GradientButton
import com.f19.designsystem.constants.DeviceUtils
import com.f19.resource.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageLockScreen(
    navController: NavController,
    viewModel: MessageLockViewModel
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Khóa trang nhắn tin",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF333333),
                            letterSpacing = 0.25.sp
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = DeviceUtils.navigationBarHeight()+16.dp)
            ) {
                GradientButton(
                    text = "Thiết lập mật khẩu",
                    gradient = Brush.horizontalGradient(
                        listOf(Color(0xFF24A85D), Color(0xFF24A85D))
                    ),
                    onClick = {
                        viewModel.onEvent(MessageLockEvent.CreatePasswordMessage(navController))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 24.sp
                    )
                )
            }
        },
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // Ảnh icon khóa
            Image(
                painter = painterResource(id = R.drawable.img_lock_message),
                contentDescription = "Lock icon",
                modifier = Modifier
                    .width(192.dp)
                    .height(133.dp)
            )

            Spacer(modifier = Modifier.height(27.dp))

            // Tiêu đề
            Text(
                text = "Đảm bảo an toàn cho tin nhắn của bạn",
                style = TextStyle(
                    fontSize = 18.75.sp,
                    fontWeight = FontWeight(600),
                    color = Color(0xFF4A4A4A),

                    textAlign = TextAlign.Center,
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Danh sách mô tả
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                val descriptions = listOf(
                    "Tạo mã khóa 4 tầng bảo mật cho trang tin nhắn",
                    "Kích hoạt mã vân tay để truy cập nhanh (nếu có)",
                    "Đổi mã code tại trang cài đặt tin nhắn của ứng dụng",
                    "Nếu quên mã code bạn sẽ phải cài lại ứng dụng"
                )
                descriptions.forEach {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 8.dp)
                            .padding(horizontal = 34.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(3.dp) // kích thước đường kính hình tròn
                                .background(color = Color(0xFF333333), shape = CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = it,
                            style = TextStyle(
                                fontSize = 12.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF333333),
                                )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
