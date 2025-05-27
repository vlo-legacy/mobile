package com.f19.auth.login_screen.check_otp_screen.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.f19.auth.login_screen.check_otp_screen.ui.viewmodel.OtpCheckViewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.designsystem.components.otpview.CustomOtpView
import com.f19.designsystem.components.otpview.OtpAction
//import com.f19.designsystem.components.otpview.OtpDigitBox
import com.f19.designsystem.components.otpview.OtpInputField
//import com.f19.designsystem.components.otpview.OtpInputRowBox
//import com.f19.designsystem.components.otpview.OtpRow
import fzPoppins

@Composable
fun OtpCheckScreen(
    phoneNumber: String,
    onVerify: (String) -> Unit,
    onResendCode: () -> Unit,
    viewModel: OtpCheckViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    var otpValue by remember { mutableStateOf("") }
    val isOtpFilled = state.code.none { it == null } //

    val focusRequesters = remember {
        List(6) { FocusRequester() }
    }
    val focusManager = LocalFocusManager.current
    val keyboardManager = LocalSoftwareKeyboardController.current

    LaunchedEffect(state.focusedIndex) {
        state.focusedIndex?.let { index ->
            focusRequesters.getOrNull(index)?.requestFocus()
        }
    }

    LaunchedEffect(state.code, keyboardManager) {
        val allNumbersEntered = state.code.none { it == null }
        if(allNumbersEntered) {
            focusRequesters.forEach {
                it.freeFocus()
            }
            focusManager.clearFocus()
            keyboardManager?.hide()
        }
    }

    fun handleOtpAction(action: OtpAction) {
        when (action) {
            is OtpAction.OnEnterNumber -> {
                if (action.number != null) {
                    focusRequesters[action.index].freeFocus()
                }
            }
            else -> Unit
        }
        viewModel.onAction(action)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFFFF)).padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Spacer(modifier = Modifier.height(72.dp))

        Text(
            textAlign = TextAlign.Start,
            text = "Nhập mã OTP",
            style = TextStyle(
                fontSize = 28.sp,
                lineHeight = 36.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(600),
                color = Color(0xFF333333),

                )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Một mã OTP đang được gửi tới số điện thoại của bạn: $phoneNumber",
            style = TextStyle(
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = Color(0xFF595959),

                ),
            color = Color(0xFF6C6E76)
        )
        Spacer(modifier = Modifier.height(40.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            state.code.forEachIndexed { index, number ->
                OtpInputField(
//                    otpLength = 6,
                    number = number,
                    focusRequester = focusRequesters[index],
                    onFocusChanged = { isFocused ->
                        if(isFocused) {
                            handleOtpAction(OtpAction.OnChangeFieldFocused(index))
                        }
                    },
                    onNumberChanged = { newNumber ->
                        handleOtpAction(OtpAction.OnEnterNumber(newNumber, index))
                    },
                    onKeyboardBack = {
                        handleOtpAction(OtpAction.OnKeyboardBack)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = {
                viewModel.verifyOtp(
                    phoneNumber = "SỐ_ĐIỆN_THOẠI_Ở_ĐÂY",
                    onSuccess = {
                        // TODO: Chuyển màn hình hoặc xử lý khi thành công
                        println("Xác thực thành công!")
                    }
                )
            },
            enabled = isOtpFilled,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isOtpFilled) Color(0xFF24A85D) else Color(0xFFBDE5CE),
                disabledContainerColor = Color(0xFFBDE5CE)
            ),
            modifier = Modifier
                .width(327.dp)
                .height(56.dp)

        ) {
            Text(
                "Xác nhận",
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(600),
                    color = Color.White

                    )
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Row (verticalAlignment = Alignment.CenterVertically){
            Text(
                "Chưa nhận được mã OTP?",
                style = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF595959),

                    textAlign = TextAlign.Center,
                )
            )
            TextButton(onClick = {}) {
                Text("Gửi lại",
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = Color(0xFF24A85D),

                        textAlign = TextAlign.Center,
                    ))
            }
        }
    }
}
