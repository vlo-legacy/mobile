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

    fun showWindow(context: Context, phone: String,isSpamCall: Boolean) {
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
                    initialX = params?.x ?: 0
                }
                MotionEvent.ACTION_MOVE -> {
                    // Chỉ cho phép kéo ngang
                    val deltaX = event.rawX - x
                    val newX = initialX + deltaX.toInt()
                    
                    // Giới hạn không cho kéo quá xa
                    val maxDragDistance = (windowManager?.windowWidth ?: 0) / 2
                    val clampedX = newX.coerceIn(-maxDragDistance, maxDragDistance)
                    
                    params?.x = clampedX
                    windowManager?.updateViewLayout(windowLayout, params)
                    
                    // Thêm hiệu ứng opacity dựa trên khoảng cách kéo
                    val progress = kotlin.math.abs(clampedX).toFloat() / maxDragDistance
                    windowLayout?.alpha = 1f - (progress * 0.3f) // Giảm opacity tối đa 30%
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
            // Animation reset về vị trí ban đầu
            val animator = ValueAnimator.ofInt(layoutParams.x, 0)
            animator.duration = 300
            animator.addUpdateListener { animation ->
                layoutParams.x = animation.animatedValue as Int
                windowManager?.updateViewLayout(windowLayout, layoutParams)
                
                // Reset opacity về 1.0
                val progress = kotlin.math.abs(layoutParams.x).toFloat() / ((windowManager?.windowWidth ?: 0) / 2)
                windowLayout?.alpha = 1f - (progress * 0.3f)
            }
            animator.start()
        }
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * Resources.getSystem().displayMetrics.density).toInt()
    }
}