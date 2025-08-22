package com.f19.truecaller.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.f19.common.constants.NavRoute
import com.f19.common.extensions.safeCollectFlow
import com.f19.truecaller.viewmodel.MainViewModel

@Composable
fun SessionExpiredHandler(
    navHostController: NavHostController,
    mainViewModel: MainViewModel,
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    val showSessionExpiredDialog = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        lifecycleOwner.safeCollectFlow(mainViewModel.tokenExpiredFlow) {
            navHostController.navigate(NavRoute.AuthRoute.route) {
                popUpTo(0) { inclusive = true }
            }
            showSessionExpiredDialog.value = true
        }
    }

    if (showSessionExpiredDialog.value) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Phiên đăng nhập hết hạn") },
            text = { Text("Vui lòng đăng nhập lại.") },
            confirmButton = {
                TextButton(onClick = {
                    showSessionExpiredDialog.value = false
                }) {
                    Text("OK")
                }
            }
        )
    }
}
