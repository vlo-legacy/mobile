package com.f19.block_phone_vlo.ui.view.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.material.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.common.extensions.toDateString
import com.f19.model.response.BlockedContactToDB
import com.f19.resource.R
import fzPoppins

@Composable
fun BlockedNumbersCard(
    blockedNumbers: List<BlockedContactToDB>,
    onUnblockClick: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .wrapContentHeight()
            .fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0x1A000000))
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {

            Text(
                text = stringResource(id = com.f19.l10n.R.string.blockPhoneScreen_blockListTitle),
                style = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 36.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0x99333333),

                    textAlign = TextAlign.Center,
                )
            )

            LazyColumn(
//                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(blockedNumbers) { item ->
                    BlockedNumberItem(
                        blockedNumber = item,
                        onUnblockClick = onUnblockClick
                    )
                }
            }
        }
    }
}

@Composable
fun BlockedNumberItem(
    blockedNumber: BlockedContactToDB,
    onUnblockClick: (String) -> Unit
) {
    Box(modifier = Modifier
        .fillMaxWidth()
        .height(78.dp)) {
        Row(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Block icon
            Icon(
                painter = painterResource(R.drawable.ic_block),
                contentDescription = null,
                tint = Color.Red,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(15.dp))

            // Number and label/date
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = blockedNumber.primaryPhone.toString(),
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500),
                        color = Color(0xFF1F2A37),

                        )
                )
                Text(
                    text = "${blockedNumber.fileAs} · ${blockedNumber.updatedAt.toDateString()}",
                    style = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = Color(0x66000000),

                        )
                )
            }

            // Unblock action
            TextButton(
                onClick = { onUnblockClick(blockedNumber.primaryPhone.toString()) }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_unblock),
                    contentDescription = null,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(id = com.f19.l10n.R.string.blockPhoneScreen_unblockButton),
                    style = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 24.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = Color(0xFF333333),

                        )
                )
            }
        }

        Divider(
            modifier = Modifier
                .align(Alignment.BottomStart)   // Divider ở sát dưới
                .fillMaxWidth()
        )
    }
}