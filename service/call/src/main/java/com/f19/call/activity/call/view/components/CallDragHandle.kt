package com.f19.call.activity.call.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import com.f19.resource.R


@Composable
fun CallDragHandle(
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DragToConfirmCallButton(
                onConfirmed = {
                    onDecline()
                },
                painterResource = R.drawable.ic_reject_call_button,
                title = "Từ chối",
                modifier = Modifier.weight(1f)
            )
            DragToConfirmCallButton(
                onConfirmed = {
                    onAccept()
                },
                painterResource = R.drawable.ic_accept_call_button,
                title = "Trả lời",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

