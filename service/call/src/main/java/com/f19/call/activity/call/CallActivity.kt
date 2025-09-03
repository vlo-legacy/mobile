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
import android.telecom.Call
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
import com.f19.call.activity.call.state.CallState
import kotlinx.coroutines.delay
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
import kotlinx.coroutines.launch


@AndroidEntryPoint
class CallActivity : ComponentActivity() {
    companion object {
        private const val ACTION_ACCEPT_CALL = "ACTION_ACCEPT_CALL"
        private const val ACTION_DECLINE_CALL = "ACTION_DECLINE_CALL"
        private const val ACTION_TOGGLE_MUTE = "ACTION_TOGGLE_MUTE"
        private const val ACTION_TOGGLE_SPEAKER = "ACTION_TOGGLE_SPEAKER"
        private const val ACTION_END_CALL = "ACTION_END_CALL"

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
            Log.d("CallActivity", "PiP action received: ${intent?.action}")
            when (intent?.action) {
                ACTION_ACCEPT_CALL -> {
                    Log.d("CallActivity", "Accept call from PiP")
                    callViewModel.acceptCall()
                }
                ACTION_DECLINE_CALL -> {
                    Log.d("CallActivity", "Decline call from PiP")
                    callViewModel.declineCall()
                }
                ACTION_TOGGLE_MUTE -> {
                    Log.d("CallActivity", "Toggle mute from PiP")
                    callViewModel.toggleMute()
                }
                ACTION_TOGGLE_SPEAKER -> {
                    Log.d("CallActivity", "Toggle speaker from PiP")
                    callViewModel.toggleSpeaker()
                }
                ACTION_END_CALL -> {
                    Log.d("CallActivity", "End call from PiP")
                    callViewModel.endCall()
                    // Thoát khỏi PiP mode sau khi kết thúc cuộc gọi
                    lifecycleScope.launch {
                        delay(500) // Đợi một chút để cuộc gọi kết thúc
                        exitPiPSafely()
                    }
                }
                else -> {
                    Log.w("CallActivity", "Unknown PiP action: ${intent?.action}")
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
        
        // Lắng nghe event yêu cầu vào PiP mode
        lifecycleScope.launchWhenStarted {
            callViewModel.eventEnterPiP.collect {
                Log.d("CallActivity", "Received request to enter PiP mode")
                // Tự động vào PiP mode
                enterPictureInPictureMode()
            }
        }
        
        // Theo dõi thay đổi trạng thái cuộc gọi để cập nhật PiP actions
        lifecycleScope.launchWhenStarted {
            callViewModel.state.collect { state ->
                // Cập nhật PiP actions khi trạng thái thay đổi
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && isInPictureInPictureMode) {
                    updatePipActions()
                }
                
                // Thoát khỏi PiP mode khi cuộc gọi kết thúc
                exitPiPIfNeeded()
            }
        }

        // Đăng ký receiver cho PiP actions
        val filter = IntentFilter().apply {
            addAction(ACTION_ACCEPT_CALL)
            addAction(ACTION_DECLINE_CALL)
            addAction(ACTION_TOGGLE_MUTE)
            addAction(ACTION_TOGGLE_SPEAKER)
            addAction(ACTION_END_CALL)
        }

        // Sử dụng ContextCompat để tương thích với tất cả Android versions
        ContextCompat.registerReceiver(
            this,
            pipActionsReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onResume() {
        super.onResume()
        callViewModel.updateState()
        
        // Kiểm tra xem có cần thoát PiP mode không
        exitPiPIfNeeded()
        
        // Cập nhật PiP actions nếu đang ở PiP mode
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && isInPictureInPictureMode) {
            updatePipActions()
        }
    }
    
    override fun onPause() {
        super.onPause()
        
        // Tự động vào PiP mode khi activity bị pause (user điều hướng sang màn hình khác)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && 
            !isInPictureInPictureMode && 
            callViewModel.state.value.callState != CallState.DISCONNECTED) {
            Log.d("CallActivity", "Activity paused, entering PiP mode automatically")
            enterPictureInPictureMode()
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        // Chỉ vào PiP mode nếu cuộc gọi vẫn đang hoạt động
        if (callViewModel.state.value.callState != CallState.DISCONNECTED) {
            enterPictureInPictureMode()
        } else {
            Log.d("CallActivity", "Call already ended, not entering PiP mode")
        }
    }

    override fun enterPictureInPictureMode() {
        // Kiểm tra xem cuộc gọi có còn hoạt động không
        if (callViewModel.state.value.callState == CallState.DISCONNECTED) {
            Log.d("CallActivity", "Call already ended, not entering PiP mode")
            return
        }
        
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
        val state = callViewModel.state.value.callState
        val contactName = callViewModel.getContactName()
        
        // Thêm thông tin trạng thái cuộc gọi
        Log.d("CallActivity", "Creating PiP actions for state: $state, contact: $contactName")

        fun pi(action: String, reqCode: Int): PendingIntent =
            PendingIntent.getBroadcast(
                this,
                reqCode,
                Intent(action).apply { `package` = packageName },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

        fun ra(iconRes: Int, title: String, contentDesc: String, intent: PendingIntent): RemoteAction =
            RemoteAction(
                Icon.createWithResource(this, iconRes),
                title,
                contentDesc,
                intent
            )

        when (state) {

            // Có cuộc gọi đến -> Cho phép nhận hoặc từ chối
            CallState.RINGING -> {
                actions += ra(
                    com.f19.resource.R.drawable.ic_accept_call_button,
                    "Accept",
                    "Accept incoming call",
                    pi(ACTION_ACCEPT_CALL, 100)
                )
                actions += ra(
                    com.f19.resource.R.drawable.ic_call_cancel_small,
                    "Decline",
                    "Decline incoming call",
                    pi(ACTION_DECLINE_CALL, 101)
                )
            }

            // Đang kết nối/quay số -> Chỉ nên có End/Cancel
            CallState.CONNECTING -> {
                actions += ra(
                    com.f19.resource.R.drawable.ic_call_cancel_small,
                    "End",
                    "End connecting call",
                    pi(ACTION_DECLINE_CALL, 101)
                )
            }

            // Đang đàm thoại -> Mute, Speaker, End
            CallState.ACTIVE -> {
                // Mute button với icon thay đổi theo trạng thái
                val muteIcon = if (callViewModel.state.value.isMicrophoneOff) {
                    com.f19.resource.R.drawable.ic_mic_off
                } else {
                    com.f19.resource.R.drawable.ic_mic_on
                }
                actions += ra(
                    muteIcon,
                    if (callViewModel.state.value.isMicrophoneOff) "Unmute" else "Mute",
                    if (callViewModel.state.value.isMicrophoneOff) "Turn on microphone" else "Turn off microphone",
                    pi(ACTION_TOGGLE_MUTE, 300)
                )
                
                // Speaker button với icon thay đổi theo trạng thái
                actions += ra(
                    com.f19.resource.R.drawable.ic_call_cancel_small,
                    "End",
                    "End call",
                    pi(ACTION_END_CALL, 301)
                )
                val speakerIcon = if (callViewModel.state.value.isSpeakerOn) {
                    com.f19.resource.R.drawable.ic_volume_up_vector
                } else {
                    com.f19.resource.R.drawable.ic_volume_down_vector
                }
                actions += ra(
                    speakerIcon,
                    if (callViewModel.state.value.isSpeakerOn) "Speaker On" else "Speaker Off",
                    if (callViewModel.state.value.isSpeakerOn) "Turn off speaker" else "Turn on speaker",
                    pi( ACTION_TOGGLE_SPEAKER, 302)
                )
            }

            // Đã ngắt -> không cần action (tránh hiển thị nút thừa)
            CallState.DISCONNECTED -> {
                // No actions
            }
        }

        Log.d("CallActivity", "Created PiP actions (${actions.size}) for state=$state")
        return actions.take(3) // đảm bảo không vượt quá 3 actions
    }
    
    @SuppressLint("NewApi")
    private fun updatePipActions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && isInPictureInPictureMode) {
            try {
                val params = PictureInPictureParams.Builder()
                    .setAspectRatio(Rational(9, 16))
                    .setActions(createPipActions())
                    .build()
                setPictureInPictureParams(params)
                Log.d("CallActivity", "Updated PiP actions")
            } catch (e: Exception) {
                Log.e("CallActivity", "Failed to update PiP actions: ${e.message}")
            }
        }
    }
    
    /**
     * Kiểm tra xem có nên thoát khỏi PiP mode không
     */
    private fun shouldExitPiP(): Boolean {
        return callViewModel.state.value.callState == CallState.DISCONNECTED
    }
    
    /**
     * Thoát khỏi PiP mode nếu cần thiết
     */
    private fun exitPiPIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && isInPictureInPictureMode && shouldExitPiP()) {
            Log.d("CallActivity", "Exiting PiP mode due to call end")
            // Thoát khỏi PiP mode một cách an toàn
            exitPiPSafely()
        }
    }
    
    /**
     * Thoát khỏi PiP mode một cách an toàn
     */
    private fun exitPiPSafely() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && isInPictureInPictureMode) {
            try {
                // Thử move task to back trước
                moveTaskToBack(false)
                Log.d("CallActivity", "Moved task to back to exit PiP mode")
            } catch (e: Exception) {
                Log.e("CallActivity", "Failed to move task to back: ${e.message}")
                // Fallback: finish activity
                Log.d("CallActivity", "Falling back to finish activity")
                finish()
            }
        }
    }
    
    /**
     * Thoát khỏi PiP mode và quay lại app
     */
    private fun exitPiPAndReturnToApp() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && isInPictureInPictureMode) {
            try {
                // Thoát PiP mode và quay lại app
                moveTaskToBack(false)
                Log.d("CallActivity", "Exited PiP mode and returned to app")
            } catch (e: Exception) {
                Log.e("CallActivity", "Failed to exit PiP mode: ${e.message}")
                // Fallback: finish activity
                finish()
            }
        }
    }

        override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: android.content.res.Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        Log.d("CallActivity", "PiP mode changed: $isInPictureInPictureMode")
        
        // Cập nhật PiP actions khi vào PiP mode
        if (isInPictureInPictureMode) {
            updatePipActions()
        }
        
        // Thoát khỏi PiP mode nếu cuộc gọi đã kết thúc
        if (isInPictureInPictureMode && callViewModel.state.value.callState == CallState.DISCONNECTED) {
            Log.d("CallActivity", "Call already ended, exiting PiP mode immediately")
            // Thoát khỏi PiP mode một cách an toàn
            exitPiPSafely()
            return
        }
        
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
        try {
            unregisterReceiver(pipActionsReceiver)
        } catch (e: Exception) {
            Log.e("CallActivity", "Failed to unregister receiver: ${e.message}")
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
