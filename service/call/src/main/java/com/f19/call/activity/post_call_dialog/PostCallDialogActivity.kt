package com.f19.call.activity.post_call_dialog

import android.content.Context
import android.content.Intent
import android.os.Bundle
import dagger.hilt.android.AndroidEntryPoint
import androidx.appcompat.app.AppCompatActivity
import android.view.Window
import android.graphics.drawable.ColorDrawable
import android.graphics.Color
import android.view.ViewGroup
import androidx.core.net.toUri
import com.f19.common.constants.Destination
import android.view.MotionEvent
import android.view.View
import android.annotation.SuppressLint
import android.provider.CallLog
import android.widget.TextView
import android.os.Handler
import android.os.Looper
import com.f19.call.extensions.getContactInfo
import com.f19.call.extensions.getLastCallEndTime
import com.f19.call.extensions.getLastCallType
import com.f19.call.extensions.guessVnCarrierByPrefix
import com.f19.call.model.CallEndDetail
import com.f19.common.utils.PhoneUtil
import com.f19.designsystem.databinding.IncomingCallCompleteCardV2Binding
import com.f19.resource.R
import android.view.animation.AnimationUtils
import android.view.animation.TranslateAnimation
import com.f19.call.helpers.CallUtils
import com.f19.model.SIMInfo
import android.content.SharedPreferences
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.f19.call.helpers.SimCardInfo
import com.google.android.material.dialog.MaterialAlertDialogBuilder

@AndroidEntryPoint
class PostCallDialogActivity : AppCompatActivity() {

    companion object {
        private val CALL_END_DETAIL :String = "call_end_detail"

        fun getStartIntent(context: Context,callEndDetail: CallEndDetail): Intent {
            val openAppIntent = Intent(context, PostCallDialogActivity::class.java)
            openAppIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            openAppIntent.putExtra(CALL_END_DETAIL, callEndDetail)
            return openAppIntent
        }
    }

    private lateinit var binding: IncomingCallCompleteCardV2Binding
    
    // Biến để xử lý swipe
    private var initialX = 0f
    private var dX = 0f
    private val CLOSE_THRESHOLD_RATIO = 0.3f // 30% màn hình để đóng
    
    // Biến để xử lý thời gian thực
    private var callEndTime: Long = 0L
    private var callType: Int = 0

