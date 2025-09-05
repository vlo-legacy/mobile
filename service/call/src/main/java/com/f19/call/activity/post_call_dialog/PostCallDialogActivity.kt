package com.f19.call.activity.post_call_dialog

import android.content.Context
import android.content.Intent
import android.os.Bundle
import dagger.hilt.android.AndroidEntryPoint
import androidx.appcompat.app.AppCompatActivity
import com.f19.designsystem.databinding.IncomingCallCompleteCardBinding
import android.view.Window
import android.graphics.drawable.ColorDrawable
import android.graphics.Color
import android.view.ViewGroup
import androidx.core.net.toUri
import com.f19.common.constants.Destination
import android.view.MotionEvent
import android.view.View
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.util.Log
import androidx.core.animation.doOnEnd
import android.widget.ImageView
import android.widget.TextView
import com.f19.call.extensions.getContactInfo
import com.f19.resource.R

@AndroidEntryPoint
class PostCallDialogActivity : AppCompatActivity() {

    companion object {
        private val EXTRA_NUMBER :String = "callee_number"

        fun getStartIntent(context: Context,calleeNumber: String): Intent {
            val openAppIntent = Intent(context, PostCallDialogActivity::class.java)
            openAppIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            openAppIntent.putExtra(EXTRA_NUMBER, calleeNumber)
            return openAppIntent
        }
    }

    private lateinit var binding: IncomingCallCompleteCardBinding
    
    // Biến để xử lý swipe
    private var initialX = 0f
    private var initialY = 0f
    private var dX = 0f
    private var dY = 0f
    private val CLOSE_THRESHOLD_RATIO = 0.3f // 30% màn hình để đóng

    override fun onCreate(savedInstanceState: Bundle?) {

        supportRequestWindowFeature(Window.FEATURE_NO_TITLE)
        super.onCreate(savedInstanceState)

        binding = IncomingCallCompleteCardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window?.apply {
            // nền trong suốt
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            // Set layout để dialog có thể responsive và không bị trống khi kéo
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
        
        // Thêm margin 5% ở hai bên để tạo khoảng cách thay vì set width cố định
        val screenWidth = resources.displayMetrics.widthPixels
        val margin = (screenWidth * 0.05).toInt() // 5% margin ở mỗi bên = 10% tổng cộng
        val layoutParams = binding.root.layoutParams as ViewGroup.MarginLayoutParams
        layoutParams.setMargins(margin, 0, margin, 0)
        binding.root.layoutParams = layoutParams

        val number = intent.getStringExtra("callee_number").orEmpty()
        binding.tvPhoneNumber.text = number
        
        // Kiểm tra và hiển thị thông tin từ danh bạ
        val contactInfo = getContactInfo(number)
        val avatarPhoto = binding.avatar.avatarPhoto
        val avatarText = binding.avatar.avatarText
        val avatarBackground = binding.avatar.avatarBackground
        
        if (contactInfo != null) {
            // Hiển thị tên từ danh bạ
            binding.tvName.text = contactInfo.name
            binding.tvName.setTextColor(Color.BLACK)
            
            // Hiển thị ảnh đại diện hoặc chữ cái đầu tiên
            if (contactInfo.photoUri != null) {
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
        } else {
            // Nếu không có trong danh bạ, hiển thị thông tin mặc định
            binding.tvName.text = "UK"
            binding.tvName.setTextColor(Color.BLACK)
            
            // Hiển thị ảnh mặc định
            avatarBackground.setImageResource(R.drawable.ic_avatar)
            avatarPhoto.visibility = View.GONE
            avatarText.visibility = View.GONE
        }
        
        binding.tvCountry.text = "VN"
        binding.tvSim.text = "Viettel"
        binding.btnClose.setOnClickListener {
            finish()
        }
        val fromDialog=true
        binding.btnViewProfile.setOnClickListener {
            if (number.isNotBlank()) {
                val deepLinkUri = "vlo_app://${Destination.ViewProfile.path}/$number/$fromDialog"
                val intent = Intent(Intent.ACTION_VIEW, deepLinkUri.toUri())
                intent.setPackage(packageName)
                startActivity(intent)
                finish() // Đóng dialog nếu cần
            }
        }
        binding.btnBlock.setOnClickListener {
            // TODO: Xử lý Chặn
        }
        
        // Thêm swipe gesture để đóng dialog
        setupSwipeToDismiss()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupSwipeToDismiss() {
        val target = binding.root  // nếu có card riêng: binding.cardContainer

        target.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = event.rawX
                    dX = view.translationX - initialX  // dùng translationX
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val newTransX = (event.rawX + dX)
                    val screenWidth = resources.displayMetrics.widthPixels
                    val margin = (screenWidth * 0.05f)
                    val maxDragDistance = (screenWidth - 2 * margin) * 0.4f

                    val clamped = newTransX.coerceIn(-maxDragDistance, maxDragDistance)
                    view.translationX = clamped

                    val progress = kotlin.math.abs(clamped) / maxDragDistance
                    view.alpha = 1f - (progress * 0.3f)
                    val scale = 1f - (progress * 0.05f)
                    view.scaleX = scale
                    view.scaleY = scale
                    true
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    val screenWidth = resources.displayMetrics.widthPixels
                    val margin = (screenWidth * 0.05f)
                    val actualWidth = screenWidth - 2 * margin
                    val threshold = actualWidth * CLOSE_THRESHOLD_RATIO

                    if (kotlin.math.abs(view.translationX) > threshold) {
                        animateAndClose(view)     // giữ nguyên, sẽ dùng translationX
                    } else {
                        resetToOriginalPosition(view)
                    }
                    true
                }
                else -> false
            }
        }
    }

