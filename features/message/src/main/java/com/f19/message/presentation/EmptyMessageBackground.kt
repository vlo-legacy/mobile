package com.f19.message.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import com.f19.resource.R
import fzPoppins


@Composable
fun EmptyMessageBackground(
    contactDisplayName: String?
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_empty_message),
                contentDescription = "",
                modifier = Modifier.height(187.dp).width(234.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(id = com.f19.l10n.R.string.messageBackground_noSmsMessages_title) ,
                style = TextStyle(
                    fontSize = 18.75.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(600),
                    color = Color(0xFF4A4A4A),
                    textAlign = TextAlign.Center,
                )
            )
            Text(
                text = contactDisplayName?.let { stringResource(id = com.f19.l10n.R.string.chatScreenBackground_noSmsMessages_description,it) }
                    ?: stringResource(id = com.f19.l10n.R.string.messageBackground_noSmsMessages_description),
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF9E9E9E),
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.padding(horizontal = 32.dp)
            )
        }
    }
}