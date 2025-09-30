package com.f19.call.activity.call.view

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import com.f19.call.activity.call.state.CallState
import com.f19.call.activity.call.state.CallUiState
import com.f19.call.activity.call.view.components.CallActionsBar
import com.f19.call.activity.call.view.components.AudioRouteBottomSheet
import com.f19.call.activity.call.view.components.DialPadBottomSheet
import com.f19.call.activity.call.view.components.MoreOptionsBottomSheet
import com.f19.call.model.AudioRoute
import com.f19.call.helpers.CallManager
import com.f19.call.activity.call.view.components.CallDragHandle
import com.f19.call.activity.call.view.components.CallEndActionsBar
import com.f19.call.activity.call.viewmodel.CallViewModel
import com.f19.call.extensions.getDisplayText
import com.f19.call.extensions.getFormattedDuration
import com.f19.call.model.CallContact
import com.f19.call.model.SpamResult
import com.f19.call_ui_handle.view.CallUiHandle
import com.f19.designsystem.components.button.GradientButton
import com.f19.resource.R
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import fzPoppins
import kotlin.Boolean

@Composable
fun CallScreen(
    viewModel: CallViewModel,
    onOpenProfile: (String, String) -> Unit,
    onOpenHome: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val uiController = rememberSystemUiController()
    val context = LocalContext.current


    // Kiểm tra xem có đang ở PiP mode không
    val isInPiPMode = state.isInPictureInPictureMode
    val loginMessage = stringResource(com.f19.l10n.R.string.callScreen_pleaseLogin)


    SideEffect {
        // Ẩn status bar và navigation bar để full screen
        uiController.setStatusBarColor(Color.Transparent, darkIcons = false)
        uiController.setNavigationBarColor(Color.Transparent)
        uiController.isSystemBarsVisible = false
    }

    LaunchedEffect(state.callState) {
        if (state.callState == CallState.ACTIVE) {
            viewModel.startDurationTimer()
        } else {
            viewModel.stopDurationTimer()
        }
    }



    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->

        if (isInPiPMode) {
            // UI đơn giản cho PiP mode
            PiPCallScreen(state = state)
        } else {
            // UI đầy đủ cho normal mode
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                Image(
                    painter = painterResource(
                        id = viewModel.getCallBackgroundRes()
                    ),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (state.callState == CallState.DISCONNECTED) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(
                                modifier = Modifier.padding(all = 20.dp),
                                onClick = {
                                    viewModel.closeCallScreen()
                                }
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_close),
                                    tint = Color.White,
                                    contentDescription = null
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(52.dp))
                    // Avatar component với hiệu ứng ripple
                    AvatarWithRipple(
                        spamResult = state.spamResult,
                        contact = state.contact,
                        isSpamPhone = state.isSpamPhone,
                        enableRipples = state.callState == CallState.RINGING || state.callState == CallState.CONNECTING,
                        isInContacts = state.isInContacts
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = if (state.isInContacts) state.contact?.name
                            ?: "" else state.spamResult?.blockContact?.name ?: state.contact?.name?:"",
                        style = TextStyle(
                            fontSize = 26.17.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(500),
                            color = Color(0xFFFFFFFF),

                            )
                    )
                    Text(
                        text = state.countryName ?: "",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color(0xCCFFFFFF),
                            textAlign = TextAlign.Center,
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (state.callState == CallState.ACTIVE || state.callState == CallState.HOLDING) state.callDuration.getFormattedDuration() else state.callState.getDisplayText(context),
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(500),
                            color = Color(0xCCFFFFFF),
                            textAlign = TextAlign.Center,
                        )
                    )
                    Spacer(modifier = Modifier.height(40.dp))
                    GradientButton(
                        text = stringResource(com.f19.l10n.R.string.callScreen_viewProfile),
                        gradient = Brush.horizontalGradient(
                            listOf(Color(0xFFFFFFFF), Color(0xFFFFFFFF))
                        ),
                        onClick = {
                            if (state.isLogin) {
                                val phone = state.contact?.number ?: return@GradientButton
                                val contactId = state.contact?.contactId ?: ""
                                onOpenProfile(phone, contactId)
                            } else {
                                Toast.makeText(
                                    context,
                                    loginMessage,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        modifier = Modifier
                            .width(104.dp)
                            .height(38.dp),
                        textStyle = TextStyle(
                            fontSize = 12.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(500),
                            color = Color(0xFF333333),
                            textAlign = TextAlign.Center,
                        )
                    )
                    if (state.callState == CallState.RINGING) {
                        Spacer(modifier = Modifier.weight(1f))
                        CallDragHandle(
                            onDecline = {
                                viewModel.declineCall()
                            },
                            onAccept = {
                                viewModel.acceptCall()
                            }
                        )
                        Spacer(modifier = Modifier.height(38.dp))
                    }
                    if (state.callState == CallState.ACTIVE || state.callState == CallState.CONNECTING || state.callState == CallState.RINGING || state.callState == CallState.HOLDING) {
                        Spacer(modifier = Modifier.height(53.dp))
                        Spacer(modifier = Modifier.height(38.dp))
                        CallActionsBar(
                            callState = state.callState,
                            isMicMuted = state.isMicrophoneOff,
                            isSpeakerOn = state.isSpeakerOn,
                            isOnHold = state.isOnHold,
                            controlsSingleCall = state.controlsSingleCall,
                            currentAudioRoute = CallManager.getCallAudioRoute(),
                            onSpeaker = {
                                val supportAudioRoutes = CallManager.getSupportedAudioRoutes()
                                if (supportAudioRoutes.contains(AudioRoute.BLUETOOTH)) {
                                    viewModel.showAudioRouteBottomSheet()
                                } else {
                                    viewModel.toggleSpeaker()
                                }
                            },
                            onEndCall = {
                                viewModel.endCall()
                            },
                            onKeypad = {
                                viewModel.showDialpad()
                            },
                            onMore = {
                                viewModel.showMoreOptionsBottomSheet()
                            },
                            onMute = {
                                viewModel.toggleMicrophone()
                            },
                            onPauseCall = {
                                viewModel.toggleHold()
                            }
                        )
                        Spacer(modifier = Modifier.height(38.dp))
                    }
                    if (state.callState == CallState.DISCONNECTED) {
                        Spacer(modifier = Modifier.weight(1f))
                        CallEndActionsBar(
                            isBlock = state.isBlock,
                            onBlock = {
                                viewModel.createBlockedVloContact(
                                    phone = state.contact?.number ?: "",
                                    name =if(state.isInContacts) state.contact?.name?:"" else state.spamResult?.blockContact?.name?:""

                                )
                            },
                            onRemoveBlock = {
                                viewModel.removeBlockedContact(
                                    state.contact?.number ?: ""
                                )
                            },
                            onRecall = {
                                viewModel.onRecall()
                                       },
                            onMessage = { viewModel.onMessage() },
                            onAddContrast = { viewModel.onAddContrast() }
                        )
                        Spacer(modifier = Modifier.height(38.dp))
                    }
                }
            }
        }

        // Bottom sheet chọn nguồn âm thanh
        if (state.showAudioRouteBottomSheet) {
            val supportAudioRoutes = CallManager.getSupportedAudioRoutes()
            val currentRoute = CallManager.getCallAudioRoute()

            AudioRouteBottomSheet(
                audioRoutes = supportAudioRoutes,
                currentRoute = currentRoute,
                onRouteSelected = { route ->
                    CallManager.setAudioRoute(route.route)
                },
                onDismiss = {
                    viewModel.hideAudioRouteBottomSheet()
                }
            )
        }

        // Bottom sheet dialpad
        if (state.showDialpad) {
            DialPadBottomSheet(
                current = state.dialpadText,
                onKeyPress = { key ->
                    viewModel.pressDialKey(key)
                },
                onDelete = {
                    viewModel.deleteDialpadText()
                },
                onClear = {
                    viewModel.clearDialpadText()
                },
                onEndCall = {
                    viewModel.endCall()
                    viewModel.hideDialpad()
                },
                onTextChange = { text ->
                    viewModel.updateDialpadText(text)
                },
                onDismiss = {
                    viewModel.hideDialpad()
                }
            )
        }

        // Bottom sheet More Options
        if (state.showMoreOptionsBottomSheet) {
            MoreOptionsBottomSheet(
                controlsSingleCall = state.controlsSingleCall,
                controlsTwoCalls = state.controlsTwoCalls,
                onOpenHome = {
                    onOpenHome()
                },
                onDismiss = {
                    viewModel.hideMoreOptionsBottomSheet()
                },
                onChangeCall = {
                    viewModel.swapCall()
                },
                onMergeCalls = {
                    viewModel.mergeCall()
                }
            )
        }

        if (state.showCallUiHandle == true) {
            CallUiHandle(
                phoneNumber = state.contact?.number?:"",
                onDismiss = { viewModel.onCallUiHandleDismiss() }
            )
        }
    }
}

