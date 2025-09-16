package com.f19.truecaller.ui

import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.f19.common.constants.Destination
import com.f19.common.constants.Destination.MessageDetail
import com.f19.common.navigation.NavControllerHolder
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.message.notification.SmsNotificationService.Companion.DESTINATION_MESSAGE_DETAIL
import com.f19.message.notification.SmsNotificationService.Companion.EXTRA_ADDRESS
import com.f19.message.notification.SmsNotificationService.Companion.EXTRA_CONTACT_NAME
import com.f19.message.notification.SmsNotificationService.Companion.EXTRA_NAVIGATE_TO
import com.f19.message.notification.SmsNotificationService.Companion.EXTRA_THREAD_ID
import com.f19.truecaller.navigation.NavGraph
import com.f19.truecaller.viewmodel.MainViewModel
import kotlinx.coroutines.delay

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun AdaptiveApp(
    viewModel: MainViewModel,
    snackbarViewModel: AppSnackbarViewModel,
) {
    val navController = rememberNavController()
    val pendingIntent by viewModel.pendingIntent.collectAsStateWithLifecycle()

    val isNavControllerReady by remember {
        derivedStateOf {
            navController.currentBackStackEntry != null
        }
    }

    SessionExpiredHandler(
        navHostController = navController,
        mainViewModel = viewModel
    )

    LaunchedEffect(pendingIntent) {
        pendingIntent?.let { intent ->
            val navigateTo = intent.getStringExtra(EXTRA_NAVIGATE_TO)

            if (navigateTo == DESTINATION_MESSAGE_DETAIL) {
                val threadId = intent.getLongExtra(EXTRA_THREAD_ID, -1L)
                val address = intent.getStringExtra(EXTRA_ADDRESS) ?: ""
                val contactName = intent.getStringExtra(EXTRA_CONTACT_NAME)

                navController.navigate(
                    MessageDetail(
                        threadId = threadId,
                        contactName = contactName,
                        contactAddress = address,
                    )
                )
            }
            viewModel.setPendingIntent(null)
        }
    }

    NavGraph(
        navHostController = navController,
        snackbarViewModel = snackbarViewModel,
        mainViewModel = viewModel
    )
}