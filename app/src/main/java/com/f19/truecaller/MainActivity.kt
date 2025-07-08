package com.f19.truecaller

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.f19.common.BlockedNumbersManager
import com.f19.common.logging.AppLogger
import com.f19.common.snackbarhost.AppSnackbarMessage
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.designsystem.constants.AppConstants.FIREBASE_TOKEN
//import com.f19.common.snackbar_host.GlobalSnackbarHost
import com.f19.designsystem.theme.TrueCallerAppTheme
import com.f19.truecaller.ui.AdaptiveApp
import com.f19.truecaller.viewmodel.MainViewModel
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        BlockedNumbersManager.initializeDefaultBlockedNumbers(this)///test bloacked
        BlockedNumbersManager.removeBlockedNumber(this,"+84971546951")///test bloacked
//        BlockedNumbersManager.addBlockedNumber(this,"+84965439690")
//        BlockedNumbersManager.addBlockedNumber(this,"+84971546951")
        enableEdgeToEdge()
        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.w("FCM", "Fetching FCM registration token failed", task.exception)
                    return@addOnCompleteListener
                }
                val token = task.result
                FIREBASE_TOKEN = token
                Log.d("FCM", "FCM Token on app start: $token")
            }
        installSplashScreen()
        AppLogger.e(message = "ok")
        setContent {
            val viewModel: MainViewModel = hiltViewModel()
            val appConfig by viewModel.appConfig.collectAsStateWithLifecycle()

            val globalSnackbarHostState = remember { SnackbarHostState() }
            val snackbarViewModel: AppSnackbarViewModel = hiltViewModel()

            LaunchedEffect(Unit) {
                snackbarViewModel.snackbarFlow.collect { msg ->
                    val actionLabel = when (msg) {
                        is AppSnackbarMessage.Error -> {
                            if (msg.retryAction != null) "Retry" else null
                        }
                        else -> null
                    }

                    val result = globalSnackbarHostState.showSnackbar(
                        message = msg.message,
                        actionLabel = actionLabel,
                        duration = SnackbarDuration.Short
                    )

                    if (result == SnackbarResult.ActionPerformed) {
                        if (msg is AppSnackbarMessage.Error) {
                            msg.retryAction?.invoke()
                        }
                    }
                }
            }
            AppLogger.d(message="isDarkMode ${appConfig}")
            TrueCallerAppTheme(darkTheme = appConfig?.isDarkMode ?: false) {
                Box(modifier = Modifier.fillMaxSize()){
                    AdaptiveApp(
                        viewModel = viewModel,
                        snackbarViewModel=snackbarViewModel
                    )
                    GlobalSnackBarHost(globalSnackbarHostState)
                }
            }
        }
    }

}

