package com.f19.truecaller

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.f19.common.logging.AppLogger
import com.f19.designsystem.theme.TrueCallerAppTheme
import com.f19.truecaller.ui.AdaptiveApp
import com.f19.truecaller.viewmodel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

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

