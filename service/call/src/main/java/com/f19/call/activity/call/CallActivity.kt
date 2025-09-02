package com.f19.call.activity.call

import android.annotation.SuppressLint
import android.app.KeyguardManager
import android.app.PendingIntent
import android.app.PictureInPictureParams
import android.app.RemoteAction
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.util.Log
import android.util.Rational
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.core.content.ContextCompat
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
        private const val ACTION_ACCEPT_CALL = "ACTION_ACCEPT_CALL"
        private const val ACTION_DECLINE_CALL = "ACTION_DECLINE_CALL"
        
        fun getStartIntent(context: Context): Intent {
            val openAppIntent = Intent(context, CallActivity::class.java)
            openAppIntent.flags = Intent.FLAG_ACTIVITY_BROUGHT_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            return openAppIntent
        }
    }

    private var proximityWakeLock: PowerManager.WakeLock? = null
    private var screenOnWakeLock: PowerManager.WakeLock? = null

    private val callViewModel: CallViewModel by viewModels()
    
    private val pipActionsReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                ACTION_ACCEPT_CALL -> {
                    Log.d("CallActivity", "Accept call from PiP")
                    callViewModel.acceptCall()
                }
                ACTION_DECLINE_CALL -> {
                    Log.d("CallActivity", "Decline call from PiP")
                    callViewModel.declineCall()
                }
            }
        }
    }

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
        
        // Đăng ký receiver cho PiP actions
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val filter = IntentFilter().apply {
                addAction(ACTION_ACCEPT_CALL)
                addAction(ACTION_DECLINE_CALL)
            }
            
            // Sử dụng ContextCompat để tương thích với tất cả Android versions
            ContextCompat.registerReceiver(
                this, 
                pipActionsReceiver, 
                filter, 
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }
    }

    override fun onResume() {
        super.onResume()
        callViewModel.updateState()
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        // Vào PiP mode khi user rời khỏi app (nhấn home)
        enterPictureInPictureMode()
    }

    override fun enterPictureInPictureMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)) {
                try {
                    val params = PictureInPictureParams.Builder()
                        .setAspectRatio(Rational(9, 16)) // Hình dọc thay vì ngang
                        .setActions(createPipActions()) // Thêm action buttons
                        .build()
                    enterPictureInPictureMode(params)
                    Log.d("CallActivity", "Entered PiP mode with actions")
                } catch (e: Exception) {
                    Log.e("CallActivity", "Failed to enter PiP mode: ${e.message}")
                    // Fallback to overlay service
                    // CallOverlayService.show(this, callViewModel.getContactName())
                }
            }
        }
    }
    
    @SuppressLint("NewApi")
    private fun createPipActions(): List<RemoteAction> {
        val actions = mutableListOf<RemoteAction>()
        
        // Accept call action
        val acceptIntent = PendingIntent.getBroadcast(
            this, 
            0, 
            Intent(ACTION_ACCEPT_CALL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val acceptAction = RemoteAction(
            Icon.createWithResource(this, com.f19.resource.R.drawable.ic_accept_call_button),
            "Accept",
            "Accept call",
            acceptIntent
        )
        actions.add(acceptAction)
        
        // Decline call action
        val declineIntent = PendingIntent.getBroadcast(
            this, 
            1, 
            Intent(ACTION_DECLINE_CALL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val declineAction = RemoteAction(
            Icon.createWithResource(this, com.f19.resource.R.drawable.ic_reject_call_button),
            "Decline",
            "Decline call",
            declineIntent
        )
        actions.add(declineAction)
        
        return actions
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: android.content.res.Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        Log.d("CallActivity", "PiP mode changed: $isInPictureInPictureMode")
        
        // Có thể thông báo cho CallScreen để thay đổi UI
        callViewModel.setInPictureInPictureMode(isInPictureInPictureMode)
    }

    override fun onDestroy() {
        super.onDestroy()
        CallManager.removeListener(callViewModel.callCallback)
        disableProximitySensor()

        if (screenOnWakeLock?.isHeld == true) {
            screenOnWakeLock!!.release()
        }
        
        // Unregister receiver
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                unregisterReceiver(pipActionsReceiver)
            } catch (e: Exception) {
                Log.e("CallActivity", "Failed to unregister receiver: ${e.message}")
            }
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