    private var type: String = "Không biết"
    private val handler = Handler(Looper.getMainLooper())
    private val updateTimeRunnable = object : Runnable {
        override fun run() {
            updateCallTimeText()
            handler.postDelayed(this, 60000) // Cập nhật mỗi phút
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        supportRequestWindowFeature(Window.FEATURE_NO_TITLE)
        super.onCreate(savedInstanceState)

        binding = IncomingCallCompleteCardV2Binding.inflate(layoutInflater)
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

        val callEndDetail = intent.getParcelableExtra("call_end_detail") as? CallEndDetail
        binding.tvPhoneNumber.text = callEndDetail?.phoneNumber?:""
        
        // Kiểm tra và hiển thị thông tin từ danh bạ
        val contactInfo = getContactInfo(callEndDetail?.phoneNumber?:"")
        val avatarPhoto = binding.avatar.avatarPhoto
        val avatarText = binding.avatar.avatarText
        val avatarBackground = binding.avatar.avatarBackground
        // Xử lý thời gian kết thúc cuộc gọi, sử dụng thời gian hiện tại nếu null
        callEndTime = this.getLastCallEndTime() ?: System.currentTimeMillis()
        callType = this.getLastCallType() ?: 99
        type = callType.toCallTypeText()
        val callSimInfo=guessVnCarrierByPrefix(callEndDetail?.phoneNumber.toString())?:""
        val countryName = PhoneUtil.getCountryNameFromPhone(callEndDetail?.phoneNumber?:"")
        if (contactInfo != null) {
            // Hiển thị tên từ danh bạ
            binding.tvCallerName.text = contactInfo.name
            binding.tvCallerName.setTextColor(Color.WHITE)
            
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
            binding.tvCallerName.text = "Số lạ"
            binding.tvCallerName.setTextColor(Color.WHITE)

            showInitialLetter(avatarText, callEndDetail?.phoneNumber?.take(1) ?: "UK")
        }

        // Hiển thị hoặc ẩn vloAcc dựa trên điều kiện isVloAccount
        if (callEndDetail?.isVloAccount == true) {
            binding.vloAcc.visibility = View.VISIBLE
        } else {
            binding.vloAcc.visibility = View.GONE
        }
        // Khởi tạo và cập nhật thời gian cuộc gọi
        updateCallTimeText()
        startTimeUpdate()
        
        binding.tvCountry.text = countryName
        binding.tvPhoneNumber.text = "${callEndDetail?.phoneNumber?:""} - ${callSimInfo}"
        binding.btnClose.setOnClickListener {
            finish()
        }
        val fromDialog=true
        binding.btnViewProfile.setOnClickListener {
            if (callEndDetail?.phoneNumber?.isNotBlank() ?: false) {
                val deepLinkUri = "vlo_app://${Destination.ViewProfile.path}/${callEndDetail.phoneNumber}/$fromDialog"
                val intent = Intent(Intent.ACTION_VIEW, deepLinkUri.toUri())
                intent.setPackage(packageName)
                startActivity(intent)
                finish() // Đóng dialog nếu cần
            }
        }
        binding.btnBlock.setOnClickListener {
            handleBlockButtonClick(callEndDetail?.phoneNumber)
        }
        
        // Thêm click listener cho các button khác
        binding.btnCall.setOnClickListener {
            handleCallButtonClick(callEndDetail?.phoneNumber)
        }
        
        binding.btnMessage.setOnClickListener {
            handleMessageButtonClick(callEndDetail?.phoneNumber)
        }
        
        binding.btnSave.setOnClickListener {
            handleSaveButtonClick(callEndDetail?.phoneNumber)
        }
        
        // Thêm swipe gesture để đóng dialog
        setupSwipeToDismiss()
        
        // Thêm animation xuất hiện từ dưới lên
        setupSlideUpAnimation()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // Dừng timer khi activity bị hủy
        handler.removeCallbacks(updateTimeRunnable)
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

    fun Int.toCallTypeText(): String = when (this) {
        CallLog.Calls.INCOMING_TYPE -> "Cuộc gọi đến"
        CallLog.Calls.OUTGOING_TYPE -> "Cuộc gọi đi"
        CallLog.Calls.MISSED_TYPE   -> "Cuộc gọi nhỡ"
        CallLog.Calls.REJECTED_TYPE -> "Bị từ chối"
        CallLog.Calls.BLOCKED_TYPE  -> "Bị chặn"
        CallLog.Calls.VOICEMAIL_TYPE -> "Thư thoại"
        else -> "Unknown"
    }
    
    /**
     * Cập nhật text hiển thị thời gian cuộc gọi
     */
    private fun updateCallTimeText() {
        val currentTime = System.currentTimeMillis()
        val timeDiff = currentTime - callEndTime
        
        val timeText = when {
            timeDiff < 60000 -> "vừa xong" // Dưới 1 phút
            timeDiff < 3600000 -> {
                val minutes = (timeDiff / 60000).toInt()
                "$minutes phút trước"
            }
            timeDiff < 86400000 -> {
                val hours = (timeDiff / 3600000).toInt()
                "$hours giờ trước"
            }
            else -> {
                val days = (timeDiff / 86400000).toInt()
                "$days ngày trước"
            }
        }
        
        binding.tvCallInfo.text = "$type - $timeText"
    }
    
    /**
     * Bắt đầu timer cập nhật thời gian
     */
    private fun startTimeUpdate() {
        handler.post(updateTimeRunnable)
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
    
    /**
     * Thiết lập animation xuất hiện từ dưới lên
     */
    private fun setupSlideUpAnimation() {
        // Đặt vị trí ban đầu của dialog ở dưới màn hình
        val screenHeight = resources.displayMetrics.heightPixels
        binding.root.translationY = screenHeight.toFloat()
        
        // Tạo animation slide up
        val slideUpAnimation = TranslateAnimation(
            0f, 0f,
            screenHeight.toFloat(), 0f
        ).apply {
            duration = 1000
            fillAfter = true
        }
        
        // Bắt đầu animation
        binding.root.startAnimation(slideUpAnimation)
        
        // Đồng bộ translationY với animation
        binding.root.animate()
            .translationY(0f)
            .setDuration(300)
            .start()
    }
    
    /**
     * Xử lý khi click nút gọi
     */
    private fun handleCallButtonClick(phoneNumber: String?) {
        android.util.Log.d("PostCallDialog", "handleCallButtonClick called with phoneNumber: $phoneNumber")
        
        if (phoneNumber?.isNotBlank() == true) {
            // Sử dụng CallUtils để xử lý logic gọi giống như trong PhoneScreenViewModel
            val defaultSimIndex = getDefaultSimIndex()
            android.util.Log.d("PostCallDialog", "Default SIM index: $defaultSimIndex")
            
            CallUtils.handleCall(
                context = this,
                number = phoneNumber,
                onShowSimSelection = { simAccounts, number ->
                    android.util.Log.d("PostCallDialog", "onShowSimSelection callback called with ${simAccounts.size} SIMs")
                    // Ẩn PostCallDialog trước khi hiển thị dialog chọn SIM
                    hidePostCallDialogAndShowSimSelection(simAccounts, number)
                },
                defaultSimIndex = defaultSimIndex
            )
            
            // Không finish ngay lập tức, để dialog có thể hiển thị
            // finish() // Đóng dialog sau khi gọi
        } else {
            android.util.Log.w("PostCallDialog", "Phone number is blank or null")
        }
    }
    
    /**
     * Xử lý khi click nút tin nhắn
     */
    private fun handleMessageButtonClick(phoneNumber: String?) {
        if (phoneNumber?.isNotBlank() == true) {
            try {
                val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
                    data = "sms:$phoneNumber".toUri()
                }
                startActivity(smsIntent)
                finish() // Đóng dialog sau khi mở tin nhắn
            } catch (e: Exception) {
                // Fallback: mở ứng dụng tin nhắn mặc định
                val smsIntent = Intent(Intent.ACTION_VIEW).apply {
                    data = "sms:$phoneNumber".toUri()
                }
                startActivity(smsIntent)
                finish()
            }
        }
    }
    
    /**
     * Xử lý khi click nút lưu danh bạ
     */
    private fun handleSaveButtonClick(phoneNumber: String?) {
        if (phoneNumber?.isNotBlank() ?: false) {
            val deepLinkUri = "vlo_app://${Destination.AddContact.path}/${phoneNumber}/${true}"
            val intent = Intent(Intent.ACTION_VIEW, deepLinkUri.toUri())
            intent.setPackage(packageName)
            startActivity(intent)
            finish()
        }
    }
    
    /**
     * Xử lý khi click nút chặn
     */
    private fun handleBlockButtonClick(phoneNumber: String?) {
        if (phoneNumber?.isNotBlank() == true) {
            // Hiển thị dialog xác nhận chặn
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Chặn số")
                .setMessage("Bạn có chắc chắn muốn chặn số $phoneNumber?")
                .setPositiveButton("Chặn") { _, _ ->
                    blockPhoneNumber(phoneNumber)
                }
                .setNegativeButton("Hủy", null)
                .show()
        }
    }
    
    /**
     * Thực hiện chặn số điện thoại
     */
    private fun blockPhoneNumber(phoneNumber: String) {
//        try {
//            // Sử dụng TelephonyManager để chặn số (cần quyền)
//            val telephonyManager = getSystemService(Context.TELEPHONY_SERVICE) as android.telephony.TelephonyManager
//
//            // Tạo intent để mở cài đặt chặn số
//            val blockIntent = Intent(android.provider.Settings.ACTION_BLACKLIST_SETTINGS)
//            startActivity(blockIntent)
//
//            // Hoặc có thể sử dụng CallLog để đánh dấu là spam
//            // TODO: Implement logic chặn số cụ thể theo yêu cầu của app
//
//            finish() // Đóng dialog sau khi chặn
//        } catch (e: Exception) {
//            // Fallback: mở cài đặt hệ thống
//            val settingsIntent = Intent(android.provider.Settings.ACTION_SETTINGS)
//            startActivity(settingsIntent)
//            finish()
//        }
    }
    
    /**
     * Lấy default SIM index từ SharedPreferences
     */
    private fun getDefaultSimIndex(): String? {
        val prefs = getSharedPreferences("call_preferences", Context.MODE_PRIVATE)
        return prefs.getString("default_sim_index", null)
    }
    
    /**
     * Ẩn PostCallDialog và hiển thị dialog chọn SIM
     */
    private fun hidePostCallDialogAndShowSimSelection(simAccounts: List<SIMInfo>, phoneNumber: String) {
        android.util.Log.d("PostCallDialog", "hidePostCallDialogAndShowSimSelection called")
        
        // Ẩn PostCallDialog với animation
        binding.root.animate()
            .alpha(0f)
            .scaleX(0.8f)
            .scaleY(0.8f)
            .setDuration(200)
            .withEndAction {
                // Sau khi ẩn xong, hiển thị dialog chọn SIM
                showSimSelectionDialog(simAccounts, phoneNumber)
            }
            .start()
    }
    
    /**
     * Hiển thị dialog chọn SIM
     */
    private fun showSimSelectionDialog(simAccounts: List<SIMInfo>, phoneNumber: String) {
        android.util.Log.d("PostCallDialog", "showSimSelectionDialog called with ${simAccounts.size} SIMs")

        if (simAccounts.isEmpty()) {
            android.util.Log.w("PostCallDialog", "No SIM accounts available")
            return
        }

        val simNames = simAccounts.mapIndexed { index, sim -> "${index + 1}. ${sim.label}" }

        // Adapter với font và style đẹp hơn
        val adapter = object : android.widget.ArrayAdapter<String>(
            this,
            android.R.layout.select_dialog_item,
            simNames
        ) {
            override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                val v = super.getView(position, convertView, parent)
                (v as? android.widget.TextView)?.apply {
                    setTextColor(android.graphics.Color.BLACK)
                    textSize = 16f
                    setPadding(48, 32, 48, 32)
                    setTypeface(null, android.graphics.Typeface.NORMAL)
                    setLineSpacing(4f, 1.2f)
                }
                return v
            }
        }

        try {
            val titleView = TextView(this).apply {
                text = "Chọn SIM để gọi"
                setPadding(48, 32, 48, 24)
                setTextColor(Color.BLACK)
                textSize = 20f
                setTypeface(null, Typeface.BOLD)
                setLineSpacing(2f, 1.1f)
                gravity = android.view.Gravity.CENTER
            }
            val builder = androidx.appcompat.app.AlertDialog.Builder(this)
                .setCustomTitle(titleView)
                .setAdapter(adapter) { _, which ->
                    android.util.Log.d("PostCallDialog", "SIM selected: $which")
                    val selectedSimInfo = simAccounts[which]
                    val selectedSim = SimCardInfo(
                        slotIndex = which,
                        displayName = selectedSimInfo.label,
                        carrierName = selectedSimInfo.label,
                        phoneNumber = selectedSimInfo.phoneNumber,
                        isActive = true
                    )
                    CallUtils.callContactWithSelectedSim(this, phoneNumber, selectedSim)
                    finish()
                }
                .setNegativeButton("Hủy") { dialog, _ ->
                    android.util.Log.d("PostCallDialog", "SIM selection cancelled")
                    dialog.dismiss()
                    finish()
                }

            val dialog = builder.create()

            // Nền trắng cho dialog
            dialog.setOnShowListener {
                dialog.window?.setBackgroundDrawableResource(android.R.color.white)

                // Nút "Hủy" với style đẹp hơn
                dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_NEGATIVE)
                    ?.apply {
                        setTextColor(android.graphics.Color.BLACK)
                        textSize = 16f
                        setTypeface(null, android.graphics.Typeface.NORMAL)
                        setPadding(32, 16, 32, 16)
                    }
            }

            if (!isFinishing && !isDestroyed) {
                dialog.show()
                android.util.Log.d("PostCallDialog", "Dialog shown successfully")
            } else {
                android.util.Log.w("PostCallDialog", "Activity is finishing or destroyed, cannot show dialog")
            }
        } catch (e: Exception) {
            android.util.Log.e("PostCallDialog", "Error showing SIM selection dialog", e)
        }
    }

}