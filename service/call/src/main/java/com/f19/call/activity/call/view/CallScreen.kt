package com.f19.call.activity.call.view

import android.app.PictureInPictureParams
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat.startActivity
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil3.compose.AsyncImage
import com.f19.call.activity.call.CallActivity
//import coil.compose.AsyncImage
import com.f19.call.activity.call.state.CallState
import com.f19.call.activity.call.state.CallUiState
import com.f19.call.activity.call.view.components.CallActionsBar
import com.f19.call.activity.call.view.components.AudioRouteBottomSheet
import com.f19.call.activity.call.view.components.DialPadBottomSheet
import com.f19.call.activity.call.view.components.MoreOptionsBottomSheet
import com.f19.call.model.AudioRoute
import com.f19.call.helpers.CallManager
import com.f19.call.activity.call.view.components.CallDragHandle
import com.f19.call.activity.call.view.components.DragToConfirmCallButton
import com.f19.call.activity.call.viewmodel.CallViewModel
import com.f19.call.activity.post_call_dialog.PostCallDialogActivity
import com.f19.call.extensions.getDisplayText
import com.f19.call.extensions.getFormattedDuration
import com.f19.common.constants.Destination

import com.f19.designsystem.components.button.GradientButton
import com.f19.designsystem.components.ripplingIcon.RipplingIcon
import com.f19.resource.R

import com.google.accompanist.systemuicontroller.rememberSystemUiController
import fzPoppins
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CallScreen(
    viewModel: CallViewModel,
    onOpenProfile: (String) -> Unit,
    onOpenHome: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val uiController = rememberSystemUiController()


    // Kiểm tra xem có đang ở PiP mode không
    val isInPiPMode = state.isInPictureInPictureMode

    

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
                    Spacer(modifier = Modifier.height(52.dp))
                    // Avatar component với hiệu ứng ripple
                    AvatarWithRipple(
                        contact = state.contact,
                        isSpamPhone = state.isSpamPhone,
                        enableRipples = state.callState == CallState.RINGING || state.callState == CallState.CONNECTING
                    )
                    Text(
                        text = state.contact?.name ?: "",
                        style = TextStyle(
                            fontSize = 26.17.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(500),
                            color = Color(0xFFFFFFFF),

                            )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = state.countryName?:"",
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
                        text = if (state.callState == CallState.ACTIVE) state.callDuration.getFormattedDuration() else state.callState.getDisplayText(),
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(500),
                            color = Color(0xCCFFFFFF),
                            textAlign = TextAlign.Center,
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    GradientButton(
                        text = "Xem hồ sơ",
                        gradient = Brush.horizontalGradient(
                            listOf(Color(0xFFFFFFFF), Color(0xFFFFFFFF))
                        ),
                        onClick = {
                            val phone = state.contact?.number ?: return@GradientButton
                            onOpenProfile(phone)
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
                    if (state.callState == CallState.ACTIVE || state.callState == CallState.CONNECTING||state.callState == CallState.RINGING) {
                        Spacer(modifier = Modifier.height(53.dp))
                        Spacer(modifier = Modifier.height(38.dp))
                        CallActionsBar(
                            callState = state.callState,
                            isMicMuted = state.isMicrophoneOff,
                            isSpeakerOn = state.isSpeakerOn,
                            isOnHold = state.isOnHold,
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
//                            onVoiceCall = {},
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
//                onAddCall = {
//                    // Logic thêm cuộc gọi - có thể implement sau
//                },
                onOpenHome = {
                    onOpenHome()
                },
                onDismiss = {
                    viewModel.hideMoreOptionsBottomSheet()
                }
            )
        }
    }
}

@Composable
fun AvatarWithRipple(
    contact: com.f19.call.model.CallContact?,
    isSpamPhone: Boolean,
    enableRipples: Boolean,
    modifier: Modifier = Modifier,
    iconSize: Dp = 108.dp,
    circleColor: Color = Color.White,
    maxRadius: Dp = 100.dp,
    rippleCount: Int = 3,
    durationMillis: Int = 3000,
    delayBetweenRipples: Int = 1000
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
            when {
                contact?.photoUri != null && contact.photoUri.isNotEmpty() -> {
                    // Nếu có ảnh trong danh bạ, hiển thị photoUri
                    AsyncImage(
                        model = contact.photoUri,
                        contentDescription = "Contact Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }

                contact?.name != null && contact.name.isNotEmpty() -> {
                    // Nếu có tên nhưng không có ảnh, hiển thị chữ cái đầu tiên của tên
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(Color(0xFF24A85D)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = contact.name.firstOrNull()?.uppercase() ?: "?",
                            style = TextStyle(
                                fontSize = 48.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(600),
                                color = Color.White
                            )
                        )
                    }
                }

                else -> {
                    // Nếu không có tên, không có ảnh, dùng logic spam
                    if (isSpamPhone) {
                        Image(
                            painter = painterResource(R.drawable.ava_spam_call),
                            contentDescription = "Spam Call",
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(R.drawable.ic_call_test),
                            contentDescription = "Call Icon",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun PiPCallScreen(state: CallUiState) {
    // UI đơn giản cho PiP mode - chỉ hiển thị thông tin cơ bản
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF24A85D), Color(0xFF144621))
                )
            ),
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

            // Tên người gọi
            Text(
                text = state.contact?.name ?: "Unknown",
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
            Text(
                text = when (state.callState) {
                    CallState.RINGING -> "Incoming call..."
                    CallState.ACTIVE -> "Call in progress ${state.callDuration.getFormattedDuration()}"
                    CallState.CONNECTING -> "Connecting..."
                    CallState.DISCONNECTED -> "Call ended"
                },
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