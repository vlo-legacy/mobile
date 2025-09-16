package com.f19.call.handler

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Resources
import android.graphics.PixelFormat
import android.os.Build
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.WindowManager
import android.widget.TextView
import android.widget.ImageView
import android.animation.ValueAnimator
import com.f19.call.extensions.getContactInfo
import com.f19.call.helpers.TTSHelper
import com.f19.designsystem.R
import kotlinx.coroutines.runBlocking
import com.f19.model.BlockContact
import androidx.core.net.toUri
import com.f19.call.extensions.userSettingVlo
import com.f19.call.helpers.getCallTypeString
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import android.telephony.TelephonyManager
import android.telephony.PhoneStateListener
import android.os.Handler
import android.os.Looper

class IncomingCallAlert {

    companion object {
        private const val WINDOW_WIDTH_RATIO = 1f
        private const val SIDE_PADDING_DP = 10
        private const val CLOSE_THRESHOLD_RATIO = 0.3f // Giảm từ 0.5f xuống 0.3f để dễ đóng hơn

        private var windowManager: WindowManager? = null

        @SuppressLint("StaticFieldLeak")
        private var windowLayout: ViewGroup? = null
        
        // Thêm method static để đóng dialog từ bên ngoài
        fun closeCurrentDialog() {
            if (windowLayout != null) {
                windowManager?.removeView(windowLayout)
                windowManager = null
                windowLayout = null
            }
        }
    }
    
    private var ttsHelper: TTSHelper? = null
    private var telephonyManager: TelephonyManager? = null
    private var phoneStateListener: PhoneStateListener? = null
    private var context: Context? = null
    private var initialCallState: Int = TelephonyManager.CALL_STATE_IDLE
    private var isMonitoring = false

