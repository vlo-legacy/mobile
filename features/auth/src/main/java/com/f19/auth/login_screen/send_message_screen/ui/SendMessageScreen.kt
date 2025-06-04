package com.f19.auth.login_screen.send_message_screen.ui

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
//import com.f19.auth.login_screen.check_otp_screen.ui.view.SimpleSnackbar
import com.f19.auth.login_screen.send_message_screen.ui.viewmodel.SendMessageViewModel
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.resource.R
import kotlinx.coroutines.launch

@Composable
fun SendMessageScreen(
    navController: NavController,
    snackbarViewModel: AppSnackbarViewModel,
    viewModel: SendMessageViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
//    val snackbarHostState = remember { SnackbarHostState() }
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Hiển thị Snackbar cho lỗi
    LaunchedEffect(state.error) {
        state.error?.let { message ->
            snackbarViewModel.showError(message)
            viewModel.clearMessage()
        }
    }

    // Hiển thị Snackbar cho thành công
    LaunchedEffect(state.successMessage) {
        state.successMessage?.let { message ->
            snackbarViewModel.showSuccess(message)
            viewModel.clearMessage()
        }
    }

    Scaffold(
//        snackbarHost = {
////            SimpleSnackbar(
////                snackbarHostState = snackbarHostState,
////                isError = state.error != null
////            )
//        },
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFFFFFF))
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
                .padding(top = 8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .height(56.dp)
                    .padding(end = 10.dp)
                    .clickable { navController.popBackStack() },
                contentAlignment = Alignment.CenterStart
            ) {
                Image(
                    painter = painterResource(id = R.drawable.arrow_back),
                    contentDescription = "Biểu tượng back",
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                textAlign = TextAlign.Start,
                text = "Xác nhận số điện thoại",
                style = TextStyle(
                    fontSize = 28.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight(600),
                    color = Color(0xFF333333)
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Vui lòng gửi nội dung dưới đây tới số 12345678 để xác nhận tài khoản",
                style = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF595959)
                )
            )
            Spacer(modifier = Modifier.height(64.dp))
            Text(
                text = "Mã xác nhận",
                textAlign = TextAlign.Start,
                modifier = Modifier
                    .fillMaxWidth()
                ,
                color = Color(0xFF595959)
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF5F5F5), RoundedCornerShape(100.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = state.phoneNumber,
                    style = TextStyle(
                        fontSize = 16.sp,
                        color = Color(0xFF333333)
                    )
                )
                Image(
                    painter = painterResource(id = R.drawable.copy),
                    contentDescription = "Sao chép số điện thoại",
                    modifier = Modifier
                        .size(20.dp)
                        .clickable {
                            clipboardManager.setText(AnnotatedString(state.phoneNumber))
                            coroutineScope.launch {
                                snackbarViewModel.showSuccess("Đã sao chép vào bộ nhớ tạm")
                            }
                        }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Button(
                    onClick = {
                        // Mở ứng dụng tin nhắn mặc định
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            data = "sms:0386113225".toUri()
                            putExtra("sms_body", state.phoneNumber)
                        }
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)

                    },
                    enabled = true,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF24A85D),
                        disabledContainerColor = Color(0xFFBDE5CE)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text(
                        text = "Sao chép và gửi ngay",
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight(600),
                            color = Color.White
                        )
                    )
                }
            }
        }
    }
}