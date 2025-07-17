package com.f19.truecaller

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.ViewTreeObserver
import android.view.animation.AnticipateInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.f19.common.BlockedNumbersManager
import com.f19.common.logging.AppLogger
import com.f19.common.snackbarhost.AppSnackbarMessage
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.designsystem.constants.AppConstants.FIREBASE_TOKEN
import com.f19.designsystem.theme.TrueCallerAppTheme
import com.f19.truecaller.ui.AdaptiveApp
import com.f19.truecaller.viewmodel.MainViewModel
import com.f19.home_container.update.UpdateViewModel
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private var splashScreen: SplashScreen? = null
    private var keepSplashOnScreen = true
    private val delay = 1500L // 3 seconds delay

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Install splash screen
        splashScreen = installSplashScreen()
        
        // Keep splash screen on until animation is done
        splashScreen?.setKeepOnScreenCondition { keepSplashOnScreen }

        // Set up exit animation
        setupSplashScreenExitAnimation()

        BlockedNumbersManager.initializeDefaultBlockedNumbers(this)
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

        // Start a timer to dismiss splash screen after delay
        Handler(Looper.getMainLooper()).postDelayed({
            keepSplashOnScreen = false
        }, delay)

        setContent {
            val viewModel: MainViewModel = hiltViewModel()
            val appConfig by viewModel.appConfig.collectAsStateWithLifecycle()
            val updateViewModel: UpdateViewModel = hiltViewModel()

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
                        snackbarViewModel=snackbarViewModel,
                    )
                    GlobalSnackBarHost(globalSnackbarHostState)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // UpdateViewModel sẽ được khởi tạo trong Compose, ta chỉ cần đảm bảo lifecycle
    }

    override fun onDestroy() {
        super.onDestroy()
        // UpdateViewModel sẽ tự cleanup qua onCleared()
    }

    private fun setupSplashScreenExitAnimation() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            splashScreen?.setOnExitAnimationListener { splashScreenView ->
                // Create slide animation from left to right
                val slideOut = ObjectAnimator.ofFloat(
                    splashScreenView.view,
                    View.TRANSLATION_X,
                    0f,
                    splashScreenView.view.width.toFloat()
                )

                slideOut.interpolator = AnticipateInterpolator()
                slideOut.duration = 300L // 600ms for slide animation

                // Animate out the splash screen by sliding to the right
                slideOut.doOnEnd {
                    splashScreenView.remove()
                }

                slideOut.start()
            }
        }
    }
}

