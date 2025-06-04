package com.f19.auth.login_screen.send_message_screen.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

fun NavGraphBuilder.sendMessage(
    navController: NavController,
    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(route = Destination.SentOtp.path) {
        SendMessageRouter(
            navController = navController,
            snackbarViewModel=snackbarViewModel,
        )
    }
}