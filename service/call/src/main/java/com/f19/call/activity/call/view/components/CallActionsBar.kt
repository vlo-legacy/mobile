package com.f19.call.activity.call.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Call
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.f19.call.activity.call.state.CallState
import com.f19.call.model.AudioRoute
import com.f19.resource.R
import fzPoppins

@Composable
fun CallActionsBar(
    callState: CallState,
    isMicMuted: Boolean,
    isSpeakerOn: Boolean,
    isOnHold: Boolean,
    controlsSingleCall: Boolean,
    currentAudioRoute: AudioRoute?,
    onMute: () -> Unit,
    onKeypad: () -> Unit,
    onSpeaker: () -> Unit,
    onEndCall: () -> Unit,
    onMore: () -> Unit,
    onPauseCall: () -> Unit,
) {
    // Logic để xác định khi nào nút "Giữ máy" được enable - khi cuộc gọi đã kết nối hoặc đang hold
    val isPauseCallEnabled = (callState == CallState.ACTIVE || callState == CallState.HOLDING) && controlsSingleCall
    
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ActionItem(
                icon = if(isMicMuted)R.drawable.ic_mic_off else R.drawable.ic_mic_on ,
                label = "Mute",
                onClick = onMute,
                size = Modifier
                    .padding(1.5.dp)
                    .size(24.dp),
                isSelected = isMicMuted
            )
            Spacer(modifier = Modifier.height(19.dp))
            ActionItem(
                icon = R.drawable.ic_pause_call,
                label = "Giữ máy",
                onClick = onPauseCall,
                size = Modifier
                    .padding(0.dp)
                    .width(28.28285.dp)
                    .height(20.dp),
                isEnabled = isPauseCallEnabled,
                isSelected = isOnHold
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ActionItem(
                icon = R.drawable.ic_keypad,
                label = "Keypad",
                onClick = onKeypad,
                size = Modifier
                    .padding(1.5.dp)
                    .size(24.dp)
            )
            Spacer(modifier = Modifier.height(32.dp))
            Box(
                modifier = Modifier
                    .size(69.dp)
                    .background(Color(0xFFE23744), CircleShape)
                    .clickable(onClick = onEndCall),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_call_cancel),
                    contentDescription = "End Call",
                    tint = Color.White,
                    modifier = Modifier
                        .padding(2.3.dp)
                        .width(49.3523.dp)
                        .height(17.76853.dp)
                )
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ActionItem(
                icon = currentAudioRoute?.iconRes ?: R.drawable.ic_volume,
                label = currentAudioRoute?.let { stringResource(id = it.stringRes) } ?: "Speaker",
                onClick = onSpeaker,
                size = Modifier
                    .padding(1.5.dp)
                    .size(24.dp),
                isSelected = isSpeakerOn
            )
            Spacer(modifier = Modifier.height(19.dp))
            ActionItem(
                icon = R.drawable.ic_more, label = "More", onClick = onMore, size = Modifier
                    .padding(1.5.dp)
                    .size(24.dp)
            )
        }
    }
}

@Composable
private fun ActionItem(
    icon: Int,
    label: String,
    size: Modifier,
    onClick: () -> Unit,
    isEnabled: Boolean = true,
    isSelected: Boolean = false
) {
    val backgroundColor = if (isSelected&&isEnabled) Color(0xff50cc6c) else Color(0x66000000)
    val iconTint = if (isEnabled) Color.White else Color(0x66FFFFFF)
    val textColor = if (isEnabled) Color(0x66FFFFFF) else Color(0x33FFFFFF)
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(80.dp), // Cố định chiều rộng
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(backgroundColor)
                .clickable(enabled = isEnabled) {
                    if (isEnabled) {
                        onClick()
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = label,
                tint = iconTint,
                modifier = size.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = label,
            style = TextStyle(
                fontSize = 12.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = textColor,
                textAlign = TextAlign.Center,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(80.dp)
        )
    }
}