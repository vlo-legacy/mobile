package com.f19.truecaller.ui

import android.content.Intent
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.f19.common.constants.Destination.MessageDetail
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.message.notification.SmsNotificationService.Companion.DESTINATION_MESSAGE_DETAIL
import com.f19.message.notification.SmsNotificationService.Companion.EXTRA_ADDRESS
import com.f19.message.notification.SmsNotificationService.Companion.EXTRA_CONTACT_NAME
import com.f19.message.notification.SmsNotificationService.Companion.EXTRA_NAVIGATE_TO
import com.f19.message.notification.SmsNotificationService.Companion.EXTRA_THREAD_ID
import com.f19.truecaller.navigation.NavGraph
import com.f19.truecaller.viewmodel.MainViewModel

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun AdaptiveApp(
    viewModel: MainViewModel,
    snackbarViewModel: AppSnackbarViewModel,
) {
    val navController = rememberNavController()

    SessionExpiredHandler(
        mainViewModel = viewModel
    )

    NavGraph(
        navHostController = navController,
        snackbarViewModel = snackbarViewModel,
        mainViewModel = viewModel
    )
}