    private var params = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        windowType,
        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
        PixelFormat.TRANSLUCENT,
    ).apply {
        gravity = Gravity.CENTER
        format = 1
    }

    private var x = 0f
    private var y = 0f
    private var initialX = 0

    private val windowType: Int
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

    private val WindowManager.windowWidth: Int
        get() {
            val pxPadding = dpToPx(SIDE_PADDING_DP)
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val windowMetrics = currentWindowMetrics
                val insets = windowMetrics.windowInsets.getInsetsIgnoringVisibility(WindowInsets.Type.systemBars())
                ((WINDOW_WIDTH_RATIO * (windowMetrics.bounds.width() - insets.left - insets.right))).toInt() - pxPadding * 2
            } else {
                val dm = DisplayMetrics().apply {
                    defaultDisplay?.getMetrics(this)
                }
                ((WINDOW_WIDTH_RATIO * dm.widthPixels)).toInt() - pxPadding * 2
            }
        }

    fun showWindow(context: Context, phone: String, isSpamCall: Boolean, blockContact: BlockContact?, simSlot:String?) {
        // Khởi tạo TTS
//        if (ttsHelper == null) {
//            ttsHelper = TTSHelper(context)
//        }
        if (windowLayout == null) {
            windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            windowManager?.let { wm ->
                windowLayout = View.inflate(context, R.layout.incoming_call_card, null) as ViewGroup?
                windowLayout?.setPadding(
                    dpToPx(SIDE_PADDING_DP),
                    0,
                    dpToPx(SIDE_PADDING_DP),
                    0
                )

                val layoutParams = WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    windowType,
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                    PixelFormat.TRANSLUCENT
                ).apply {
                    gravity = Gravity.CENTER
                    format = 1
                    width = wm.windowWidth
                }
                params = layoutParams

                val numberTextView = windowLayout!!.findViewById<TextView>(R.id.number)
                numberTextView.text = phone

                // Kiểm tra và hiển thị thông tin từ danh bạ
                val contactInfo = context.getContactInfo(phone)
                val avatarContainer = windowLayout!!.findViewById<View>(R.id.avatar)
                val avatarPhoto = avatarContainer.findViewById<ImageView>(R.id.avatar_photo)
                val avatarText = avatarContainer.findViewById<TextView>(R.id.avatar_text)
                val avatarBackground = avatarContainer.findViewById<ImageView>(R.id.avatar_background)
                windowLayout?.findViewById<View>(R.id.vloAcc)?.apply {
                    visibility = if (!blockContact?.userId.isNullOrBlank()) View.VISIBLE else View.GONE
                }
                if (contactInfo != null) {
                    // Hiển thị tên từ danh bạ
                    val nameTextView = windowLayout!!.findViewById<TextView>(R.id.textVlo)
                    nameTextView.text = contactInfo.name
                    nameTextView.visibility = View.VISIBLE
                    
                    // Hiển thị label "Liên hệ" thay vì spam type
                    val typeLabel = windowLayout!!.findViewById<TextView>(R.id.typeLabel)
                    typeLabel.text = "LIÊN HỆ"
                    typeLabel.visibility = View.VISIBLE
                    
                    // Set background màu xanh cho liên hệ trong danh bạ
                    typeLabel.setBackgroundResource(R.drawable.bg_label_contact)
                    
                    // Ẩn số điện thoại nếu đã hiển thị tên
                    numberTextView.visibility = View.VISIBLE
                    
                    // Hiển thị ảnh đại diện hoặc chữ cái đầu tiên
                    if (contactInfo.photoUri != null) {
                        // Hiển thị ảnh từ photoUri
                        try {
                            val photoUri = contactInfo.photoUri.toUri()
                            avatarPhoto.setImageURI(photoUri)
                            avatarPhoto.visibility = View.VISIBLE
                            avatarText.visibility = View.GONE
                        } catch (e: Exception) {
                            // Nếu lỗi load ảnh, hiển thị chữ cái đầu tiên
                            showInitialLetter(avatarText, contactInfo.name)
                        }
                    } else {
                        // Hiển thị chữ cái đầu tiên của tên
                        showInitialLetter(avatarText, contactInfo.name)
                    }
                    val sim = windowLayout!!.findViewById<TextView>(R.id.simLabel)
                    sim.text=if(simSlot=="0"){"1"}else {"2"}
                    typeLabel.visibility = View.VISIBLE
                } else if(blockContact!=null){
                    // Hiển thị thông tin blockContact nếu có
                    blockContact.let { contact ->
                        // Hiển thị tên nếu có
                        contact.name?.let { name ->
                            val nameTextView = windowLayout!!.findViewById<TextView>(R.id.textVlo)
                            nameTextView.text = name
                        }
                        showInitialLetter(avatarText, contact.name?:contact.phone)
                        // Hiển thị spam type với logic mới
                        val typeLabel = windowLayout!!.findViewById<TextView>(R.id.typeLabel)
                        val spamTypeText = getCallTypeString(contact.spamType)
                        typeLabel.text = spamTypeText.uppercase()
                        typeLabel.visibility = View.VISIBLE

                        // Set background color dựa trên isSpamCall
                        if (isSpamCall) {
                            typeLabel.setBackgroundResource(R.drawable.bg_label_spam_red)
                        } else {
                            typeLabel.setBackgroundResource(R.drawable.bg_label_spam)
                        }
                        val sim = windowLayout!!.findViewById<TextView>(R.id.simLabel)
                        sim.text=if(simSlot=="0"){"1"}else {"2"}
                        typeLabel.visibility = View.VISIBLE
                    }
                } else {
                    // Nếu không có trong danh bạ, hiển thị spam type như cũ
                    val typeLabel = windowLayout!!.findViewById<TextView>(R.id.typeLabel)
                    val spamTypeText = "UNKNOWN"
                    typeLabel.text = spamTypeText.uppercase()
                    typeLabel.visibility = View.VISIBLE

                    // Set background color dựa trên isSpamCall
                    if (isSpamCall) {
                        typeLabel.setBackgroundResource(R.drawable.bg_label_spam_red)
                    } else {
                        typeLabel.setBackgroundResource(R.drawable.bg_label_spam)
                    }
                    
                    // Hiển thị ảnh mặc định cho số không có trong danh bạ
//                    avatarBackground.setImageResource(R.drawable.ic_avatar)
//                    avatarPhoto.visibility = View.GONE
//                    avatarText.visibility = View.GONE
                    showInitialLetter(avatarText, phone)
                    val sim = windowLayout!!.findViewById<TextView>(R.id.simLabel)
                    sim.text=if(simSlot=="0"){"1"}else {"2"}
                    typeLabel.visibility = View.VISIBLE
                }
                
                // Đọc tên người gọi bằng TTS (chỉ khi KHÔNG phải spam call)
//                if (!isSpamCall) {
//                    val upsertUserSetting=context.userSettingVlo.getUserSetting()
//                    // Kiểm tra setting có cho phép đọc tên người gọi không
//                    val isCallAnnouncementEnabled = runBlocking { upsertUserSetting.first()?.voiceIncomingCall ?: true }
//                    // Chỉ tiếp tục TTS nếu setting cho phép
//                    if (isCallAnnouncementEnabled) {
//                        // Lấy tên thực tế hiển thị trên màn hình (ưu tiên theo thứ tự hiển thị)
//                        val displayedName = when {
//                            // Nếu có blockContact với tên (ưu tiên cao nhất - từ API)
//                            blockContact?.name != null && blockContact.name != phone -> {
//                                android.util.Log.d("TTS", "Using blockContact name: ${blockContact.name}")
//                                blockContact.name
//                            }
//                            // Nếu có contactInfo (liên hệ trong danh bạ)
//                            contactInfo != null -> {
//                                android.util.Log.d("TTS", "Using contactInfo name: ${contactInfo.name}")
//                                contactInfo.name
//                            }
//                            // Fallback về số điện thoại
//                            else -> {
//                                android.util.Log.d("TTS", "No name found, using phone number")
//                                null
//                            }
//                        }
//
//                        android.util.Log.d("TTS", "Final displayed name: $displayedName")
//
//                        // Delay nhỏ để đảm bảo TTS sẵn sàng
//                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
//                            // Kiểm tra tên thực tế hiển thị trên UI
//                            val actualDisplayedName = windowLayout!!.findViewById<TextView>(R.id.textVlo).text.toString()
//                            android.util.Log.d("TTS", "Actual UI displayed name: $actualDisplayedName")
//
//                            // Chỉ đọc TTS khi có tên thực sự (không phải số điện thoại hoặc "VLO")
//                            val isRealName = actualDisplayedName.isNotEmpty() &&
//                                           actualDisplayedName != phone &&
//                                           actualDisplayedName != "VLO" &&
//                                           !actualDisplayedName.matches(Regex("^[0-9+\\-\\s()]+$"))
//
//                            if (isRealName) {
//                                // Có tên thực sự hiển thị trên UI (không phải số, không phải "VLO")
//                                ttsHelper?.speakCallerName(actualDisplayedName, phone)
//                            }
//                        }, 500) // Delay 500ms
//                    }
//                }

                // Setup close button
                val closeButton = windowLayout!!.findViewById<ImageView>(R.id.btnClose)
                closeButton.setOnClickListener {
                    closeWindow()
                }
                
                // Add ripple effect for close button
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    val rippleDrawable = android.graphics.drawable.RippleDrawable(
                        android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#20000000")),
                        null,
                        null
                    )
                    closeButton.background = rippleDrawable
                }

                wm.addView(windowLayout, layoutParams)
                setOnTouchListener()
                
                // Bắt đầu theo dõi trạng thái cuộc gọi để tự động đóng dialog
                startCallStateMonitoring(context)
            }
        }
    }
    
    /**
     * Bắt đầu theo dõi trạng thái cuộc gọi để tự động đóng dialog
     */
    private fun startCallStateMonitoring(context: Context) {
        try {
            this.context = context
            telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            
            // Lấy trạng thái cuộc gọi hiện tại để làm baseline
            initialCallState = telephonyManager?.callState ?: TelephonyManager.CALL_STATE_IDLE
            android.util.Log.d("IncomingCallAlert", "Initial call state: $initialCallState")
            
            phoneStateListener = object : PhoneStateListener() {
                override fun onCallStateChanged(state: Int, phoneNumber: String?) {
                    android.util.Log.d("IncomingCallAlert", "Call state changed: $initialCallState -> $state")
                    
                    // Bỏ qua callback đầu tiên nếu trùng với trạng thái ban đầu
                    if (!isMonitoring) {
                        if (state == initialCallState) {
                            android.util.Log.d("IncomingCallAlert", "Skipping initial callback with same state")
                            isMonitoring = true
                            return
                        }
                        isMonitoring = true
                    }
                    
                    when (state) {
                        TelephonyManager.CALL_STATE_OFFHOOK -> {
                            // Cuộc gọi đang diễn ra (đã nhấc máy)
                            if (initialCallState != TelephonyManager.CALL_STATE_OFFHOOK) {
                                android.util.Log.d("IncomingCallAlert", "Call answered - closing dialog")
                                Handler(Looper.getMainLooper()).post {
                                    closeWindow()
                                }
                            }
                        }
                        TelephonyManager.CALL_STATE_IDLE -> {
                            // Cuộc gọi kết thúc hoặc bị từ chối
                            if (initialCallState != TelephonyManager.CALL_STATE_IDLE) {
                                android.util.Log.d("IncomingCallAlert", "Call ended/rejected - closing dialog")
                                Handler(Looper.getMainLooper()).post {
                                    closeWindow()
                                }
                            }
                        }
                        TelephonyManager.CALL_STATE_RINGING -> {
                            // Cuộc gọi đang đổ chuông - giữ dialog
                            android.util.Log.d("IncomingCallAlert", "Call ringing - keeping dialog")
                        }
                    }
                }
            }
            
            @Suppress("DEPRECATION")
            telephonyManager?.listen(phoneStateListener, PhoneStateListener.LISTEN_CALL_STATE)
            android.util.Log.d("IncomingCallAlert", "Call state monitoring started")
            
        } catch (e: Exception) {
            android.util.Log.e("IncomingCallAlert", "Error starting call state monitoring", e)
        }
    }

    fun closeWindow() {
        if (windowLayout != null) {
            // Dừng TTS trước khi đóng window
            ttsHelper?.stop()
            
            // Dừng theo dõi trạng thái cuộc gọi
            stopCallStateMonitoring()
            
            windowManager?.removeView(windowLayout)
            windowManager = null
            windowLayout = null
        }
    }
    
    /**
     * Dừng theo dõi trạng thái cuộc gọi
     */
    private fun stopCallStateMonitoring() {
        try {
            phoneStateListener?.let { listener ->
                @Suppress("DEPRECATION")
                telephonyManager?.listen(listener, PhoneStateListener.LISTEN_NONE)
            }
            phoneStateListener = null
            telephonyManager = null
            context = null
            initialCallState = TelephonyManager.CALL_STATE_IDLE
            isMonitoring = false
            android.util.Log.d("IncomingCallAlert", "Call state monitoring stopped")
        } catch (e: Exception) {
            android.util.Log.e("IncomingCallAlert", "Error stopping call state monitoring", e)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setOnTouchListener() {
        windowLayout?.setOnTouchListener { view: View, event: MotionEvent ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    x = event.rawX
                    y = event.rawY
                    initialX = params?.x ?: 0
                }
                MotionEvent.ACTION_MOVE -> {
                    // Cho phép kéo ngang từ cả 2 hướng
                    val deltaX = event.rawX - x
                    val newX = initialX + deltaX.toInt()
                    
                    // Giới hạn không cho kéo quá xa
                    val maxDragDistance = (windowManager?.windowWidth ?: 0) / 2
                    val clampedX = newX.coerceIn(-maxDragDistance, maxDragDistance)
                    
                    params?.x = clampedX
                    windowManager?.updateViewLayout(windowLayout, params)
                    
                    // Thêm hiệu ứng opacity dựa trên khoảng cách kéo
                    val progress = kotlin.math.abs(clampedX).toFloat() / maxDragDistance
                    windowLayout?.alpha = 1f - (progress * 0.5f) // Tăng hiệu ứng opacity lên 50%
                }
                MotionEvent.ACTION_UP -> {
                    if (shouldCloseWindow()) {
                        closeWindow()
                    } else {
                        // Reset về vị trí ban đầu với animation
                        resetToOriginalPosition()
                    }
                }
                else -> Unit
            }
            true // Consume touch events
        }
    }

    /**
     * Hiển thị chữ cái đầu tiên của tên trong avatar - phiên bản đơn giản với TextView
     */
    private fun showInitialLetter(textView: TextView, name: String) {
        if (name.isNotEmpty()) {
            val initial = name.trim().first().uppercase()
            textView.text = initial
            textView.visibility = View.VISIBLE
        } else {
            textView.visibility = View.GONE
        }
    }

    private fun updateWindowLayoutParams(event: MotionEvent) {
        params.x -= (x - event.rawX).toInt()
        params.y -= (y - event.rawY).toInt()
        windowManager?.updateViewLayout(windowLayout, params)
        x = event.rawX
        y = event.rawY
    }

    private fun shouldCloseWindow(): Boolean {
        params?.let {
            val wmWidth = windowManager?.windowWidth ?: return false
            val absX = kotlin.math.abs(it.x)
            return absX > wmWidth * CLOSE_THRESHOLD_RATIO
        }
        return false
    }

    private fun resetToOriginalPosition() {
        params?.let { layoutParams ->
            // Animation reset về vị trí ban đầu với hiệu ứng mượt mà hơn
            val animator = ValueAnimator.ofInt(layoutParams.x, 0)
            animator.duration = 250 // Giảm thời gian animation
            animator.addUpdateListener { animation ->
                layoutParams.x = animation.animatedValue as Int
                windowManager?.updateViewLayout(windowLayout, layoutParams)
                
                // Reset opacity về 1.0 với hiệu ứng mượt mà
                val progress = kotlin.math.abs(layoutParams.x).toFloat() / ((windowManager?.windowWidth ?: 0) / 2)
                windowLayout?.alpha = 1f - (progress * 0.5f)
            }
            animator.start()
        }
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * Resources.getSystem().displayMetrics.density).toInt()
    }
    
    /**
     * Cleanup TTS resources
     */
    fun cleanupTTS() {
        ttsHelper?.shutdown()
        ttsHelper = null
    }
}