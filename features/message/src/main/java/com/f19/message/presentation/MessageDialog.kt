package com.f19.message.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.window.DialogProperties
import com.f19.designsystem.components.MaxWidthColumn
import com.f19.designsystem.components.MaxWidthRow
import com.f19.l10n.R
import fzPoppins

@Composable
fun ConfirmDeleteDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    isConversation: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        containerColor = Color.White,
        tonalElevation = 8.dp,
        title = {
            Text(
                text = stringResource(id= R.string.smsScreens_deleteDialog_confirmDeleteTitle),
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
                text = if(isConversation) stringResource(id= R.string.conversationListScreen_deleteDialog_confirmDeleteConversation) else stringResource(id = R.string.chatScreen_deleteDialog_confirmDeleteMessage),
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
                Text(text = stringResource(id= R.string.smsScreens_deleteDialog_optionDelete),)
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
                Text(text = stringResource(id= R.string.smsScreens_dialog_optionCancel))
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
                text = stringResource(id= R.string.smsScreens_requestDeletePermission_message),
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
                Text(text = stringResource(id= R.string.smsScreens_requestDeletePermissionDialog_optionGrantPermission),)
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
                Text(text = stringResource(id= R.string.smsScreens_dialog_optionCancel),)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlockNumberConfirmDialog(
    onDismiss: () -> Unit,
    onConfirmBlock: () -> Unit,
    isMultiple: Boolean = false,
    numbersCount: Int = 0
) {
    BasicAlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ),
        modifier = Modifier.padding(horizontal = 24.dp)
    ) {
        MaxWidthColumn(
            modifier = Modifier
                .background(
                    Color.White,
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(
                    vertical = 10.dp,
                    horizontal = 20.dp
                )
        ) {
            Text(
                text = if(isMultiple) stringResource(id = R.string.chatScreen_blockMultipleNumberConfirmDialog_title,numbersCount) else stringResource(id = R.string.chatScreen_blockNumberConfirmDialog_title),
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF333333)
                )
            )

            Spacer(modifier = Modifier.padding(top = 5.dp))

            Text(
                text = if(isMultiple) stringResource(id = R.string.chatScreen_blockMultipleNumberConfirmDialog_subtitle,numbersCount) else stringResource(id = com.f19.l10n.R.string.chatScreen_blockNumberConfirmDialog_subtitle),
                style = TextStyle(
                    fontSize = 12.sp,
                    color = Color(0xB2000000)
                )
            )

            Spacer(modifier = Modifier.padding(top = 5.dp))

            MaxWidthRow(
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(100.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = Color(0x1A000000)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color(0xB2333333),
                    ),
                    contentPadding = PaddingValues(
                        vertical = 7.dp,
                        horizontal = 15.dp
                    )
                ) {
                    Text(
                        text = stringResource(id = com.f19.l10n.R.string.chatScreen_blockNumberConfirmDialog_cancelButton),
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Button(
                    onClick = onConfirmBlock,
                    shape = RoundedCornerShape(100.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0x33E23744),
                        contentColor = Color(0xFFE23744)
                    ),
                    contentPadding = PaddingValues(
                        vertical = 7.dp,
                        horizontal = 15.dp
                    )
                ) {
                    Text(
                        text = stringResource(id = com.f19.l10n.R.string.chatScreen_blockNumberConfirmDialog_confirmButton),
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnblockContactDialog(
    contactName: String? = "",
    contactAddress: String = "",
    onDismiss: () -> Unit,
    onConfirmUnblock: () -> Unit,
    isMultiple: Boolean = false,
    numbersCount: Int = 0
) {
    BasicAlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ),
        modifier = Modifier.padding(horizontal = 24.dp)
    ) {
        MaxWidthColumn(
            modifier = Modifier
                .background(
                    Color.White,
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(
                    vertical = 10.dp,
                    horizontal = 20.dp
                )
        ) {
            Text(
                text = if(isMultiple) stringResource(id = R.string.chatScreen_unblockMultipleNumberDialog_title,numbersCount) else stringResource(
                    id = R.string.chatScreen_unblockNumberDialog_title,
                    contactName?.takeIf { it.isNotEmpty() } ?: contactAddress
                ),
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF333333)
                )
            )

            Spacer(modifier = Modifier.padding(top = 5.dp))

            Text(
                text =if(isMultiple) stringResource(id = R.string.chatScreen_unblockMultipleNumberDialog_subtitle,numbersCount) else stringResource(id = com.f19.l10n.R.string.chatScreen_unblockNumberDialog_subtitle),
                style = TextStyle(
                    fontSize = 12.sp,
                    color = Color(0xB2000000)
                )
            )

            Spacer(modifier = Modifier.padding(top = 5.dp))

            MaxWidthRow(
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(100.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = Color(0x1A000000)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color(0xB2333333),
                    ),
                    contentPadding = PaddingValues(
                        vertical = 7.dp,
                        horizontal = 15.dp
                    )
                ) {
                    Text(
                        text = stringResource(id = com.f19.l10n.R.string.chatScreen_unblockNumberDialog_cancelButton),
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Button(
                    onClick = onConfirmUnblock,
                    shape = RoundedCornerShape(100.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0x33E23744),
                        contentColor = Color(0xFFE23744)
                    ),
                    contentPadding = PaddingValues(
                        vertical = 7.dp,
                        horizontal = 15.dp
                    )
                ) {
                    Text(
                        text = stringResource(id = com.f19.l10n.R.string.chatScreen_unblockNumberDialog_confirmButton),
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    )
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnblockContactDialog(
    onDismiss: () -> Unit,
    onConfirmUnblock: () -> Unit
) {
    BasicAlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ),
        modifier = Modifier.padding(horizontal = 24.dp)
    ) {
        MaxWidthColumn(
            modifier = Modifier
                .background(
                    Color.White,
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(
                    vertical = 10.dp,
                    horizontal = 20.dp
                )
        ) {
            Text(
                text = stringResource(
                    id = R.string.chatScreen_unblockNumberDialog_title
                ),
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF333333)
                )
            )

            Spacer(modifier = Modifier.padding(top = 5.dp))

            Text(
                text = stringResource(id = com.f19.l10n.R.string.chatScreen_unblockNumberDialog_subtitle),
                style = TextStyle(
                    fontSize = 12.sp,
                    color = Color(0xB2000000)
                )
            )

            Spacer(modifier = Modifier.padding(top = 5.dp))

            MaxWidthRow(
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(100.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = Color(0x1A000000)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color(0xB2333333),
                    ),
                    contentPadding = PaddingValues(
                        vertical = 7.dp,
                        horizontal = 15.dp
                    )
                ) {
                    Text(
                        text = stringResource(id = com.f19.l10n.R.string.chatScreen_unblockNumberDialog_cancelButton),
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Button(
                    onClick = onConfirmUnblock,
                    shape = RoundedCornerShape(100.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0x33E23744),
                        contentColor = Color(0xFFE23744)
                    ),
                    contentPadding = PaddingValues(
                        vertical = 7.dp,
                        horizontal = 15.dp
                    )
                ) {
                    Text(
                        text = stringResource(id = com.f19.l10n.R.string.chatScreen_unblockNumberDialog_confirmButton),
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    )
                }
            }
        }
    }
}
