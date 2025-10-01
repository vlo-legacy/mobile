package com.f19.truecaller

import android.animation.ObjectAnimator
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnticipateInterpolator
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.core.animation.doOnEnd
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.f19.call.extensions.baseConfig
import com.f19.common.constants.Destination
import com.f19.common.logging.AppLogger
import com.f19.common.snackbarhost.AppSnackbarMessage
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.designsystem.components.connectivity.ConnectivitySnackbar
import com.f19.designsystem.constants.AppConstants.FIREBASE_TOKEN
import com.f19.designsystem.theme.TrueCallerAppTheme
import com.f19.home_container.update.UpdateViewModel
import com.f19.truecaller.ui.AdaptiveApp
import com.f19.truecaller.viewmodel.MainViewModel
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private var splashScreen: SplashScreen? = null
    private var keepSplashOnScreen = true
    private val delay = 800L // 3 seconds delay
    private val viewModel: MainViewModel by viewModels()

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Install splash screen
        splashScreen = installSplashScreen()

        // Keep splash screen on until animation is done
        splashScreen?.setKeepOnScreenCondition { keepSplashOnScreen }

        // Set up exit animation
        setupSplashScreenExitAnimation()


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
        intent?.let { incomingIntent ->
            when (incomingIntent.action) {
                Intent.ACTION_SENDTO -> {
                    val data = incomingIntent.data
                    data?.let { uri ->
                        val phoneNumber = uri.schemeSpecificPart.split("?")[0]

                        val deepLinkUri = "vlo_app://${Destination.HomeContainer.path}/${phoneNumber}"
                        val messageIntent = Intent(Intent.ACTION_VIEW, deepLinkUri.toUri()).apply {
                            setPackage(packageName)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }

                        startActivity(messageIntent)
                    }
                }
                else -> {}
            }
        }

        // Start a timer to dismiss splash screen after delay
        Handler(Looper.getMainLooper()).postDelayed({
            keepSplashOnScreen = false
        }, delay)

        setContent {
            val appConfig by viewModel.appConfig.collectAsStateWithLifecycle()
            val updateViewModel: UpdateViewModel = hiltViewModel()

            val globalSnackbarHostState = remember { SnackbarHostState() }
            val snackbarViewModel: AppSnackbarViewModel = hiltViewModel()

            LaunchedEffect(Unit) {
                snackbarViewModel.snackbarFlow.collect { msg ->
                    val actionLabel = when (msg) {
                        is AppSnackbarMessage.Error -> null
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
            TrueCallerAppTheme(darkTheme = appConfig?.isDarkMode ?: false) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AdaptiveApp(
                        viewModel = viewModel,
                        snackbarViewModel = snackbarViewModel,
                    )
                    GlobalSnackBarHost(globalSnackbarHostState)
                    ConnectivitySnackbar()
                }
            }
        }
    }

    override fun attachBaseContext(newBase: Context) {
        val lang = newBase.baseConfig.userSetLanguage
        val config = Configuration(newBase.resources.configuration)
        config.setLocale(Locale(lang))
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onResume() {
        super.onResume()
        // UpdateViewModel sẽ được khởi tạo trong Compose, ta chỉ cần đảm bảo lifecycle
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val composeView = window.decorView
            .findViewById<ViewGroup>(android.R.id.content)
            .getChildAt(0) as? ComposeView
        composeView?.dispatchConfigurationChanged(newConfig)
    }

    override fun onDestroy() {
        super.onDestroy()
        // UpdateViewModel sẽ tự cleanup qua onCleared()
    }

    private fun setupSplashScreenExitAnimation() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            splashScreen?.setOnExitAnimationListener { splashScreenView ->
                val slideOut = ObjectAnimator.ofFloat(
                    splashScreenView.view,
                    View.TRANSLATION_X,
                    0f,
                    splashScreenView.view.width.toFloat()
                )

                slideOut.interpolator = AnticipateInterpolator()
                slideOut.duration = 300L

                slideOut.doOnEnd {
                    splashScreenView.remove()
                }

                slideOut.start()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}

