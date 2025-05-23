package com.f19.auth.login_screen.check_otp_screen.ui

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.f19.auth.login_screen.check_otp_screen.ui.viewmodel.OtpCheckViewModel
import com.f19.designsystem.components.button.GradientButton
import com.f19.designsystem.components.otpview.CustomOtpView
import com.f19.designsystem.components.otpview.OtpInputField
import com.f19.resource.R

@Composable
fun OtpCheckScreen(
    phoneNumber: String,
    onVerify: (String) -> Unit,
    onResendCode: () -> Unit,
    viewModel: OtpCheckViewModel = viewModel()
) {
    var otp by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.startCountdown()
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFFFFFFF))) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 48.dp),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OtpInputField(
                otpLength = 12,
                otpValue = otp,
                onOtpChange = { newOtp -> otp = newOtp }
            )
        }
    }
}
