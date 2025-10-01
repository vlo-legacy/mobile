package com.f19.call.activity.call

import android.annotation.SuppressLint
import android.app.KeyguardManager
import android.app.PendingIntent
import android.app.PictureInPictureParams
import android.app.RemoteAction
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.media.AudioManager
import android.net.Uri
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
import com.f19.call.activity.call.state.CallState
import kotlinx.coroutines.delay
import com.f19.call.activity.call.view.CallScreen
import com.f19.call.activity.call.viewmodel.CallViewModel
import com.f19.call.extensions.audioManager
import com.f19.call.model.AudioRoute
import com.f19.call.extensions.config
import com.f19.call.helpers.CallManager
import com.f19.call.helpers.NoCall
import com.f19.call.helpers.isOreoMr1Plus
import com.f19.call.helpers.isOreoPlus
import com.f19.common.constants.Destination
import com.f19.designsystem.theme.TrueCallerAppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.util.Locale
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.f19.call.extensions.baseConfig
import javax.inject.Inject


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
            openAppIntent.flags =
                Intent.FLAG_ACTIVITY_BROUGHT_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            return openAppIntent
        }
    }

    private var proximityWakeLock: PowerManager.WakeLock? = null
    private var screenOnWakeLock: PowerManager.WakeLock? = null

    private val callViewModel: CallViewModel by viewModels()

    private var pendingOpenProfileNumber: String? = null
    private var pendingOpenProfileContactId: String? = null
    private var pendingOpenHome: Boolean = false

    override fun attachBaseContext(newBase: Context) {
        val lang = newBase.baseConfig.userSetLanguage
        val config = Configuration(newBase.resources.configuration)
        config.setLocale(Locale(lang))
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

//    private fun updateLocaleForCallActivity(context: Context): Context {
//        return try {
//            // Lấy ngôn ngữ từ SharedPreferences để tránh DataStore conflict
//            val sharedPrefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
//            val language = sharedPrefs.getString("language", "en") ?: "vi"
//
//            Log.d("CallActivitylanguage", "Got language from SharedPreferences: '$language'")
//
//            val locale = Locale(language)
//
//            // Sử dụng AppCompatDelegate để set locale cho toàn bộ app
//            val localeList = LocaleListCompat.forLanguageTags(locale.toLanguageTag())
//            AppCompatDelegate.setApplicationLocales(localeList)
//            Log.d("CallActivitylanguage", "Set application locales: $localeList")
//
//            // Cũng set locale cho context riêng của CallActivity
//            val configuration = Configuration(context.resources.configuration)
//            configuration.setLocale(locale)
//
//            Log.d("CallActivitylanguage", "Setting locale for CallActivity task: $language, locale: $locale")
//            val newContext = context.createConfigurationContext(configuration)
//            Log.d("CallActivitylanguage", "New context locale: ${newContext.resources.configuration.locales}")
//            newContext
//        } catch (e: Exception) {
//            Log.e("CallActivitylanguage", "Failed to update locale for CallActivity", e)
//            // Fallback về context gốc nếu có lỗi
//            context
//        }
//    }

    fun openProfileAfterPiP(phoneNumber: String,contactId: String) {
        // Lưu pending, vào PiP trước
        pendingOpenProfileNumber = phoneNumber
        pendingOpenProfileContactId=contactId
        if (isInPictureInPictureMode) {
            startViewProfile(phoneNumber,contactId)
            pendingOpenProfileNumber = null
            pendingOpenProfileContactId=null
        } else {
            enterPictureInPictureMode() // KHÔNG start activity tại đây
        }
    }

    fun openHomeAfterPiP() {
        // Lưu pending, vào PiP trước
        pendingOpenHome = true
        if (isInPictureInPictureMode) {
            startHomeContainer()
            pendingOpenHome = false
        } else {
            enterPictureInPictureMode() // KHÔNG start activity tại đây
        }
    }

    private fun startViewProfile(phoneNumber: String,contactId: String) {
        // Sử dụng NEW_TASK để ViewProfileActivity chạy trong task chính của app
        val intent = Intent().apply {
            component = ComponentName(packageName, "com.f19.view_profile.ui.view.ViewProfileActivity")
            putExtra("phone_number", phoneNumber)
            putExtra("contact_id", contactId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        startActivity(intent)
    }

    private fun startHomeContainer() {
        // Sử dụng cách khác để tránh màn trắng và PiP phóng to
        val intent = Intent().apply {
            component = ComponentName(packageName, "com.f19.truecaller.MainActivity")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(intent)
    }

    private val pipActionsReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            Log.d("CallActivityLog", "PiP action received: ${intent?.action}")
            when (intent?.action) {
                ACTION_ACCEPT_CALL -> {
                    Log.d("CallActivityLog", "Accept call from PiP")
                    callViewModel.acceptCall()
                }

                ACTION_DECLINE_CALL -> {
                    Log.d("CallActivityLog", "Decline call from PiP")
                    callViewModel.declineCall()
                }

                ACTION_TOGGLE_MUTE -> {
                    Log.d("CallActivityLog", "Toggle mute from PiP")
                    callViewModel.toggleMute()
                }

                ACTION_TOGGLE_SPEAKER -> {
                    Log.d("CallActivityLog", "Toggle speaker from PiP")
                    callViewModel.toggleSpeaker()
                }

                ACTION_END_CALL -> {
                    Log.d("CallActivityLog", "End call from PiP")
                    callViewModel.endCall()
                    // Thoát khỏi PiP mode sau khi kết thúc cuộc gọi
                    lifecycleScope.launch {
                        delay(500) // Đợi một chút để cuộc gọi kết thúc
                        exitPiPSafely()
                    }
                }

                else -> {
                    Log.w("CallActivityLog", "Unknown PiP action: ${intent?.action}")
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("PhoneSTATECHECK", "${CallManager.getPhoneState()}")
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
                Box(modifier = Modifier.fillMaxSize()) {
                    CallScreen(
                        viewModel = callViewModel,
                        onOpenProfile ={ phone,contactId -> openProfileAfterPiP(phone,contactId) },
                        onOpenHome = { openHomeAfterPiP() }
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
                Log.d("CallActivityLog", "Received PiP request from ViewModel")
                // Gọi PiP mode ngay lập tức khi nhận được request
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

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        Log.d("CallActivity", "Configuration changed, locale: ${newConfig.locales}")
    }

    override fun onResume() {
        super.onResume()
        callViewModel.updateState()

        Log.d(
            "CallActivityLog",
            "onResume - isInPiP: $isInPictureInPictureMode, callState: ${callViewModel.state.value.callState}"
        )

        // Kiểm tra xem có cần thoát PiP mode không (khi quay lại từ ViewProfile)
        exitPiPIfNeeded()

        // Cập nhật PiP actions nếu đang ở PiP mode
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && isInPictureInPictureMode) {
            updatePipActions()
        }
    }

    override fun onPause() {
        super.onPause()

        Log.d(
            "CallActivityLog",
            "onPause - isInPiP: $isInPictureInPictureMode, callState: ${callViewModel.state.value.callState}"
        )

        // Tự động vào PiP mode khi activity bị pause (user điều hướng sang màn hình khác)
        // Chỉ tự động vào PiP nếu chưa ở PiP mode và cuộc gọi vẫn đang hoạt động
        // Và chỉ khi không phải do user yêu cầu thủ công
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !isInPictureInPictureMode &&
            callViewModel.state.value.callState != CallState.DISCONNECTED
        ) {

            // Kiểm tra xem user đã yêu cầu PiP mode thủ công chưa
            if (!callViewModel.userRequestedPiP.value) {
                Log.d("CallActivityLog", "Activity paused, entering PiP mode automatically")
                enterPictureInPictureMode()
            } else {
                Log.d(
                    "CallActivityLog",
                    "Activity paused but user already requested PiP mode, skipping auto PiP"
                )
            }
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        // Chỉ vào PiP mode nếu cuộc gọi vẫn đang hoạt động
        // Và chỉ khi user chưa yêu cầu PiP mode thủ công
        if (callViewModel.state.value.callState != CallState.DISCONNECTED &&
            !callViewModel.userRequestedPiP.value
        ) {
            Log.d("CallActivityLog", "User leaving hint, entering PiP mode automatically")
            enterPictureInPictureMode()
        } else if (callViewModel.userRequestedPiP.value) {
            Log.d("CallActivityLog", "User leaving hint but PiP mode already requested manually")
        } else {
            Log.d("CallActivityLog", "Call already ended, not entering PiP mode")
        }
    }

    override fun enterPictureInPictureMode() {
        // Kiểm tra xem cuộc gọi có còn hoạt động không
//        if (callViewModel.state.value.callState == CallState.DISCONNECTED) {
//            Log.d("CallActivityLog", "Call already ended, not entering PiP mode")
//            return
//        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)) {
                try {
                    val params = PictureInPictureParams.Builder()
                        .setAspectRatio(Rational(9, 16)) // Hình dọc thay vì ngang
                        .setActions(createPipActions()) // Thêm action buttons
                        .build()
                    val success = enterPictureInPictureMode(params)
                    if (success) {
                        Log.d("CallActivityLog", "Successfully entered PiP mode for navigation")
                    } else {
                        Log.w("CallActivityLog", "Failed to enter PiP mode - system denied request")
                    }
                } catch (e: Exception) {
                    Log.e("CallActivityLog", "Failed to enter PiP mode: ${e.message}")
                    // Fallback to overlay service
                    // CallOverlayService.show(this, callViewModel.getContactName())
                }
            } else {
                Log.w("CallActivityLog", "PiP not supported on this device")
            }
        }
    }

    @SuppressLint("NewApi")
    private fun createPipActions(): List<RemoteAction> {
        val actions = mutableListOf<RemoteAction>()
        val state = callViewModel.state.value.callState
        val contactName = callViewModel.getContactName()

        // Thêm thông tin trạng thái cuộc gọi
        Log.d("CallActivityLog", "Creating PiP actions for state: $state, contact: $contactName")

        fun pi(action: String, reqCode: Int): PendingIntent =
            PendingIntent.getBroadcast(
                this,
                reqCode,
                Intent(action).apply { `package` = packageName },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

        fun ra(
            iconRes: Int,
            title: String,
            contentDesc: String,
            intent: PendingIntent
        ): RemoteAction =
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

            CallState.HOLDING -> {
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

                // Speaker button với icon theo currentAudioRoute
                val currentAudioRoute = CallManager.getCallAudioRoute()
                val speakerIcon = currentAudioRoute?.iconRes ?: com.f19.resource.R.drawable.ic_volume_down_vector
                val speakerTitle = when (currentAudioRoute) {
                    AudioRoute.SPEAKER -> "Speaker"
                    AudioRoute.BLUETOOTH -> "Bluetooth"
                    AudioRoute.WIRED_HEADSET -> "Headset"
                    AudioRoute.EARPIECE -> "Earpiece"
                    else -> "Audio"
                }
                actions += ra(
                    speakerIcon,
                    speakerTitle,
                    "Switch audio route",
                    pi(ACTION_TOGGLE_SPEAKER, 302)
                )
                
                // End call button
                actions += ra(
                    com.f19.resource.R.drawable.ic_call_cancel_small,
                    "End",
                    "End call",
                    pi(ACTION_END_CALL, 301)
                )
            }

            // Đã ngắt -> không cần action (tránh hiển thị nút thừa)
            CallState.DISCONNECTED -> {
                // No actions
            }
        }

        Log.d("CallActivityLog", "Created PiP actions (${actions.size}) for state=$state")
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
                Log.d("CallActivityLog", "Updated PiP actions")
            } catch (e: Exception) {
                Log.e("CallActivityLog", "Failed to update PiP actions: ${e.message}")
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
            Log.d("CallActivityLog", "Exiting PiP mode due to call end")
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
                Log.d("CallActivityLog", "Moved task to back to exit PiP mode")
            } catch (e: Exception) {
                Log.e("CallActivityLog", "Failed to move task to back: ${e.message}")
                // Fallback: finish activity
                Log.d("CallActivityLog", "Falling back to finish activity")
                finish()
            }
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: android.content.res.Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        Log.d("CallActivityLog", "PiP mode changed: $isInPictureInPictureMode")

        // Cập nhật PiP actions khi vào PiP mode
        if (isInPictureInPictureMode) {
//            callViewModel.isRequestingPiP = false // Reset flag khi PiP mode được kích hoạt thành công
            updatePipActions()
            // Không mở ViewProfileActivity ở đây, để CallActivity vẫn hiển thị trong PiP
            // ViewProfileActivity sẽ được mở từ CallScreen khi user click vào profile

            window.decorView.post {
                pendingOpenProfileNumber?.let { number ->
                    startViewProfile(number,pendingOpenProfileContactId?:"")
                    pendingOpenProfileNumber = null
                    pendingOpenProfileContactId=null
                }
                
                if (pendingOpenHome) {
                    startHomeContainer()
                    pendingOpenHome = false
                }
            }
        }

        // Thoát khỏi PiP mode nếu cuộc gọi đã kết thúc
        if (isInPictureInPictureMode && callViewModel.state.value.callState == CallState.DISCONNECTED) {
            Log.d("CallActivityLog", "Call already ended, exiting PiP mode immediately")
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
        Log.d("PhoneSTATECHECK", "da huy")
        // Unregister receiver
        try {
            unregisterReceiver(pipActionsReceiver)
        } catch (e: Exception) {
            Log.e("CallActivityLog", "Failed to unregister receiver: ${e.message}")
        }
    }

    private fun enableProximitySensor() {
        if (!config.disableProximitySensor && (proximityWakeLock == null || proximityWakeLock?.isHeld == false)) {
            val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
            proximityWakeLock = powerManager.newWakeLock(
                PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK,
                "com.f19.truecaller:proximity_wake_lock"
            )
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
            screenOnWakeLock = powerManager.newWakeLock(PowerManager.FULL_WAKE_LOCK, "org.fossify.phone:full_wake_lock")
            screenOnWakeLock!!.acquire(5 * 1000L)
        } catch (e: Exception) {
        }
    }
}
