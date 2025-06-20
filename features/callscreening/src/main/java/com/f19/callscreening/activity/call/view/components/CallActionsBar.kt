package com.f19.callscreening.activity.call.view.components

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.resource.R
import fzPoppins

@Composable
fun CallActionsBar(
    onMute: () -> Unit,
    onKeypad: () -> Unit,
    onSpeaker: () -> Unit,
    onVoiceCall: () -> Unit,
    onEndCall: () -> Unit,
    onMore: () -> Unit,
) {
    Row (
        modifier = Modifier
            .fillMaxWidth(),
//            .padding(horizontal = 36.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ){
        Column (
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            ActionItem(
                icon = R.drawable.ic_mic_off,
                label = "Mute",
                onClick = onMute,
                size = Modifier
                    .padding(1.5.dp)
                    .size(24.dp)
            )
            Spacer(modifier = Modifier.height(19.dp))
            ActionItem(
                icon = R.drawable.voice_call,
                label = "Voice Call",
                onClick = onVoiceCall,
                size = Modifier
                    .padding(0.dp)
                    .width(28.28285.dp)
                    .height(20.dp)
            )
        }
        Column (
            horizontalAlignment = Alignment.CenterHorizontally
        ){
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
        Column (
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            ActionItem(
                icon = R.drawable.ic_volume,
                label = "Speaker",
                onClick = onSpeaker,
                size = Modifier
                    .padding(1.5.dp)
                    .size(24.dp)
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
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
//            .width(56.dp)
//            .height(74.dp)
            .clickable(onClick = onClick)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        IconButton(onClick = onClick) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = label,
                tint = Color.White,
                modifier = size
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = label,
            style = TextStyle(
                fontSize = 12.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = Color(0x66FFFFFF),

                textAlign = TextAlign.Right,
            )
        )
    }
}