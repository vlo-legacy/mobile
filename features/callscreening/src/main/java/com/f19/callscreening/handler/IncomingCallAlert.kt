package com.f19.callscreening.handler

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.telecom.TelecomManager
import android.telephony.TelephonyManager
import android.util.DisplayMetrics
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.RequiresApi
import com.f19.designsystem.R
import com.google.android.material.button.MaterialButton

class IncomingCallAlert {

    companion object {
        private const val WINDOW_WIDTH_RATIO = 0.8f

        private var windowManager: WindowManager? = null

        @SuppressLint("StaticFieldLeak")
        private var windowLayout: ViewGroup? = null
    }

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

    private val windowType: Int
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

    private val WindowManager.windowWidth: Int
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val windowMetrics = currentWindowMetrics
            val insets = windowMetrics.getWindowInsets().getInsetsIgnoringVisibility(WindowInsets.Type.systemBars())
            (WINDOW_WIDTH_RATIO * (windowMetrics.bounds.width() - insets.left - insets.right)).toInt()
        } else {
            DisplayMetrics().apply {
                defaultDisplay?.getMetrics(this)
            }.run {
                (WINDOW_WIDTH_RATIO * widthPixels).toInt()
            }
        }

    @RequiresApi(Build.VERSION_CODES.R)
    @SuppressLint("MissingPermission")
    fun showWindow(context: Context, phone: String) {
        if (windowLayout == null) {
            windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

            // Lấy TelecomManager
            val telecom = context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager

            val screenWidth = windowManager!!.currentWindowMetrics.bounds.width()
            val density = context.resources.displayMetrics.density
            val paddingPx = (10.5 * density).toInt()
            windowManager?.let { windowManager ->
                val themedContext = ContextThemeWrapper(context, R.style.Theme_DesignSystemMaterial)
                windowLayout = LayoutInflater.from(themedContext).inflate( R.layout.window_call_info, null) as ViewGroup?
                windowLayout?.let { windowLayout ->
                    params.width = screenWidth - 2 * paddingPx
//                    params.x = paddingPx
                    params.gravity = Gravity.CENTER
                    // Phone number
                    val numberTextView = windowLayout.findViewById<TextView>(R.id.number)
                    numberTextView.text = phone

                    // Nút từ chối
                    val rejectButton = windowLayout.findViewById<LinearLayout>(R.id.btn_reject)
                    rejectButton.setOnClickListener {
                        // END CALL
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            // Android 9+ thì có endCall()
                            telecom.endCall()
                        } else {
                            // Trước Android 9, phải dùng reflection vào ITelephony
                            try {
                                val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
                                val c = Class.forName(tm.javaClass.name)
                                val m = c.getDeclaredMethod("getITelephony")
                                m.isAccessible = true
                                val telephonyInterface = m.invoke(tm)
                                telephonyInterface.javaClass.getMethod("endCall").invoke(telephonyInterface)
                            } catch (t: Throwable) {
                                t.printStackTrace()
                            }
                        }
                        closeWindow()
                    }
                    // Nút trả lời (tùy logic)
                    val answerButton = windowLayout.findViewById<LinearLayout>(R.id.btn_answer)
                    answerButton.setOnClickListener {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            // Android 8+ có acceptRingingCall()
                            telecom.acceptRingingCall()
                        } else {
                            // Trước Android 8, reflection
                            try {
                                telecom.javaClass
                                    .getMethod("answerRingingCall")
                                    .invoke(telecom)
                            } catch (t: Throwable) {
                                t.printStackTrace()
                            }
                        }
                        closeWindow()
                    }

                    windowManager.addView(windowLayout, params)
                    setOnTouchListener()
                }
            }
        }
    }

    fun closeWindow() {
        if (windowLayout != null) {
            windowManager?.removeView(windowLayout)
            windowManager = null
            windowLayout = null
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setOnTouchListener() {
        windowLayout?.setOnTouchListener { view: View, event: MotionEvent ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    x = event.rawX
                    y = event.rawY
                }
                MotionEvent.ACTION_MOVE -> updateWindowLayoutParams(event)
                MotionEvent.ACTION_UP -> view.performClick()
                else -> Unit
            }
            false
        }
    }

    private fun updateWindowLayoutParams(event: MotionEvent) {
        params.x -= (x - event.rawX).toInt()
        params.y -= (y - event.rawY).toInt()
        windowManager?.updateViewLayout(windowLayout, params)
        x = event.rawX
        y = event.rawY
    }
}