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
import com.f19.l10n.R as L10nR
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
import com.bumptech.glide.Glide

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

    fun showWindow(context: Context, phone: String, isSpamCall: Boolean, blockContact: BlockContact?, simSlot:String?, callDirection: Int? = null) {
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

                val numberTextView = windowLayout!!.findViewById<TextView>(R.id.tvPhoneNumber)
                numberTextView.text = phone

                val avatarContainer = windowLayout!!.findViewById<View>(R.id.avatar)
                val avatarText = avatarContainer.findViewById<TextView>(R.id.avatar_text)
                windowLayout?.findViewById<View>(R.id.vloAcc)?.apply {
                    visibility = if (!blockContact?.userId.isNullOrBlank()) View.VISIBLE else View.GONE
                }
                if(blockContact!=null){
                    // Hiển thị thông tin blockContact nếu có
                    blockContact.let { contact ->
                        // Hiển thị tên nếu có
                        contact.name?.let { name ->
                            val nameTextView = windowLayout!!.findViewById<TextView>(R.id.tvCallerName)
                            nameTextView.text = name
                        }
                        showAvatar(avatarContainer, contact.name?:contact.phone,contact.avatar?:"")
                        val typeLabel = windowLayout!!.findViewById<TextView>(R.id.textViewSim)
                        typeLabel.text = contact.spamType.uppercase()
                        typeLabel.setCompoundDrawablesWithIntrinsicBounds(
                            R.drawable.warning_white,
                            0,
                            0,
                            0
                        )
                        typeLabel.visibility = View.VISIBLE

                    }
                } else {
                    // Nếu không có trong danh bạ, hiển thị spam type như cũ
                    val typeLabel = windowLayout!!.findViewById<TextView>(R.id.textViewSim)
                    val spamTypeText = context.getString(L10nR.string.incomingCallAlert_unknown)
                    typeLabel.text = spamTypeText.uppercase()
                    typeLabel.visibility = View.VISIBLE

                    showAvatar(avatarContainer, context.getString(L10nR.string.incomingCallAlert_exclamation), "")
                    val sim = windowLayout!!.findViewById<TextView>(R.id.textViewSim)
                    sim.text=if(simSlot=="0"){context.getString(L10nR.string.incomingCallAlert_sim1)}else {context.getString(L10nR.string.incomingCallAlert_sim2)}
                    typeLabel.visibility = View.VISIBLE
                }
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
                // Chỉ monitor call state cho cuộc gọi đến, không monitor cho cuộc gọi đi
                if (callDirection == null || callDirection == android.telecom.Call.Details.DIRECTION_INCOMING) {
                    startCallStateMonitoring(context, callDirection)
                } else {
                    android.util.Log.d("IncomingCallAlert", "Skipping call state monitoring for outgoing call")
                }
            }
        }
    }
    
    /**
     * Bắt đầu theo dõi trạng thái cuộc gọi để tự động đóng dialog
     */
    private fun startCallStateMonitoring(context: Context, callDirection: Int? = null) {
        try {
            this.context = context
            telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            
            // Lấy trạng thái cuộc gọi hiện tại để làm baseline
            initialCallState = telephonyManager?.callState ?: TelephonyManager.CALL_STATE_IDLE
            android.util.Log.d("IncomingCallAlert", "Initial call state: $initialCallState")
            
            phoneStateListener = object : PhoneStateListener() {
                override fun onCallStateChanged(state: Int, phoneNumber: String?) {
                    android.util.Log.d("IncomingCallAlert", "Call state changed: $initialCallState -> $state (Direction: $callDirection)")
                    
                    // Bỏ qua callback đầu tiên nếu trùng với trạng thái ban đầu
                    if (!isMonitoring) {
                        if (state == initialCallState) {
                            android.util.Log.d("IncomingCallAlert", "Skipping initial callback with same state")
                            isMonitoring = true
                            return
                        }
                        isMonitoring = true
                    }
                    
                    // Xử lý khác nhau cho cuộc gọi đi và cuộc gọi đến
                    if (callDirection == android.telecom.Call.Details.DIRECTION_OUTGOING) {
                        // Với cuộc gọi đi: chỉ đóng khi cuộc gọi kết thúc (IDLE)
                        when (state) {
                            TelephonyManager.CALL_STATE_IDLE -> {
                                if (initialCallState != TelephonyManager.CALL_STATE_IDLE) {
                                    android.util.Log.d("IncomingCallAlert", "Outgoing call ended - closing dialog")
                                    Handler(Looper.getMainLooper()).post {
                                        closeWindow()
                                    }
                                }
                            }
                            TelephonyManager.CALL_STATE_OFFHOOK -> {
                                android.util.Log.d("IncomingCallAlert", "Outgoing call connected - keeping dialog")
                            }
                            TelephonyManager.CALL_STATE_RINGING -> {
                                android.util.Log.d("IncomingCallAlert", "Outgoing call ringing - keeping dialog")
                            }
                        }
                    } else {
                        // Logic cũ cho cuộc gọi đến
                        when (state) {
                            TelephonyManager.CALL_STATE_OFFHOOK -> {
                                // Cuộc gọi đang diễn ra (đã nhấc máy)
                                if (initialCallState != TelephonyManager.CALL_STATE_OFFHOOK) {
                                    android.util.Log.d("IncomingCallAlert", "Incoming call answered - closing dialog")
                                    Handler(Looper.getMainLooper()).post {
                                        closeWindow()
                                    }
                                }
                            }
                            TelephonyManager.CALL_STATE_IDLE -> {
                                // Cuộc gọi kết thúc hoặc bị từ chối
                                if (initialCallState != TelephonyManager.CALL_STATE_IDLE) {
                                    android.util.Log.d("IncomingCallAlert", "Incoming call ended/rejected - closing dialog")
                                    Handler(Looper.getMainLooper()).post {
                                        closeWindow()
                                    }
                                }
                            }
                            TelephonyManager.CALL_STATE_RINGING -> {
                                // Cuộc gọi đang đổ chuông - giữ dialog
                                android.util.Log.d("IncomingCallAlert", "Incoming call ringing - keeping dialog")
                            }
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
    private fun showAvatar(view: View, name: String?, avatar: String?) {
        val photoView = view.findViewById<ImageView>(R.id.avatar_photo)
        val textView = view.findViewById<TextView>(R.id.avatar_text)
        val bgView = view.findViewById<ImageView>(R.id.avatar_background)

        when {
            !avatar.isNullOrEmpty() -> {
                // load ảnh (Glide/Picasso/Coil tuỳ bạn dùng lib nào)
                Glide.with(view.context)
                    .load(avatar)
                    .placeholder(com.f19.resource.R.drawable.avatar_placeholder)
                    .error(com.f19.resource.R.drawable.avatar_placeholder)
                    .circleCrop()
                    .into(photoView)


                photoView.visibility = View.VISIBLE
                textView.visibility = View.GONE
            }
            !name.isNullOrEmpty() -> {
                val initial = name.trim().first().uppercaseChar().toString()
                textView.text = initial
                textView.visibility = View.VISIBLE
                photoView.visibility = View.GONE
            }
            else -> {
                // fallback: chỉ giữ placeholder
                photoView.visibility = View.GONE
                textView.visibility = View.GONE
                bgView.setImageResource(R.drawable.bg_avatar_placeholder)
            }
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