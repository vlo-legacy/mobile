package com.f19.truecaller

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Telephony
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.f19.common.logging.AppLogger
import com.f19.common.snackbarhost.AppSnackbarMessage
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.designsystem.constants.AppConstants.FIREBASE_TOKEN
import com.f19.designsystem.theme.TrueCallerAppTheme
import com.f19.truecaller.navigation.NavGraph
import com.f19.truecaller.ui.AdaptiveApp
import com.f19.truecaller.viewmodel.MainViewModel
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint
import androidx.navigation.compose.rememberNavController

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val SMS_PERMISSION_CODE = 100
    private val NOTIFICATION_PERMISSION_CODE = 101
    private val MMS_PERMISSION_CODE = 102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Yêu cầu quyền runtime
        requestPermissions()
        setDefaultSmsAppIfNeeded()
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

            AppLogger.d(message = "isDarkMode ${appConfig}")
            TrueCallerAppTheme(darkTheme = appConfig?.isDarkMode ?: false) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AdaptiveApp(
                        viewModel = viewModel,
                        snackbarViewModel = snackbarViewModel
                    )
                    GlobalSnackBarHost(globalSnackbarHostState)
                }
            }
        }
    }

    private fun requestPermissions() {
        // Yêu cầu quyền SMS
        val smsPermissions = arrayOf(
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.READ_SMS
        )
        val smsPermissionsToRequest = smsPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (smsPermissionsToRequest.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, smsPermissionsToRequest.toTypedArray(), SMS_PERMISSION_CODE)
        }

        // Yêu cầu quyền MMS
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_MMS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECEIVE_MMS), MMS_PERMISSION_CODE)
        }

        // Yêu cầu quyền thông báo (Android 13+)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), NOTIFICATION_PERMISSION_CODE)
            }
        }
    }
    private fun setDefaultSmsAppIfNeeded() {
        val defaultSmsApp = Telephony.Sms.getDefaultSmsPackage(this)
        if (defaultSmsApp != packageName) {
            val intent = Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT)
            intent.putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, packageName)
            startActivity(intent)
        }
    }
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            SMS_PERMISSION_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Log.d("MainActivity", "SMS permissions granted")
                } else {
                    Log.e("MainActivity", "SMS permissions denied")
                }
            }
            MMS_PERMISSION_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Log.d("MainActivity", "MMS permission granted")
                } else {
                    Log.e("MainActivity", "MMS permission denied")
                }
            }
            NOTIFICATION_PERMISSION_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Log.d("MainActivity", "Notification permission granted")
                } else {
                    Log.e("MainActivity", "Notification permission denied")
                }
            }
        }
    }
}