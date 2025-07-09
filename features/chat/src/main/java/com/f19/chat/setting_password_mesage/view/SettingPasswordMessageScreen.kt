package com.f19.chat.setting_password_mesage.view

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavController
import com.f19.chat.setting_password_mesage.event.SettingPasswordMessageEvent
import com.f19.chat.setting_password_mesage.viewmodel.SettingPasswordMessageViewModel
import com.f19.chat.utils.canUseFingerprint
import com.f19.chat.utils.showBiometricPrompt
import com.f19.designsystem.components.switch.CustomIOSSwitch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingPasswordMessageScreen(
    navController: NavController,
    viewModel: SettingPasswordMessageViewModel
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    // Log trạng thái để kiểm tra
    var fingerprintError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(state) {
        Log.d("SettingPasswordMessageScreen", "UI State: isPasswordSet=${state.isPasswordSet}, isFingerprintEnabled=${state.isFingerprintEnabled}, error=${state.error}, isLoading=${state.isLoading}")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Cài đặt khóa mật khẩu",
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
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = Color(0x1A000000),
                            shape = RoundedCornerShape(size = 12.dp)
                        )
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Column {
                        Text(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            text = "Cài đặt bảo mật",
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF7A7A7A)
                            )
                        )
                        Divider(
                            color = Color(0xFFF5F5F5),
                            thickness = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Khóa mật khẩu cho tin nhắn",
                                    style = TextStyle(
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight(400),
                                        color = Color(0xFF131313)
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                CustomIOSSwitch(
                                    checked = state.isPasswordSet,
                                    onCheckedChange = {
                                        viewModel.onEvent(SettingPasswordMessageEvent.ToggleMessagePassword(it))
                                    }
                                )
                            }
                            Text(
                                text = "THAY ĐỔI MẬT KHẨU",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .padding(vertical = 5.dp)
                                    .clickable {
                                        viewModel.onEvent(SettingPasswordMessageEvent.ChangePassword)
                                    }
                            )
                            Text(
                                text = "Khi bạn thiết lập mật khẩu, bạn sẽ tăng cường bảo mật cho tin nhắn của bạn",
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight(400),
                                    color = Color(0xFF7A7A7A)
                                )
                            )
                        }
                        Divider(
                            color = Color(0xFFF5F5F5),
                            thickness = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Khóa bằng vân tay",
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight(400),
                                    color = Color(0xFF131313)
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            CustomIOSSwitch(
                                checked = state.isFingerprintEnabled,
                                onCheckedChange = { newState ->
                                    if (canUseFingerprint(context)) {
                                        showBiometricPrompt(
                                            activity = context as FragmentActivity,
                                            onSuccess = {
                                                viewModel.onEvent(SettingPasswordMessageEvent.ToggleFingerprint(newState))
                                                fingerprintError = null
                                            },
                                            onFailure = { error ->
                                                fingerprintError = "Xác thực vân tay thất bại: $error"
                                                Log.d("SettingPasswordMessageScreen", "Fingerprint auth failed: $error")
                                            }
                                        )
                                    } else {
                                        fingerprintError = "Thiết bị không hỗ trợ vân tay"
                                        Log.d("SettingPasswordMessageScreen", "Fingerprint not supported")
                                    }

                                }
                            )
                        }
                        // Hiển thị lỗi xác thực vân tay nếu có
                        fingerprintError?.let {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = it,
                                color = Color.Red,
                                fontSize = 12.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}