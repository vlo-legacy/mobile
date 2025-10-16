package com.f19.auth.check_otp_screen.ui.view

import android.Manifest
import android.content.pm.PackageManager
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
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.f19.auth.check_otp_screen.ui.event.OtpCheckScreenEvent
import com.f19.auth.check_otp_screen.ui.viewmodel.OtpCheckViewModel
import com.f19.auth.create_name_screen.RegisterArgs
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.common.utils.checkCallScreeningRole
import com.f19.common.utils.formatTimeFromSeconds
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.designsystem.components.otpview.OtpInputField
import com.f19.resource.R
import fzPoppins
import kotlinx.coroutines.delay
import com.f19.l10n.R as L10nR

@Composable
fun OtpCheckScreen(
    phoneNumber: String,
    step: String,
    flow: String,
    navigateRegister: (RegisterArgs) -> Unit,
    onBackPressed: () -> Unit,
    navigateToHomeScreen: () -> Unit,
    navigateToOtpSpam: (String) -> Unit,
    navigateToPermission: () -> Unit
) {
    LocalBottomNavigationVisibility.current.value = false

    val viewModel = hiltViewModel<OtpCheckViewModel>()

    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    val focusRequesters = remember { List(5) { FocusRequester() } }
    val focusManager = LocalFocusManager.current
    val keyboardManager = LocalSoftwareKeyboardController.current
    var resendTimer by remember { mutableStateOf(180) }
    var isTimerActive by remember { mutableStateOf(true) }
    var isError by remember { mutableStateOf(false) }

    val mandatoryPermissions = remember {
        listOf(
            Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.WRITE_CALL_LOG,
//            Manifest.permission.READ_CONTACTS,
//            Manifest.permission.WRITE_CONTACTS,
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_PHONE_NUMBERS,
        )
    }

    var hasAllPermissions by remember { mutableStateOf(false) }
    var hasCallScreeningRole by remember { mutableStateOf(false) }

    val checkPermissions: () -> Unit = {
        hasAllPermissions = mandatoryPermissions.all { permission ->
            ContextCompat.checkSelfPermission(
                context,
                permission
            ) == PackageManager.PERMISSION_GRANTED
        }
        hasCallScreeningRole = checkCallScreeningRole(context)
    }

    LaunchedEffect(Unit) {
        checkPermissions()
    }

    LaunchedEffect(state.focusedIndex) {
        state.focusedIndex?.let { index ->
            focusRequesters.getOrNull(index)?.requestFocus()
        }
    }

    LaunchedEffect(state.code) {
        val allNumbersEntered = state.code.none { it == null }
        if (allNumbersEntered) {
            focusRequesters.forEach { it.freeFocus() }
            focusManager.clearFocus()
            keyboardManager?.hide()
        }
    }

    LaunchedEffect(state.checkOtpResponse, state.successMessage) {
        val otpCode = state.code.joinToString("") { it?.toString() ?: "" }
        if (state.successMessage != null && step == "REGISTER") {
            navigateRegister(RegisterArgs(phoneNumber, otpCode, flow))
            viewModel.clearMessage()
        }
    }
    LaunchedEffect(state.checkOtpLoginResponse, state.successMessage) {
        if (state.successMessage != null && step == "LOGIN") {
            if(hasAllPermissions && hasCallScreeningRole){
                navigateToHomeScreen()
            }else {
                navigateToPermission()
            }
            viewModel.clearMessage()
        }
    }

    LaunchedEffect(isTimerActive, resendTimer) {
        if (isTimerActive && resendTimer > 0) {
            delay(1000L)
            resendTimer -= 1
        } else if (resendTimer <= 0) {
            isTimerActive = false
        }
    }

    LaunchedEffect(state.isSpamOtp) {
        if (state.isSpamOtp) {
            state.checkOtpResponse?.let {
                it.ui.messages.firstOrNull()?.context?.let { it1 ->
                    navigateToOtpSpam(it1.expiredAt)
                }
            }
            state.checkOtpLoginResponse?.let {
                it.ui.messages.firstOrNull()?.context?.let { it1 ->
                    navigateToOtpSpam(it1.expiredAt)
                }
            }
        }
    }

    LaunchedEffect(state.error) {
        state.error?.let {
            isError = true
        }
    }


    LoadingOverlay(isLoading = state.isLoading, title = "Loading ...") {
        Scaffold(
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
                        .clickable { onBackPressed },
                    contentAlignment = Alignment.CenterStart
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.arrow_back),
                        contentDescription = "",
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    textAlign = TextAlign.Start,
                    text = stringResource(id = L10nR.string.otpCheckScreen_title),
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
                    text = stringResource(id = L10nR.string.otpCheckScreen_subtitle, phoneNumber),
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
                                    viewModel.onEvent(OtpCheckScreenEvent.FocusChanged(index))
                                }
                            },
                            onNumberChanged = { newNumber ->
                                viewModel.onEvent(
                                    OtpCheckScreenEvent.OtpDigitChanged(
                                        newNumber,
                                        index
                                    )
                                )
                                isError = false
                            },
                            onKeyboardBack = {
                                viewModel.onEvent(OtpCheckScreenEvent.KeyboardBackPressed)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                            isError = isError
                        )
                    }
                }
                if (isError) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = stringResource(L10nR.string.otpCheckScreen_errorMessage),
                            color = Color.Red,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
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
                            viewModel.onEvent(OtpCheckScreenEvent.ConfirmClicked)
                            viewModel.verifyOtp(
                                phoneNumber = phoneNumber,
                                step = step,
                                flow = flow,
                            )
                        },
                        enabled = state.isContinueEnabled,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.isContinueEnabled) Color(0xFF24A85D) else Color(
                                0xFFBDE5CE
                            ),
                            disabledContainerColor = Color(0xFFBDE5CE)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Text(
                            text = stringResource(id = L10nR.string.otpCheckScreen_submitButton),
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(id = L10nR.string.otpCheckScreen_remainTimeResendOtp),
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400),
                                    color = Color(0xFF595959),
                                    textAlign = TextAlign.Center
                                )
                            )

                            Spacer(modifier = Modifier.width(4.dp))

                            Text(
                                text = " ${formatTimeFromSeconds(resendTimer)}",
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
                    } else {
                        Text(
                            text = stringResource(id = L10nR.string.otpCheckScreen_resendOtp),
                            style = TextStyle(
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF595959),
                                textAlign = TextAlign.Center
                            )
                        )

                        Spacer(modifier = Modifier.width(4.dp))

                        Text(
                            text = stringResource(id = L10nR.string.otpCheckScreen_resendOtpButton),
                            style = TextStyle(
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF24A85D),
                                textAlign = TextAlign.Center
                            ),
                            modifier = Modifier.clickable {
                                viewModel.onEvent(OtpCheckScreenEvent.ResendOtpClicked)
                                viewModel.resendOtp(
                                    phoneNumber = phoneNumber,
                                    step = step,
                                    flow = flow,
                                    onSuccess = { success ->
                                        if (success) {
                                            resendTimer = 180
                                            isTimerActive = true
                                        }
                                    }
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}