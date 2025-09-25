package com.f19.phone.ui.view.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import fzPoppins

@Composable
fun UnBlockDialog(
    title: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        containerColor = Color.White,
        tonalElevation = 8.dp,
        title = {
            Text(
                text = stringResource(com.f19.l10n.R.string.unblockDialog_title, title),
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(500),
                    color = Color(0xFF333333),

                    )
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFFE23744),
                    containerColor = Color(0x33E23744)
                ),
                shape = RoundedCornerShape(100.dp)
            ) {
                Text(
                    stringResource(com.f19.l10n.R.string.unblockDialog_confirm), style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500),
                        color = Color(0xFFE23744),

                        textAlign = TextAlign.Center,
                    )
                )
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(100.dp),
                border = BorderStroke(1.dp, Color(0xB2333333)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xB2333333),
                    containerColor = Color(0xFFFFFFFF),
                )
            ) {
                Text(
                    stringResource(com.f19.l10n.R.string.unblockDialog_reject),
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500),
                        color = Color(0xB2333333),

                        textAlign = TextAlign.Center,
                    )
                )
            }
        }
    )
}