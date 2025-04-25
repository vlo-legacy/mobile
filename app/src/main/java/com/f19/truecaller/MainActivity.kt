package com.f19.truecaller

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.f19.common.logging.AppLogger
import com.f19.designsystem.constants.AppConstants.FIREBASE_TOKEN
import com.f19.designsystem.theme.TrueCallerAppTheme
import com.f19.truecaller.ui.AdaptiveApp
import com.f19.truecaller.viewmodel.MainViewModel
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.w("FCM", "Fetching FCM registration token failed", task.exception)
                    return@addOnCompleteListener
                }

                // Gán token vào biến toàn cục
                val token = task.result
                FIREBASE_TOKEN = token
                Log.d("FCM", "FCM Token on app start: $token")
            }
        installSplashScreen()
        AppLogger.e(message = "ok")
        setContent {
            val viewModel: MainViewModel = hiltViewModel()
            val appConfig by viewModel.appConfig.collectAsStateWithLifecycle()

            TrueCallerAppTheme(darkTheme = appConfig?.isDarkMode ?: true) {
                AdaptiveApp(
                    viewModel = viewModel,
                )
            }
        }
    }

}

