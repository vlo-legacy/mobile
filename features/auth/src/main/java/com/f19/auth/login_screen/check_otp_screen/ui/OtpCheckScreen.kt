package com.f19.auth.login_screen.check_otp_screen.ui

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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.f19.auth.check_phone.ui.viewmodel.CheckPhoneViewModel
import com.f19.auth.login_screen.check_otp_screen.ui.viewmodel.OtpCheckViewModel
import com.f19.common.constants.Destination
import com.f19.common.constants.NavRoute
import com.f19.designsystem.components.otpview.OtpAction
import com.f19.designsystem.components.otpview.OtpInputField
import com.f19.model.response.CheckPhoneData
import com.f19.resource.R
import fzPoppins

@Composable
fun OtpCheckScreen(
    navController: NavController,
    phoneNumber: String,
    viewModel: OtpCheckViewModel,
    checkPhoneData:CheckPhoneData?
) {
    val state by viewModel.state.collectAsState()
    var otpValue by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val focusRequesters = remember { List(5) { FocusRequester() } }
    val focusManager = LocalFocusManager.current
    val keyboardManager = LocalSoftwareKeyboardController.current




    ShowSnackbar(
        message = state.error,
        isError = true,
        snackbarHostState = snackbarHostState,
        onDismiss = { viewModel.clearMessage() }
    )

    ShowSnackbar(
        message = state.successMessage,
        isError = false,
        snackbarHostState = snackbarHostState,
        onDismiss = { viewModel.clearMessage() }
    )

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
                    .height(56.dp) // Chiều cao của vùng bấm
                    .padding(end = 10.dp)
                    .clickable { navController.popBackStack() },
                contentAlignment = Alignment.CenterStart // Căn hình ảnh theo chiều dọc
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
                modifier = Modifier
                    .fillMaxWidth(), // cho Row chiếm hết chiều ngang
                horizontalArrangement = Arrangement.Center // căn giữa theo chiều ngang
            ) {
                Button(
                    onClick = {
                        print(" LOGINSending LOGIN request: ${checkPhoneData!!.step}")
                        viewModel.verifyOtp(
                            phoneNumber = phoneNumber,
                            step = checkPhoneData!!.step,
                            transactionId = checkPhoneData.transactionId,
                            onSuccess = {
//                                navController.currentBackStackEntry?.savedStateHandle?.set("0386113224", phoneNumber)
//                                navController.currentBackStackEntry?.savedStateHandle?.set("LOGIN", checkPhoneData.step)
//                                navController.currentBackStackEntry?.savedStateHandle?.set("0123131", checkPhoneData.transactionId)
                                try {
                                    if(checkPhoneData!!.step=="LOGIN"){
                                        navController.navigate(Destination.Home.path)
                                        println(" LOGIN SUCCESS ${checkPhoneData!!.step}")
                                    }

                                    else{
                                        println(" LOGIN NO ${checkPhoneData!!.step}")
                                        navController.navigate(Destination.CreateName.path)
                                    }
                                } catch (e: Exception) {
                                    println("Navigation error: ${e.message}")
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
                TextButton(onClick = {}) {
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