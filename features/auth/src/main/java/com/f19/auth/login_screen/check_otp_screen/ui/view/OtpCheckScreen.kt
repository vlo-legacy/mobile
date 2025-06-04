package com.f19.auth.login_screen.check_otp_screen.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.auth.login_screen.check_otp_screen.ui.viewmodel.OtpCheckViewModel
import com.f19.common.constants.Destination
import com.f19.common.constants.NavRoute
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.designsystem.components.otpview.OtpAction
import com.f19.designsystem.components.otpview.OtpInputField
//import com.f19.designsystem.global_snackbar.GlobalSnackbarHost
import com.f19.model.response.CheckPhoneData
import com.f19.resource.R
import fzPoppins
import kotlinx.coroutines.delay

@Composable
fun OtpCheckScreen(
    navController: NavController,
    phoneNumber: String,
    transactionId: String,
    viewModel: OtpCheckViewModel,
    checkPhoneData: CheckPhoneData?,
    snackbarViewModel: AppSnackbarViewModel,
) {
    val state by viewModel.state.collectAsState()
    val focusRequesters = remember { List(5) { FocusRequester() } }
    val focusManager = LocalFocusManager.current
    val keyboardManager = LocalSoftwareKeyboardController.current
    var resendTimer by remember { mutableStateOf(60) }
    var isTimerActive by remember { mutableStateOf(false) }

    LaunchedEffect(state.focusedIndex) {
        state.focusedIndex?.let { index ->
            focusRequesters.getOrNull(index)?.requestFocus()
        }
    }

    LaunchedEffect(state.code, keyboardManager) {
        val allNumbersEntered = state.code.none { it == null }
        if (allNumbersEntered) {
            focusRequesters.forEach { it.freeFocus() }
            focusManager.clearFocus()
            keyboardManager?.hide()
        }
    }

    LaunchedEffect(state.verifyOtpData, state.successMessage) {
        if (state.successMessage == "Đăng ký thành công!" && state.verifyOtpData != null) {
            println("LaunchedEffect: Lưu VerifyOtpData vào SavedStateHandle: ${state.verifyOtpData}")
            navController.currentBackStackEntry?.savedStateHandle?.set(
                "verifyOtp",
                state.verifyOtpData
            )
            if (checkPhoneData?.step != "LOGIN") {
                println("LaunchedEffect: Điều hướng đến CreateName: phoneNumber=$phoneNumber, transactionId=${checkPhoneData?.transactionId ?: transactionId}, sessionToken=${state.verifyOtpData?.sessionToken}")
                navController.navigate(
                    Destination.CreateName.withArgs(
                        phoneNumber,
                        checkPhoneData?.transactionId ?: transactionId,
                        state.verifyOtpData?.sessionToken ?: ""
                    )
                )
            }
        }
    }

    LaunchedEffect(isTimerActive, resendTimer) {
        if (isTimerActive && resendTimer > 0) {
            delay(1000L)
            resendTimer -= 1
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

    LaunchedEffect(state.error) {
        state.error?.let { errMsg ->
            // push vào global snackbar kèm callback retry
            snackbarViewModel.showError(
                message = errMsg,
//                retryAction = {
//                    // Khi user bấm Retry, sẽ invoke callback này
//                    viewModel.verifyOtp(
//                        phoneNumber = phoneNumber,
//                        transactionId = transactionId,
//                        step = checkPhoneData?.step ?: "",
//                        onSuccess = {
//                        }
//                    )
//                }
            )
            viewModel.clearMessage()
        }
    }

    LoadingOverlay(isLoading = state.isLoading, title = "Loading ...") {
        Scaffold(
//            snackbarHost = {
//                SnackbarHost(hostState = snackbarHostState)
//            },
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
                    text = "Nhập mã OTP",
                    style = TextStyle(
                        fontSize = 28.sp,
                        lineHeight = 36.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(600),
                        color = Color(0xFF333333)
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
                        color = Color(0xFF595959)
                    )
                )
                Spacer(modifier = Modifier.height(40.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    state.code.forEachIndexed { index, number ->
                        OtpInputField(
                            number = number,
                            focusRequester = focusRequesters[index],
                            onFocusChanged = { isFocused ->
                                if (isFocused) {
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Button(
                        onClick = {
                            viewModel.verifyOtp(
                                phoneNumber = phoneNumber,
                                step = checkPhoneData?.step ?: "",
                                transactionId = checkPhoneData?.transactionId ?: transactionId,
                                onSuccess = {
                                    if (checkPhoneData?.step == "LOGIN") {
                                        navController.navigate(NavRoute.HomeRoute.route) {
                                            popUpTo(NavRoute.AuthRoute.route) {
                                                inclusive = true
                                            }
                                            launchSingleTop = true
                                        }
                                    }
                                }
                            )
                        },
                        enabled = state.code.none { it == null },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.code.none { it == null }) Color(0xFF24A85D) else Color(0xFFBDE5CE),
                            disabledContainerColor = Color(0xFFBDE5CE)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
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
                }
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isTimerActive) {
                        Text(
                            text = "Bạn có thể yêu cầu gửi lại sau: 0:${resendTimer.toString().padStart(2, '0')}",
                            style = TextStyle(
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF595959),
                                textAlign = TextAlign.Center
                            )
                        )
                    } else {
                        Text(
                            "Chưa nhận được mã OTP?",
                            style = TextStyle(
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF595959),
                                textAlign = TextAlign.Center
                            )
                        )
                        TextButton(onClick = {
                            viewModel.resendOtp(
                                phoneNumber = phoneNumber,
                                transactionId = checkPhoneData?.transactionId ?: transactionId,
                                onSuccess = { success ->
                                    if (success) {
                                        resendTimer = 60
                                        isTimerActive = true
                                    }
                                }
                            )
                        }) {
                            Text(
                                "Gửi lại",
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400),
                                    color = Color(0xFF24A85D),
                                    textAlign = TextAlign.Center
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}