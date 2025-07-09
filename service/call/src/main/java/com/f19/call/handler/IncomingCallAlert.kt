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
import com.f19.designsystem.R

class IncomingCallAlert {

    companion object {
        private const val WINDOW_WIDTH_RATIO = 1f
        private const val SIDE_PADDING_DP = 10
        private const val CLOSE_THRESHOLD_RATIO = 0.5f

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

    fun showWindow(context: Context, phone: String,isSpamCall: Boolean) {
        if (windowLayout == null) {
            windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            windowManager?.let { wm ->
//                if(isSpamCall){
//                    windowLayout = View.inflate(context, R.layout.incoming_call_spam_complete_card, null) as ViewGroup?
//                }else{
//                    windowLayout = View.inflate(context, R.layout.incoming_call_complete_card, null) as ViewGroup?
//                }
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

                wm.addView(windowLayout, layoutParams)
                setOnTouchListener()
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
//                MotionEvent.ACTION_UP -> view.performClick()
                MotionEvent.ACTION_UP -> {
                    if (shouldCloseWindow()) {
                        closeWindow()
                    } else {
                        view.performClick()
                    }
                }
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

    private fun shouldCloseWindow(): Boolean {
        params?.let {
            val wmWidth = windowManager?.windowWidth ?: return false
            val absX = kotlin.math.abs(it.x)
            return absX > wmWidth * CLOSE_THRESHOLD_RATIO
        }
        return false
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * Resources.getSystem().displayMetrics.density).toInt()
    }
}