@Composable
fun AvatarWithRipple(
    contact: CallContact?,
    spamResult: SpamResult?,
    isSpamPhone: Boolean,
    enableRipples: Boolean,
    modifier: Modifier = Modifier,
    iconSize: Dp = 108.dp,
    circleColor: Color = Color.White,
    maxRadius: Dp = 100.dp,
    rippleCount: Int = 3,
    durationMillis: Int = 3000,
    delayBetweenRipples: Int = 1000,
    isInContacts: Boolean
) {
    val ripples: List<State<Float>> = if (enableRipples) {
        val infiniteTransition = rememberInfiniteTransition()
        List(rippleCount) { index ->
            infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = durationMillis, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                    initialStartOffset = StartOffset(index * delayBetweenRipples)
                )
            )
        }
    } else emptyList()

    Box(
        modifier = modifier.size(maxRadius * 2),
        contentAlignment = Alignment.Center
    ) {
        if (enableRipples) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val center = Offset(size.width / 2, size.height / 2)
                val maxR = maxRadius.toPx()
                val startR = iconSize.toPx() / 2f

                ripples.forEach { animState ->
                    val fraction = animState.value
                    val radius = lerp(startR, maxR, fraction)
                    val alpha = (1f - fraction).coerceIn(0f, 1f)
                    drawCircle(
                        color = circleColor.copy(alpha = alpha),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
        }

        // Avatar content
        Box(
            modifier = Modifier.size(iconSize),
            contentAlignment = Alignment.Center
        ) {
            // Hiển thị avatar chính
            AvatarContent(
                contact = contact,
                spamResult = spamResult,
                isSpamPhone = isSpamPhone,
                isInContacts = isInContacts
            )

            // Hiển thị badge xác thực nếu có
            if (spamResult?.blockContact?.userId != null) {
                Image(
                    painter = painterResource(id = R.drawable.ic_logo_small),
                    contentDescription = stringResource(com.f19.l10n.R.string.callScreen_contentDescription_verified),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(32.dp)
                        .offset(y = 6.dp, x = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun AvatarContent(
    contact: CallContact?,
    spamResult: SpamResult?,
    isSpamPhone: Boolean, isInContacts: Boolean
) {
    when {
        // Ưu tiên hiển thị ảnh từ contact nếu có
        contact?.photoUri?.isNotEmpty() == true && isInContacts -> {
            ContactPhoto(photoUri = contact.photoUri)
        }

        // Hiển thị ảnh từ spam result nếu có
        spamResult?.blockContact?.avatar?.isNotEmpty() == true -> {
            ContactPhoto(photoUri = spamResult.blockContact.avatar)
        }

        spamResult?.blockContact?.name?.isNotEmpty() == true -> {
            ContactInitials(name = spamResult.blockContact?.name ?: "")
        }

        // Hiển thị tên viết tắt nếu có contact name và không phải spam
        contact?.name?.isNotEmpty() == true && !isSpamPhone -> {
            ContactInitials(name = contact.name)
        }

        // Hiển thị ảnh spam mặc định
        isSpamPhone -> {
            SpamCallImage()
        }
    }
}

@Composable
private fun ContactPhoto(photoUri: String) {
    AsyncImage(
        model = photoUri,
        contentDescription = stringResource(com.f19.l10n.R.string.callScreen_contentDescription_contactPhoto),
        contentScale = ContentScale.Crop,
        placeholder = painterResource(R.drawable.user_default),
        error = painterResource(R.drawable.user_default),
        modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape),
        colorFilter = ColorFilter.tint(Color.White)
    )
}

@Composable
private fun ContactInitials(name: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(Color(0xFF24A85D)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name.firstOrNull()?.uppercase() ?: "?",
            style = TextStyle(
                fontSize = 48.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(600),
                color = Color.White
            )
        )
    }
}

@Composable
private fun SpamCallImage() {
    Image(
        painter = painterResource(R.drawable.ava_spam_call),
        contentDescription = stringResource(com.f19.l10n.R.string.callScreen_contentDescription_spamCall),
        modifier = Modifier.fillMaxSize()
    )
}


@Composable
fun PiPCallScreen(state: CallUiState) {
    // UI đơn giản cho PiP mode - chỉ hiển thị thông tin cơ bản
    // Background thay đổi theo trạng thái spam
    val backgroundGradient = if (state.isSpamPhone) {
        Brush.verticalGradient(
            listOf(Color(0xFFE23744), Color(0xFF8B1538)) // Đỏ cho cuộc gọi khả nghi
        )
    } else {
        Brush.verticalGradient(
            listOf(Color(0xFF24A85D), Color(0xFF144621)) // Xanh cho cuộc gọi bình thường
        )
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Avatar đơn giản
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                val initial = state.contact?.name?.firstOrNull()?.uppercase() ?: "?"
                Text(
                    text = initial,
                    style = TextStyle(
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (state.isInContacts) state.contact?.name
                    ?: "" else state.spamResult?.blockContact?.name ?: state.contact?.name?:"",
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    fontFamily = fzPoppins
                ),
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            // Trạng thái cuộc gọi
            val statusText = when (state.callState) {
                CallState.RINGING -> if (state.isSpamPhone) stringResource(com.f19.l10n.R.string.callScreen_pip_suspiciousCall) else stringResource(com.f19.l10n.R.string.callScreen_pip_incomingCall)
                CallState.ACTIVE -> stringResource(com.f19.l10n.R.string.callScreen_pip_callInProgress, state.callDuration.getFormattedDuration())
                CallState.CONNECTING -> if (state.isSpamPhone) stringResource(com.f19.l10n.R.string.callScreen_pip_connectingSuspicious) else stringResource(com.f19.l10n.R.string.callScreen_pip_connecting)
                CallState.HOLDING -> stringResource(com.f19.l10n.R.string.callScreen_pip_callOnHold, state.callDuration.getFormattedDuration())
                CallState.DISCONNECTED -> if (state.isSpamPhone) stringResource(com.f19.l10n.R.string.callScreen_pip_suspiciousCallEnded) else stringResource(com.f19.l10n.R.string.callScreen_pip_callEnded)
            }
            
            Text(
                text = statusText,
                style = TextStyle(
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    fontFamily = fzPoppins
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}