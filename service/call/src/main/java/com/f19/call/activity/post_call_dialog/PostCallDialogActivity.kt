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
            // set chiều rộng = 90% màn hình, chiều cao wrap content
            val w = (resources.displayMetrics.widthPixels * 0.9).toInt()
            setLayout(w, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        val number = intent.getStringExtra("callee_number").orEmpty()
        binding.tvPhoneNumber.text = number
        
        // Kiểm tra và hiển thị thông tin từ danh bạ
        val contactInfo = getContactInfo(number)
        val avatarContainer = binding.avatar
        val avatarPhoto = avatarContainer.findViewById<ImageView>(R.id.avatar_photo)
        val avatarText = avatarContainer.findViewById<TextView>(R.id.avatar_text)
        val avatarBackground = avatarContainer.findViewById<ImageView>(R.id.avatar_background)
        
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
        binding.root.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = event.rawX
                    initialY = event.rawY
                    dX = view.x - initialX
                    dY = view.y - initialY
                }
                MotionEvent.ACTION_MOVE -> {
                    // Chỉ cho phép swipe ngang với giới hạn
                    val newX = event.rawX + dX
                    val screenWidth = resources.displayMetrics.widthPixels
                    val maxDragDistance = screenWidth * 0.4f // Giới hạn kéo tối đa 40% màn hình
                    
                    // Giới hạn không cho kéo quá xa
                    val clampedX = newX.coerceIn(-maxDragDistance, maxDragDistance)
                    view.x = clampedX
                    
                    // Thêm hiệu ứng opacity và scale dựa trên khoảng cách swipe
                    val progress = kotlin.math.abs(clampedX) / maxDragDistance
                    view.alpha = 1f - (progress * 0.3f) // Giảm opacity tối đa 30%
                    
                    // Thêm hiệu ứng scale nhẹ
                    val scale = 1f - (progress * 0.05f) // Giảm scale tối đa 5%
                    view.scaleX = scale
                    view.scaleY = scale
                }
                MotionEvent.ACTION_UP -> {
                    val screenWidth = resources.displayMetrics.widthPixels
                    val threshold = screenWidth * CLOSE_THRESHOLD_RATIO
                    
                    if (kotlin.math.abs(view.x) > threshold) {
                        // Swipe đủ xa để đóng với animation đẹp
                        animateAndClose(view)
                    } else {
                        // Swipe chưa đủ, reset về vị trí ban đầu
                        resetToOriginalPosition(view)
                    }
                }
                else -> false
            }
            true // Consume touch events
        }
    }
    
    private fun animateAndClose(view: View) {
        val screenWidth = resources.displayMetrics.widthPixels
        val direction = if (view.x > 0) 1 else -1 // 1 = phải, -1 = trái
        
        // Animation đóng với hiệu ứng đẹp
        val animator = ValueAnimator.ofFloat(view.x, direction * screenWidth * 1.5f)
        animator.duration = 300
        animator.addUpdateListener { animation ->
            val currentX = animation.animatedValue as Float
            view.x = currentX
            
            // Tăng opacity và scale khi đóng
            val progress = kotlin.math.abs(currentX) / (screenWidth * 1.5f)
            view.alpha = 1f - (progress * 0.8f) // Giảm opacity tối đa 80%
            
            val scale = 1f - (progress * 0.2f) // Giảm scale tối đa 20%
            view.scaleX = scale
            view.scaleY = scale
        }
        animator.start()
        
        // Đóng activity sau khi animation hoàn thành
        animator.doOnEnd {
            finish()
        }
    }
    
    private fun resetToOriginalPosition(view: View) {
        val animator = ValueAnimator.ofFloat(view.x, 0f)
        animator.duration = 300
        animator.addUpdateListener { animation ->
            val currentX = animation.animatedValue as Float
            view.x = currentX
            
            // Reset opacity và scale về 1.0 với hiệu ứng mượt mà
            val screenWidth = resources.displayMetrics.widthPixels
            val maxDragDistance = screenWidth * 0.4f
            val progress = kotlin.math.abs(currentX) / maxDragDistance
            view.alpha = 1f - (progress * 0.3f)
            
            val scale = 1f - (progress * 0.05f)
            view.scaleX = scale
            view.scaleY = scale
        }
        animator.start()
    }
    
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