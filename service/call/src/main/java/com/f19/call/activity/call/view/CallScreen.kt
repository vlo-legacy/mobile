package com.f19.call.activity.call.view

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.call.activity.call.state.CallState
import com.f19.call.activity.call.view.components.CallActionsBar
import com.f19.call.activity.call.view.components.CallDragHandle
import com.f19.call.activity.call.viewmodel.CallViewModel
import com.f19.call.extensions.getDisplayText
import com.f19.call.extensions.getFormattedDuration
import com.f19.designsystem.components.button.GradientButton
import com.f19.designsystem.components.ripplingIcon.RipplingIcon
import com.f19.resource.R
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import fzPoppins

@Composable
fun CallScreen(
    viewModel: CallViewModel,
) {
    val vm by viewModel.state.collectAsState()
    Log.d("khoadevtest", "CallScreen viewModel.state: ${vm.callState}")
    val scope = rememberCoroutineScope()
    val uiController = rememberSystemUiController()

    SideEffect {
        uiController.setStatusBarColor(Color.Transparent, darkIcons = false)
    }

    LaunchedEffect(vm.callState) {
        if (vm.callState == CallState.ACTIVE) {
            viewModel.startDurationTimer()
        } else {
            viewModel.stopDurationTimer()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Image(
                painter = painterResource(
                    id = if (vm.callState == CallState.RINGING) {
                        R.drawable.vlo_call_lock_back_ground
                    } else if(vm.callState == CallState.ACTIVE){
                        R.drawable.outgoing_call_background
                    }else{
                        R.drawable.vlo_call_lock_back_ground
                    }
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
                RipplingIcon(
                    icon = painterResource(R.drawable.ic_call_test),
                    enableRipples = vm.callState == CallState.RINGING
                )
                Text(
                    text = vm.contact?.name ?: "",
                    style = TextStyle(
                        fontSize = 26.17.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500),
                        color = Color(0xFFFFFFFF),

                        )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Việt Nam",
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
                    text = if(vm.callState==CallState.ACTIVE) vm.callDuration.getFormattedDuration() else vm.callState.getDisplayText(),
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500),
                        color = Color(0xCCFFFFFF),
                        textAlign = TextAlign.Center,
                    )
                )
                if (vm.callState == CallState.RINGING) {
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
                if(vm.callState == CallState.ACTIVE){
                    Spacer(modifier = Modifier.height(53.dp))
                    GradientButton(
                        text = "Xem hồ sơ",
                        gradient = Brush.horizontalGradient(
                            listOf(Color(0xFFFFFFFF), Color(0xFFFFFFFF))
                        ),
                        onClick = {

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
                    Spacer(modifier = Modifier.height(38.dp))
                    CallActionsBar(
                        onSpeaker = {
                            viewModel.toggleSpeaker()
                        },
                        onEndCall = {
                            viewModel.endCall()
                        },
                        onKeypad = {},
                        onVoiceCall = {},
                        onMore = {},
                        onMute = {
                            viewModel.toggleMicrophone()
                        }
                    )
                    Spacer(modifier = Modifier.height(38.dp))
                }
            }
        }
    }
}