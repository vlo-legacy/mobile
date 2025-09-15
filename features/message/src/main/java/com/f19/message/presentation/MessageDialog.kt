package com.f19.message.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.l10n.R
import fzPoppins

@Composable
fun ConfirmDeleteDialog(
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
                text = stringResource(id= R.string.DeleteDialog_confirmDeleteTitle),
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(500),
                    color = Color(0xFF333333),

                    )
            )
        },
        text = {
            Text(
                text = stringResource(id= R.string.DeleteDialog_confirmDeleteMessage),
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xB2000000),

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
                Text(text = stringResource(id= R.string.DeleteDialog_optionDelete),)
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
                Text(text = stringResource(id= R.string.Dialog_optionCancel))
            }
        }
    )
}

@Composable
fun RequestDeletePermissionDialog(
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
        text = {
            Text(
                text = stringResource(id= R.string.RequestDeletePermission_message),
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xB2000000),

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
                Text(text = stringResource(id= R.string.RequestDeletePermissionDialog_optionGrantPermission),)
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
                Text(text = stringResource(id= R.string.Dialog_optionCancel),)
            }
        }
    )
}
