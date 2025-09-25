package com.f19.phone.ui.view.component.blocked_contacts

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Text
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.call.model.BlockedNumber
import com.f19.model.response.BlockedContact
import com.f19.model.response.BlockedContactToDB
import com.f19.resource.R
import fzPoppins
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BlockContactCard(blockedNumber: BlockedContactToDB, actionClick: () -> Unit) {
    Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = actionClick)
                .background(
                    Color.Transparent
                )
                .padding(
                    top = 12.dp,
                    bottom = 0.dp
                ),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column (modifier = Modifier.weight(1f)){
                Text(
                    (if (blockedNumber.fileAs?.isEmpty() ?: "".isEmpty()) {
                        blockedNumber.primaryPhone.toString()
                    } else {
                        blockedNumber.fileAs
                    }).toString(),
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500),
                        color = Color(0xFFE23744),

                        )
                )
                Spacer(modifier = Modifier.size(4.dp))
                Text(
//                    "${blockedNumber.primaryPhone} (${blockedNumber.primaryPhone}) - 01/05/2025",
                    "${blockedNumber.primaryPhone} - ${formatDate(blockedNumber.createdAt)}",
                    style = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = Color(0x66000000),

                        )
                )
            }
            Image(
                painter = painterResource(id = R.drawable.ic_unblock),
                contentDescription = null,
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(stringResource(com.f19.l10n.R.string.blockContactCard_unblock), style = TextStyle(
                fontSize = 12.sp,
                lineHeight = 24.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = Color(0xFF333333),

                ))
        }
        Spacer(modifier = Modifier.size(13.5.dp))
        HorizontalDivider(
            color = Color(0xfff5f5f5)
        )
    }
}

private fun formatDate(timestamp: Long): String {
    val date = Date(timestamp)
    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return formatter.format(date)
}