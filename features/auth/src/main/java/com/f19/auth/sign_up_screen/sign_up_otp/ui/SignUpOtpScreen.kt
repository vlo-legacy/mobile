package com.f19.auth.sign_up_screen.sign_up_otp.ui

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.f19.auth.login_screen.check_otp_screen.ui.viewmodel.OtpCheckViewModel
import com.f19.auth.sign_up_screen.sign_up_otp.ui.viewmodel.SignUpOtpViewModel
import com.f19.common.constants.Destination
import com.f19.designsystem.components.button.GradientButton
import com.f19.designsystem.components.otpview.CustomOtpView
import com.f19.resource.R

@Composable
fun SignUpOtpScreen(
    phoneNumber: String,
    viewModel: SignUpOtpViewModel = viewModel(),
    navController: NavController
) {
    val otp by viewModel.otp.collectAsState()
    val countdown by viewModel.countdown.collectAsState()
    val context = LocalContext.current // Lấy context trong composable

    LaunchedEffect(Unit) {
        viewModel.startCountdown()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_sign_up),
            contentDescription = "Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(145.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp))
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.5f),
                        RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp)
                    )
                    .background(Color.White.copy(alpha = 0.1f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Đăng nhập bằng OTP",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Start
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Nhập mã 5 chữ số mà chúng tôi vừa gửi đến số điện thoại \n$phoneNumber",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    CustomOtpView(
                        otpLength = 5,
                        onOtpComplete = { otp ->
                            viewModel.updateOtp(otp)
                        },
                        countdown = countdown,
                        onResendCode = {
                            viewModel.resendOtp { success ->
                                if (success) {
                                    viewModel.resetCountdown()
//                                    onResendCode()
                                    Toast.makeText(
                                        context,
                                        "Gửi lại mã thành công",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    // Hiển thị thông báo lỗi
                                    Toast.makeText(
                                        context,
                                        "Gửi lại mã không thành công",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                    GradientButton(
                        text = "Tiếp tục",
                        gradient = Brush.horizontalGradient(
                            listOf(
                                Color(0xFF8A2BE2),
                                Color(0xFFDA70D6)
                            )
                        ),
                        onClick = {
                            if (otp.length == 5) {
//                                onVerify(otp)
                                if(otp=="00000"){
                                    navController.navigate(Destination.CompleteProfile.path)
                                }
                            } else {

                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp)
                            .height(50.dp)
                    )
                }
            }
        }
    }
}