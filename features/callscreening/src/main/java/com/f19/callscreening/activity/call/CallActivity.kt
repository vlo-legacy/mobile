package com.f19.callscreening.activity.call

import android.annotation.SuppressLint
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import android.os.PowerManager
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.f19.callscreening.activity.call.view.CallScreen
import com.f19.callscreening.activity.call.viewmodel.CallViewModel
import com.f19.callscreening.activity.dialer.DialerActivity
import com.f19.callscreening.extensions.audioManager
import com.f19.callscreening.helpers.CallManager
import com.f19.callscreening.helpers.NoCall
import com.f19.callscreening.helpers.isOreoMr1Plus
import com.f19.callscreening.helpers.isOreoPlus
import com.f19.designsystem.theme.TrueCallerAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CallActivity : ComponentActivity() {
    companion object {
        fun getStartIntent(context: Context): Intent {
            val openAppIntent = Intent(context, CallActivity::class.java)
            openAppIntent.flags = Intent.FLAG_ACTIVITY_BROUGHT_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            return openAppIntent
        }
    }

    private var screenOnWakeLock: PowerManager.WakeLock? = null

    private val callViewModel: CallViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (CallManager.getPhoneState() == NoCall) {
            finish()
            return
        }

        audioManager.mode = AudioManager.MODE_IN_CALL

        addLockScreenFlags()
        CallManager.addListener(callViewModel.callCallback)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            TrueCallerAppTheme {
//                val vm: CallViewModel = hiltViewModel()
                Box(modifier = Modifier.fillMaxSize()){
                    CallScreen(
                        viewModel = callViewModel
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        callViewModel.updateState()
    }

    @SuppressLint("NewApi")
    private fun addLockScreenFlags() {
        if (isOreoMr1Plus()) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                        or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                        or WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
                        or WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        if (isOreoPlus()) {
            (getSystemService(KEYGUARD_SERVICE) as KeyguardManager).requestDismissKeyguard(this, null)
        } else {
            window.addFlags(WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD)
        }

        try {
            val powerManager = getSystemService(POWER_SERVICE) as PowerManager
            screenOnWakeLock = powerManager.newWakeLock(PowerManager.FULL_WAKE_LOCK, "org.f19.truecaller:full_wake_lock")
            screenOnWakeLock!!.acquire(5 * 1000L)
        } catch (e: Exception) {
        }
    }
}