package com.f19.auth.login_screen.sent_otp_screen.ui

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.f19.auth.login_screen.sent_otp_screen.ui.viewmodel.SentOtpViewModel
import com.f19.auth.login_screen.check_otp_screen.ui.SimpleSnackbar
import com.f19.common.constants.Destination
import com.f19.resource.R

@Composable
fun SentOtpScreen(
    navController: NavController,
    viewModel: SentOtpViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Hiển thị Snackbar cho lỗi
    LaunchedEffect(state.error) {
        state.error?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessage()
        }
    }

    // Hiển thị Snackbar cho thành công
    LaunchedEffect(state.successMessage) {
        state.successMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        snackbarHost = {
            SimpleSnackbar(
                snackbarHostState = snackbarHostState,
                isError = state.error != null
            )
        },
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
                text = "Chúng tôi sẽ gọi hoặc nhắn tin đến số ${state.phoneNumber}",
                style = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF595959)
                )
            )
            Spacer(modifier = Modifier.height(40.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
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
                    painter = painterResource(id = R.drawable.ar), // Giả định icon checkmark
                    contentDescription = "Đã xác nhận",
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    viewModel.sendOtp(
                        onSuccess = {
                            navController.currentBackStackEntry?.savedStateHandle?.set("phoneNumber", state.phoneNumber)
                            navController.navigate(Destination.OtpCheck.path)
                        }
                    )
                },
                enabled = !state.isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!state.isLoading) Color(0xFF24A85D) else Color(0xFFBDE5CE),
                    disabledContainerColor = Color(0xFFBDE5CE)
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = "Gửi ngay",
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