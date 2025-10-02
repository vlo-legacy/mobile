package com.f19.call.activity.call.view.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.l10n.R as L10nR
import com.f19.resource.R
import fzPoppins

@Composable
fun CallEndActionsBar(
    isBlock: Boolean,
    onRecall: () -> Unit,
    onMessage: () -> Unit,
    onAddContrast: () -> Unit,
    onBlock: () -> Unit,
    onRemoveBlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ActionItem(
            icon = painterResource(R.drawable.ic_call_calling_call_log),
            label = stringResource(L10nR.string.callEndActionsBar_call),
            onClick = onRecall,
            modifier = Modifier.weight(1f)
        )
        ActionItem(
            icon = painterResource(R.drawable.chat),
            label = stringResource(L10nR.string.callEndActionsBar_message),
            onClick = onMessage,
            modifier = Modifier.weight(1f)
        )
        ActionItem(
            icon = painterResource(R.drawable.ic_add_contact_dial_pad),
            label = stringResource(L10nR.string.callEndActionsBar_saveNumber),
            onClick = onAddContrast,
            modifier = Modifier.weight(1f)
        )
        ActionItem(
            icon = painterResource(R.drawable.ic_block),
            label = if(isBlock) stringResource(L10nR.string.callEndActionsBar_unblockNumber) else stringResource(L10nR.string.callEndActionsBar_blockNumber),
            onClick = if(isBlock) onRemoveBlock else onBlock,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ActionItem(
    icon: Painter,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = icon,
            contentDescription = label,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = label,
            style = TextStyle(
                fontSize = 12.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = Color(0x66FFFFFF),

                textAlign = TextAlign.Center,
            )
        )
    }
}
