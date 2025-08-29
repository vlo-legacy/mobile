package com.f19.call.activity.call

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
import androidx.lifecycle.lifecycleScope
import com.f19.call.activity.call.view.CallScreen
import com.f19.call.activity.call.viewmodel.CallViewModel
import com.f19.call.extensions.audioManager
import com.f19.call.extensions.config
import com.f19.call.helpers.CallManager
import com.f19.call.helpers.NoCall
import com.f19.call.helpers.isOreoMr1Plus
import com.f19.call.helpers.isOreoPlus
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

    private var proximityWakeLock: PowerManager.WakeLock? = null
    private var screenOnWakeLock: PowerManager.WakeLock? = null

    private val callViewModel: CallViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (CallManager.getPhoneState() == NoCall) {
            finish()
            return
        }

        callViewModel.onEnableProximity = { enableProximitySensor() }
        callViewModel.onDisableProximity = { disableProximitySensor() }

        audioManager.mode = AudioManager.MODE_IN_CALL

        // Đảm bảo full screen và hiển thị trên lock screen
        addLockScreenFlags()
        
        CallManager.addListener(callViewModel.callCallback)
        callViewModel.updateCallContactInfo(CallManager.getPrimaryCall())
        
        // Ẩn system UI để full screen
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        setContent {
            TrueCallerAppTheme {
                Box(modifier = Modifier.fillMaxSize()){
                    CallScreen(
                        viewModel = callViewModel
                    )
                }
            }
        }

        lifecycleScope.launchWhenStarted {
            callViewModel.eventFinishCall.collect {
                finish()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        callViewModel.updateState()
    }

    override fun onDestroy() {
        super.onDestroy()
        CallManager.removeListener(callViewModel.callCallback)
        disableProximitySensor()

        if (screenOnWakeLock?.isHeld == true) {
            screenOnWakeLock!!.release()
        }
    }

    private fun enableProximitySensor() {
        if (!config.disableProximitySensor && (proximityWakeLock == null || proximityWakeLock?.isHeld == false)) {
            val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
            proximityWakeLock = powerManager.newWakeLock(PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK, "org.fossify.phone:wake_lock")
            proximityWakeLock!!.acquire(60 * 60 * 1000L)
        }
    }

    private fun disableProximitySensor() {
        if (proximityWakeLock?.isHeld == true) {
            proximityWakeLock!!.release()
        }
    }

    @SuppressLint("NewApi")
    private fun addLockScreenFlags() {
        // Luôn hiển thị trên lock screen và bật màn hình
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

        // Dismiss keyguard nếu có thể
        if (isOreoPlus()) {
            try {
                (getSystemService(KEYGUARD_SERVICE) as KeyguardManager).requestDismissKeyguard(this, null)
            } catch (e: Exception) {
                // Ignore nếu không thể dismiss keyguard
            }
        } else {
            window.addFlags(WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD)
        }

        // Thêm flags để đảm bảo full screen
        window.addFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN
                    or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )

        // Bật màn hình và giữ sáng
        try {
            val powerManager = getSystemService(POWER_SERVICE) as PowerManager
            screenOnWakeLock = powerManager.newWakeLock(PowerManager.FULL_WAKE_LOCK, "org.f19.truecaller:full_wake_lock")
            screenOnWakeLock!!.acquire(5 * 1000L)
        } catch (e: Exception) {
            // Ignore nếu không thể acquire wake lock
        }
    }
}