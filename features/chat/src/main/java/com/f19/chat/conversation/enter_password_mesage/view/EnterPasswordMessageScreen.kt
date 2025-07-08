package com.f19.chat.conversation.view

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.conversation.event.ConversationEvent
import com.f19.chat.conversation.viewmodel.ConversationViewModel
import com.f19.chat.conversation.viewmodel.SessionManager2
import com.f19.chat.utils.canUseFingerprint
import com.f19.chat.utils.showBiometricPrompt
import com.f19.designsystem.components.button.GradientButton
import com.f19.resource.R
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnterPasswordMessageScreen(
    navController: NavController,
    viewModel: ConversationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var textFieldValue by remember { mutableStateOf("") }
    var passcodeError by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    // Request focus to show keyboard automatically
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(100)
        focusRequester.requestFocus()
    }
    // Log state khi composable được tạo
    LaunchedEffect(state) {
        android.util.Log.d(
            "EnterPasswordMessageScreen",
            "Current state: isFingerprintEnabled=${state.isFingerprintEnabled}, " +
                    "isAuthenticated=${state.isAuthenticated}, " +
                    "isMessageLockEnabled=${state.isMessageLockEnabled}, " +
                    "passcode=${state.passcode}, " +
                    "hasSmsPermission=${state.hasSmsPermission}, " +
                    "conversationsCount=${state.conversations.size}, " +
                    "isLoading=${state.isLoading}, " +
                    "error=${state.error}, " +
                    "navigateToSettingMore=${state.navigateToSettingMore}, " +
                    "selectedSeg=${state.selectedSeg}"
        )
    }
    // Check fingerprint authentication if enabled
    // Check fingerprint authentication if enabled
    LaunchedEffect(state.isFingerprintEnabled, state.passcode) {
        if (canUseFingerprint(context) && state.isFingerprintEnabled && state.passcode != null) {
            android.util.Log.d("EnterPasswordMessageScreen", "Triggering biometric prompt")
            showBiometricPrompt(
                activity = context as FragmentActivity,
                onSuccess = {
                    SessionManager2.setAuthenticated(true) // Cập nhật trạng thái phiên
                    navController.popBackStack()
                    android.util.Log.d("EnterPasswordMessageScreen", "Fingerprint authentication successful")
                },
                onFailure = { error ->
                    passcodeError = error
                    android.util.Log.d("EnterPasswordMessageScreen", "Fingerprint authentication failed: $error")
                }
            )
        }
    }

    // Navigate back to ConversationScreen if authenticated
    LaunchedEffect(state.isAuthenticated) {
        if (state.isAuthenticated) {
            SessionManager2.setAuthenticated(true)
            android.util.Log.d("EnterPasswordMessageScreen", "Navigating back to ConversationScreen due to successful authentication")
            android.util.Log.d("EnterPasswordMessageScreen", "Current back stack before pop: ${navController.currentBackStackEntry?.destination?.route}")
            navController.popBackStack()
            android.util.Log.d("EnterPasswordMessageScreen", "Back stack after pop: ${navController.currentBackStackEntry?.destination?.route}")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Nhập mật khẩu",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF333333)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { (navController.popBackStack()) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(top = 51.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Vui lòng nhập mật khẩu để truy cập",
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF333333),
                    textAlign = TextAlign.Center
                )
            )

            Spacer(modifier = Modifier.height(26.dp))

            // Password status dots
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(4) { index ->
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(
                                color = if (index < textFieldValue.length) Color(0xFF4CAF50) else Color(0xFFE0E0E0),
                                shape = CircleShape
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Invisible TextField to trigger numeric keyboard
            TextField(
                value = textFieldValue,
                onValueChange = { newValue ->
                    if (newValue.length <= 4 && newValue.all { it.isDigit() }) {
                        textFieldValue = newValue
                        if (newValue.length == 4) {
                            viewModel.onEvent(ConversationEvent.VerifyPasscode(newValue))
                            if (!state.isAuthenticated) {
                                passcodeError = "Mật khẩu không đúng"
                            } else {
                                passcodeError = null
                                textFieldValue = ""
                            }
                        }
                    } else {
                        passcodeError = "Vui lòng chỉ nhập số, tối đa 4 chữ số"
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.dp)
                    .focusRequester(focusRequester)
                    .onKeyEvent { event ->
                        if (event.key == Key.Backspace && textFieldValue.isNotEmpty()) {
                            textFieldValue = textFieldValue.dropLast(1)
                            true
                        } else {
                            false
                        }
                    },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = TextStyle(color = Color.Transparent),
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            // Display error if any
            passcodeError?.let {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = it,
                    color = Color.Red,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            GradientButton(
                text = "Xác nhận",
                gradient = Brush.horizontalGradient(listOf(Color(0xFF24A85D), Color(0xFF24A85D))),
                onClick = {
                    if (textFieldValue.length == 4) {
                        viewModel.onEvent(ConversationEvent.VerifyPasscode(textFieldValue))
                        if (!state.isAuthenticated) {
                            passcodeError = "Mật khẩu không đúng"
                        } else {
                            passcodeError = null
                            textFieldValue = ""
                        }
                    } else {
                        passcodeError = "Vui lòng nhập đủ 4 chữ số"
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}