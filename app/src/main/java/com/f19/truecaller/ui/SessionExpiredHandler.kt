package com.f19.truecaller.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.f19.common.extensions.safeCollectFlow
import com.f19.l10n.R
import com.f19.truecaller.viewmodel.MainViewModel

@Composable
fun SessionExpiredHandler(
    mainViewModel: MainViewModel,
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    val showSessionExpiredDialog = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        lifecycleOwner.safeCollectFlow(mainViewModel.tokenExpiredFlow) {
            mainViewModel.forceLogout()
            showSessionExpiredDialog.value = true
        }
    }

    if (showSessionExpiredDialog.value) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(id = R.string.sessionExpiredDialog_title)) },
            text = { Text(stringResource(id = R.string.sessionExpiredDialog_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showSessionExpiredDialog.value = false
                }) {
                    Text(stringResource(id = R.string.sessionExpiredDialog_confirmButton))
                }
            }
        )
    }
}