    private fun animateAndClose(view: View) {
        val screenWidth = resources.displayMetrics.widthPixels.toFloat()
        val dir = if (view.translationX >= 0) 1f else -1f

        view.animate()
            .translationX(dir * screenWidth * 1.2f)
            .alpha(0f)
            .scaleX(0.85f)
            .scaleY(0.85f)
            .setDuration(250)
            .withEndAction { finish() }
            .start()
    }

    private fun resetToOriginalPosition(view: View) {
        view.animate()
            .translationX(0f)
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(200)
            .start()
    }
    
//    @SuppressLint("ClickableViewAccessibility")
//    private fun setupSwipeToDismiss() {
//        binding.root.setOnTouchListener { view, event ->
//            when (event.action) {
//                MotionEvent.ACTION_DOWN -> {
//                    initialX = event.rawX
//                    initialY = event.rawY
//                    dX = view.x - initialX
//                    dY = view.y - initialY
//                }
//                MotionEvent.ACTION_MOVE -> {
//                    // Chỉ cho phép swipe ngang với giới hạn
//                    val newX = event.rawX + dX
//                    val screenWidth = resources.displayMetrics.widthPixels
//                    val margin = (screenWidth * 0.05).toInt()
//                    val maxDragDistance = (screenWidth - margin * 2) * 0.4f // Giới hạn kéo dựa trên width thực tế
//
//                    // Giới hạn không cho kéo quá xa
//                    val clampedX = newX.coerceIn(-maxDragDistance, maxDragDistance)
//                    view.x = clampedX
//
//                    // Thêm hiệu ứng opacity và scale dựa trên khoảng cách swipe
//                    val progress = kotlin.math.abs(clampedX) / maxDragDistance
//                    view.alpha = 1f - (progress * 0.3f) // Giảm opacity tối đa 30%
//
//                    // Thêm hiệu ứng scale nhẹ
//                    val scale = 1f - (progress * 0.05f) // Giảm scale tối đa 5%
//                    view.scaleX = scale
//                    view.scaleY = scale
//                }
//                MotionEvent.ACTION_UP -> {
//                    val screenWidth = resources.displayMetrics.widthPixels
//                    val margin = (screenWidth * 0.05).toInt()
//                    val actualWidth = screenWidth - margin * 2
//                    val threshold = actualWidth * CLOSE_THRESHOLD_RATIO
//
//                    Log.d("PostCallDialogLog", "Current X: ${view.x}, Threshold: $threshold, ActualWidth: $actualWidth")
//
//                    if (kotlin.math.abs(view.x) > threshold) {
//                        // Swipe đủ xa để đóng với animation đẹp
//                        Log.d("PostCallDialogLog", "Closing dialog - swipe distance: ${kotlin.math.abs(view.x)}")
//                        animateAndClose(view)
//                    } else {
//                        // Swipe chưa đủ, reset về vị trí ban đầu
//                        Log.d("PostCallDialogLog", "Resetting to center - swipe distance: ${kotlin.math.abs(view.x)}")
//                        resetToOriginalPosition(view)
//                    }
//                }
//                else -> false
//            }
//            true // Consume touch events
//        }
//    }
//
//    private fun animateAndClose(view: View) {
//        val screenWidth = resources.displayMetrics.widthPixels
//        val direction = if (view.x > 0) 1 else -1 // 1 = phải, -1 = trái
//
//        // Animation đóng với hiệu ứng đẹp
//        val animator = ValueAnimator.ofFloat(view.x, direction * screenWidth * 1.5f)
//        animator.duration = 300
//        animator.addUpdateListener { animation ->
//            val currentX = animation.animatedValue as Float
//            view.x = currentX
//
//            // Tăng opacity và scale khi đóng
//            val progress = kotlin.math.abs(currentX) / (screenWidth * 1.5f)
//            view.alpha = 1f - (progress * 0.8f) // Giảm opacity tối đa 80%
//
//            val scale = 1f - (progress * 0.2f) // Giảm scale tối đa 20%
//            view.scaleX = scale
//            view.scaleY = scale
//        }
//        animator.start()
//
//        // Đóng activity sau khi animation hoàn thành
//        animator.doOnEnd {
//            finish()
//        }
//    }
//
//    private fun resetToOriginalPosition(view: View) {
//        Log.d("PostCallDialogLog", "resetToOriginalPosition called - current X: ${view.x}")
//
//        // Reset về giữa màn hình với animation mượt mà
//        val animator = ValueAnimator.ofFloat(view.x, 0f)
//        animator.duration = 200
//        animator.addUpdateListener { animation ->
//            val currentX = animation.animatedValue as Float
//            view.x = currentX
//
//            // Reset opacity và scale về 1.0
//            val screenWidth = resources.displayMetrics.widthPixels
//            val margin = (screenWidth * 0.05).toInt()
//            val maxDragDistance = (screenWidth - margin * 2) * 0.4f
//            val progress = kotlin.math.abs(currentX) / maxDragDistance
//            view.alpha = 1f - (progress * 0.3f)
//
//            val scale = 1f - (progress * 0.05f)
//            view.scaleX = scale
//            view.scaleY = scale
//        }
//
//        animator.doOnEnd {
//            Log.d("PostCallDialogLog", "Animation ended - final X: ${view.x}")
//            // Đảm bảo cuối cùng ở đúng vị trí giữa
//            view.x = 0f
//            view.alpha = 1f
//            view.scaleX = 1f
//            view.scaleY = 1f
//        }
//
//        animator.start()
//    }
    
    /**
     * Hiển thị chữ cái đầu tiên của tên trong avatar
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
}