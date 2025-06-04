package com.f19.auth.login_screen.send_message_screen.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.auth.login_screen.send_message_screen.ui.SendMessageScreen
import com.f19.auth.login_screen.send_message_screen.ui.viewmodel.SendMessageViewModel
import com.f19.common.snackbarhost.AppSnackbarViewModel

@Composable
fun SendMessageRouter(
    navController: NavController,
    snackbarViewModel: AppSnackbarViewModel,
    viewModel: SendMessageViewModel = hiltViewModel(),
) {
    SendMessageScreen(
        navController = navController,
        viewModel = viewModel,
        snackbarViewModel=snackbarViewModel,
    )
}