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
import com.bumptech.glide.Glide
import com.f19.common.constants.Destination
import android.view.MotionEvent
import android.view.View
import android.annotation.SuppressLint
import android.provider.CallLog
import android.widget.TextView
import android.widget.ImageView
import android.os.Handler
import android.os.Looper
import com.f19.call.extensions.getContactInfo
import com.f19.call.extensions.getLastCallEndTime
import com.f19.call.extensions.getLastCallType
import com.f19.call.extensions.guessVnCarrierByPrefix
import com.f19.call.model.CallEndDetail
import com.f19.call.helpers.BlockedContactManager
import com.f19.domain.usecase.contact.impl.GetBlockedContactsUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.f19.common.utils.PhoneUtil
import com.f19.designsystem.databinding.IncomingCallCompleteCardV2Binding
import com.f19.designsystem.databinding.ItemCircleActionBinding
import com.f19.resource.R
import com.f19.l10n.R as L10nR
import android.view.animation.AnimationUtils
import android.view.animation.TranslateAnimation
import com.f19.call.helpers.CallUtils
import com.f19.model.SIMInfo
import android.content.SharedPreferences
import android.content.res.Configuration
import android.graphics.PorterDuff
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getSimLabelForLastCall
import com.f19.call.extensions.hasReadSmsPermission
import com.f19.call.extensions.showToast
import com.f19.call.model.Events
import com.f19.common.utils.formatPhoneToE164
import com.f19.domain.usecase.call.impl.GetBlockedCountriesUseCase
import com.f19.domain.usecase.call.impl.GetBlockedSerialPhoneNumbersUseCase
import com.f19.local.repository.UserSettingLocalRepository
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.flow.firstOrNull
import org.greenrobot.eventbus.EventBus
import java.util.Locale

@AndroidEntryPoint
class PostCallDialogActivity : AppCompatActivity() {

    @Inject
    lateinit var getBlockedContactsUseCase: GetBlockedContactsUseCase
    @Inject
    lateinit var getBlockedCountriesUseCase: GetBlockedCountriesUseCase
    @Inject
    lateinit var getBlockedSerialPhoneNumbersUseCase: GetBlockedSerialPhoneNumbersUseCase
    @Inject
    lateinit var userSettingRepository: UserSettingLocalRepository
    
    private lateinit var blockedContactManager: BlockedContactManager
    private val coroutineScope = CoroutineScope(Dispatchers.Main)
    
    // Biến để track trạng thái chặn của số điện thoại
    private var isPhoneNumberBlocked = false

    private var isLogin=false

    companion object {
        private val CALL_END_DETAIL :String = "call_end_detail"
        private var currentInstance: PostCallDialogActivity? = null

        fun getStartIntent(context: Context,callEndDetail: CallEndDetail): Intent {
            val openAppIntent = Intent(context, PostCallDialogActivity::class.java)
            // Sử dụng flags để tạo task riêng biệt và không hiển thị main app phía sau
            openAppIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or 
                                 Intent.FLAG_ACTIVITY_CLEAR_TASK or
                                 Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
            openAppIntent.putExtra(CALL_END_DETAIL, callEndDetail)
            return openAppIntent
        }
        
        /**
         * Đóng PostCallDialog hiện tại nếu có
         */
        fun closeCurrentDialog() {
            currentInstance?.let { instance ->
                android.util.Log.d("PostCallDialog", "Closing current PostCallDialog")
                instance.runOnUiThread {
                    instance.finish()
                }
            }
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

    private var type: String = ""

    private val handler = Handler(Looper.getMainLooper())
    private val updateTimeRunnable = object : Runnable {
        override fun run() {
            updateCallTimeText()
            handler.postDelayed(this, 60000) // Cập nhật mỗi phút
        }
    }

    override fun attachBaseContext(newBase: Context) {
        val lang = newBase.baseConfig.userSetLanguage
        val config = Configuration(newBase.resources.configuration)
        config.setLocale(Locale(lang))
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        supportRequestWindowFeature(Window.FEATURE_NO_TITLE)
        super.onCreate(savedInstanceState)
        EventBus.getDefault().post(Events.RefreshCallLog)
        // Đóng dialog cũ nếu có và lưu instance hiện tại
        currentInstance?.finish()
        currentInstance = this

        // Khởi tạo BlockedContactManager
        blockedContactManager = BlockedContactManager(this, getBlockedContactsUseCase,getBlockedCountriesUseCase,getBlockedSerialPhoneNumbersUseCase)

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

        // Xử lý thời gian kết thúc cuộc gọi, sử dụng thời gian hiện tại nếu null
        callEndTime = this.getLastCallEndTime() ?: System.currentTimeMillis()
        callType = this.getLastCallType() ?: 99
        type = callType.toCallTypeText()
        val callSimInfo=guessVnCarrierByPrefix(callEndDetail?.phoneNumber.toString())?:""
        val countryName = PhoneUtil.getCountryNameFromPhone(callEndDetail?.phoneNumber?:"")
//        if (contactInfo != null) {
//            // Hiển thị tên từ danh bạ
//            binding.tvCallerName.text = contactInfo.name
//            binding.tvCallerName.setTextColor(Color.WHITE)
//
//            // Hiển thị ảnh đại diện hoặc chữ cái đầu tiên
//            if (contactInfo.photoUri != null) {
//                try {
//                    val photoUri = contactInfo.photoUri.toUri()
//                    avatarPhoto.setImageURI(photoUri)
//                    avatarPhoto.visibility = View.VISIBLE
//                    avatarText.visibility = View.GONE
//                } catch (e: Exception) {
//                    // Nếu lỗi load ảnh, hiển thị chữ cái đầu tiên
//                    showInitialLetter(avatarText, contactInfo.name)
//                }
//            } else {
//                // Hiển thị chữ cái đầu tiên của tên
//                showInitialLetter(avatarText, contactInfo.name)
//            }
//        } else {
//            // Nếu không có trong danh bạ, hiển thị thông tin mặc định
//            binding.tvCallerName.text = if(callEndDetail?.callName !=null){callEndDetail.callName}else{"Số lạ"}
//            binding.tvCallerName.setTextColor(Color.WHITE)
//
//            showInitialLetter(avatarText, callEndDetail?.callName?.take(1)?:callEndDetail?.phoneNumber?.take(1) ?: "UK")
//        }

        binding.tvCallerName.text = if(callEndDetail?.callName !=null){callEndDetail.callName}else{getString(L10nR.string.postCallDialog_strangeNumber)}
        binding.tvCallerName.setTextColor(Color.WHITE)

        if (callEndDetail?.avatar?.isNotEmpty() == true) {
            try {
                // Sử dụng Glide để load ảnh từ URL
                Glide.with(this)
                    .load(callEndDetail.avatar)
                    .placeholder(com.f19.resource.R.drawable.avatar_placeholder)
                    .error(com.f19.resource.R.drawable.avatar_placeholder)
                    .circleCrop()
                    .into(avatarPhoto)
                
                avatarPhoto.visibility = View.VISIBLE
                avatarText.visibility = View.GONE
            } catch (e: Exception) {
                // Log lỗi để debug
                android.util.Log.e("PostCallDialog", "Lỗi load avatar: ${e.message}")
                showInitialLetter(avatarText, callEndDetail.callName?.take(1)?:callEndDetail.phoneNumber?.take(1) ?: "")
            }
        } else {
            showInitialLetter(avatarText, callEndDetail?.callName?.take(1)?:callEndDetail?.phoneNumber?.take(1) ?: "")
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
        
        binding.tvCountry.text = countryName ?:""
        binding.tvPhoneNumber.text = "${callEndDetail?.phoneNumber?:""}"
        
        // Lấy và hiển thị thông tin SIM từ cuộc gọi gần nhất
        val simLabel = getSimLabelForLastCall()
        binding.textViewSim.text = simLabel
        binding.btnClose.setOnClickListener {
            finish()
        }
        if(callType==CallLog.Calls.INCOMING_TYPE){
            binding.callType.setImageResource(R.drawable.ic_incoming_call)
        }else if(callType==CallLog.Calls.OUTGOING_TYPE){
            binding.callType.setImageResource(R.drawable.ic_outgoing_call)
        }else if(callType==CallLog.Calls.MISSED_TYPE){
            binding.callType.setImageResource(R.drawable.ic_missed_call)
        }else if(callType==CallLog.Calls.REJECTED_TYPE){
            binding.callType.setImageResource(R.drawable.ic_call_refuse)
        }else if(callType==CallLog.Calls.BLOCKED_TYPE){
            binding.callType.setImageResource(R.drawable.ic_number_has_been_blocked)
        }else if(callType==CallLog.Calls.VOICEMAIL_TYPE){
            binding.callType.setImageResource(R.drawable.ic_voice_mail)
        }
        val fromDialog=true
        binding.btnViewProfile.setOnClickListener {
            if (callEndDetail?.phoneNumber?.isNotBlank() ?: false) {
                if(isLogin){
                    val deepLinkUri = "vlo_app://${Destination.ViewProfile.path}/${callEndDetail.phoneNumber}/${contactInfo?.id?:""}/$fromDialog"
                    val intent = Intent(Intent.ACTION_VIEW, deepLinkUri.toUri())
                    intent.setPackage(packageName)
                    // Thêm flags để quay về main app và tạo lại task stack
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK or
                            Intent.FLAG_ACTIVITY_TASK_ON_HOME
                    startActivity(intent)
                    finish() // Đóng dialog nếu cần
                }else{
                    showToast(
                        message = getString(L10nR.string.postCallDialog_pleaseLogin)
                    )
                }
            }
        }
        val black = ContextCompat.getColor(this, android.R.color.black)
        binding.includeCall.ivIcon.setImageResource(R.drawable.ic_call_calling_call_log)
        binding.includeCall.ivIcon.setColorFilter(black, PorterDuff.Mode.SRC_IN)
        binding.includeMessage.ivIcon.setImageResource(R.drawable.chat)
        binding.includeMessage.ivIcon.setColorFilter(black, PorterDuff.Mode.SRC_IN)
        binding.includeSave.ivIcon.setImageResource(R.drawable.ic_add_contact_dial_pad)
        binding.includeSave.ivIcon.setColorFilter(black, PorterDuff.Mode.SRC_IN)
        binding.includeBlock.ivIcon.setImageResource(R.drawable.ic_block)
        binding.includeBlock.ivIcon.setColorFilter(black, PorterDuff.Mode.SRC_IN)
        binding.btnBlock.setOnClickListener {
            handleBlockButtonClick(callEndDetail?.phoneNumber)
        }

        binding.btnCall.setOnClickListener {
            handleCallButtonClick(callEndDetail?.phoneNumber)
        }
        
        binding.btnMessage.setOnClickListener {
            handleMessageButtonClick(callEndDetail?.phoneNumber)
        }
        
        binding.btnSave.setOnClickListener {
            handleSaveButtonClick(callEndDetail?.phoneNumber)
        }

        checkIsLogin()
        
        // Kiểm tra trạng thái chặn của số điện thoại
        checkBlockedStatus(callEndDetail?.phoneNumber)
        
        // Thêm swipe gesture để đóng dialog
        setupSwipeToDismiss()
        
        // Thêm animation xuất hiện từ dưới lên
        setupSlideUpAnimation()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // Dừng timer khi activity bị hủy
        handler.removeCallbacks(updateTimeRunnable)
        
        // Clear current instance khi dialog bị đóng
        if (currentInstance == this) {
            currentInstance = null
        }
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
        CallLog.Calls.INCOMING_TYPE -> getString(L10nR.string.postCallDialog_incomingCall)
        CallLog.Calls.OUTGOING_TYPE -> getString(L10nR.string.postCallDialog_outgoingCall)
        CallLog.Calls.MISSED_TYPE   -> getString(L10nR.string.postCallDialog_missedCall)
        CallLog.Calls.REJECTED_TYPE -> getString(L10nR.string.postCallDialog_rejectedCall)
        CallLog.Calls.BLOCKED_TYPE  -> getString(L10nR.string.postCallDialog_blockedCall)
        CallLog.Calls.VOICEMAIL_TYPE -> getString(L10nR.string.postCallDialog_voicemail)
        else -> getString(L10nR.string.postCallDialog_unknown)
    }
    
    /**
     * Cập nhật text hiển thị thời gian cuộc gọi
     */
    private fun updateCallTimeText() {
        val currentTime = System.currentTimeMillis()
        val timeDiff = currentTime - callEndTime
        
        val timeText = when {
            timeDiff < 60000 -> {
                val seconds = (timeDiff / 1000).toInt()
                getString(L10nR.string.postCallDialog_justFinished,seconds) // Dưới 1 phút
            }
            timeDiff < 3600000 -> {
                val minutes = (timeDiff / 60000).toInt()
                getString(L10nR.string.postCallDialog_minutesAgo, minutes)
            }
            timeDiff < 86400000 -> {
                val hours = (timeDiff / 3600000).toInt()
                getString(L10nR.string.postCallDialog_hoursAgo, hours)
            }
            else -> {
                val days = (timeDiff / 86400000).toInt()
                getString(L10nR.string.postCallDialog_daysAgo, days)
            }
        }
        
        binding.tvCallInfo.text = "$timeText"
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
            
            // Đóng dialog sau khi thực hiện gọi (trường hợp không cần chọn SIM)
            finish()
        } else {
            android.util.Log.w("PostCallDialog", "Phone number is blank or null")
            finish() // Đóng dialog nếu không có số điện thoại hợp lệ
        }
    }
    
    /**
     * Xử lý khi click nút tin nhắn
     */
    private fun handleMessageButtonClick(phoneNumber: String?) {
        if (phoneNumber?.isNotBlank() == true) {
            if(isLogin){
                try {
                    val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
                        data = "sms:$phoneNumber".toUri()
                    }
                    if(hasReadSmsPermission()){
                        val deepLinkUri = "vlo_app://${Destination.HomeContainer.path}/${phoneNumber}"
                        val messageIntent = Intent(Intent.ACTION_VIEW, deepLinkUri.toUri()).apply {
                            setPackage(packageName)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        startActivity(messageIntent)
                    }
                    else{
                        startActivity(smsIntent)
                    }
                    finish() // Đóng dialog sau khi mở tin nhắn
                } catch (e: Exception) {
                    // Fallback: mở ứng dụng tin nhắn mặc định
                    val smsIntent = Intent(Intent.ACTION_VIEW).apply {
                        data = "sms:$phoneNumber".toUri()
                    }
                    startActivity(smsIntent)
                    finish()
                }
            }else{
                showToast(
                    message = getString(L10nR.string.postCallDialog_pleaseLogin)
                )
            }
        }
    }
    
    /**
     * Xử lý khi click nút lưu danh bạ
     */
    private fun handleSaveButtonClick(phoneNumber: String?) {
        if (phoneNumber?.isNotBlank() ?: false) {
            if(isLogin){
                val deepLinkUri = "vlo_app://${Destination.AddContact.path}/${phoneNumber}/${true}"
                val intent = Intent(Intent.ACTION_VIEW, deepLinkUri.toUri())
                intent.setPackage(packageName)
                // Thêm flags để quay về main app và tạo lại task stack
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK or
                        Intent.FLAG_ACTIVITY_TASK_ON_HOME
                startActivity(intent)
                finish() // Đóng dialog sau khi mở màn hình thêm danh bạ
            }else{
                showToast(
                    message = getString(L10nR.string.postCallDialog_pleaseLogin)
                )
            }
        }
    }

    private fun checkIsLogin(){
        coroutineScope.launch {
            try {
                val userSetting = userSettingRepository.getUserSetting().firstOrNull()
                val sessionToken = userSetting?.sessionToken
                isLogin = sessionToken.isNullOrEmpty()==false
            }catch (e: Exception){
                isLogin = false
            }
        }

    }

    /**
     * Kiểm tra trạng thái chặn của số điện thoại
     */
    private fun checkBlockedStatus(phoneNumber: String?) {
        if (phoneNumber?.isNotBlank() == true) {
            coroutineScope.launch {
                try {
                    isPhoneNumberBlocked = blockedContactManager.isPhoneInBlock(phoneNumber)

                    // Cập nhật UI dựa trên trạng thái chặn
                    updateBlockButtonUI()
                } catch (e: Exception) {
                    // Mặc định là không bị chặn nếu có lỗi
                    isPhoneNumberBlocked = false
                    updateBlockButtonUI()
                }
            }
        }
    }
    
    /**
     * Cập nhật UI của nút block dựa trên trạng thái chặn
     */
    private fun updateBlockButtonUI() {
        if (isPhoneNumberBlocked) {
            binding.blockLabel.text = getString(L10nR.string.postCallDialog_unblock)
        } else {
            binding.blockLabel.text = getString(L10nR.string.postCallDialog_block)
        }
    }
    
    /**
     * Xử lý khi click nút chặn/bỏ chặn
     */
    private fun handleBlockButtonClick(phoneNumber: String?) {
        if (phoneNumber?.isNotBlank() == true) {
            if(isLogin){
                if (isPhoneNumberBlocked) {
                    // Nếu đã bị chặn, hiển thị dialog bỏ chặn
                    hidePostCallDialogAndShowUnblockDialog(phoneNumber)
                } else {
                    // Nếu chưa bị chặn, hiển thị dialog chặn
                    hidePostCallDialogAndShowBlockDialog(phoneNumber)
                }
            }else{
                showToast(
                    message = getString(L10nR.string.postCallDialog_pleaseLogin)
                )
            }
        }
    }
    
    /**
     * Thực hiện chặn số điện thoại
     */
    private fun blockPhoneNumber(phoneNumber: String) {
        // Lấy thông tin contact để có tên hiển thị
        val contactInfo = getContactInfo(phoneNumber)
        val contactName = contactInfo?.name ?: phoneNumber
        
        blockedContactManager.createBlockedContactFromPhone(
            coroutineScope = coroutineScope,
            phone = formatPhoneToE164(phoneNumber),
            name = contactName,
            onLoading = {
                // Có thể hiển thị loading indicator nếu cần
                android.util.Log.d("PostCallDialog", "Đang chặn số $phoneNumber...")
            },
            onSuccess = {
                android.util.Log.d("PostCallDialog", "Đã chặn thành công số $phoneNumber")
                // Hiển thị thông báo thành công
                showBlockSuccessMessage(phoneNumber)
                finish() // Đóng dialog sau khi chặn thành công
            },
            onError = { errorMessage ->
                android.util.Log.e("PostCallDialog", "Lỗi khi chặn số $phoneNumber: $errorMessage")
                // Hiển thị thông báo lỗi
                showBlockErrorMessage(errorMessage)
            }
        )
    }
    
    /**
     * Hiển thị thông báo chặn thành công
     */
    private fun showBlockSuccessMessage(phoneNumber: String) {
        try {
            val titleView = TextView(this).apply {
                text = getString(L10nR.string.postCallDialog_success)
                setPadding(48, 32, 48, 24)
                setTextColor(Color.BLACK)
                textSize = 20f
                setTypeface(null, Typeface.BOLD)
                setLineSpacing(2f, 1.1f)
                gravity = android.view.Gravity.CENTER
            }
            
            val messageView = TextView(this).apply {
                text = getString(L10nR.string.postCallDialog_blockedNumber, phoneNumber)
                setPadding(48, 24, 48, 32)
                setTextColor(Color.BLACK)
                textSize = 16f
                setTypeface(null, Typeface.NORMAL)
                setLineSpacing(4f, 1.2f)
                gravity = android.view.Gravity.CENTER
            }
            
            val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
                .setCustomTitle(titleView)
                .setView(messageView)
                .setPositiveButton(getString(L10nR.string.postCallDialog_ok), null)
                .create()

            // Nền trắng cho dialog
            dialog.setOnShowListener {
                dialog.window?.setBackgroundDrawableResource(android.R.color.white)
                dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                    ?.apply {
                        setTextColor(android.graphics.Color.BLACK)
                        textSize = 16f
                        setTypeface(null, android.graphics.Typeface.NORMAL)
                        setPadding(32, 16, 32, 16)
                    }
            }

            if (!isFinishing && !isDestroyed) {
                dialog.show()
            }
        } catch (e: Exception) {
            android.util.Log.e("PostCallDialog", "Error showing success message", e)
        }
    }
    
    /**
     * Hiển thị thông báo lỗi khi chặn
     */
    private fun showBlockErrorMessage(errorMessage: String) {
        try {
            val titleView = TextView(this).apply {
                text = getString(L10nR.string.postCallDialog_error)
                setPadding(48, 32, 48, 24)
                setTextColor(Color.BLACK)
                textSize = 20f
                setTypeface(null, Typeface.BOLD)
                setLineSpacing(2f, 1.1f)
                gravity = android.view.Gravity.CENTER
            }
            
            val messageView = TextView(this).apply {
                text = errorMessage
                setPadding(48, 24, 48, 32)
                setTextColor(Color.BLACK)
                textSize = 16f
                setTypeface(null, Typeface.NORMAL)
                setLineSpacing(4f, 1.2f)
                gravity = android.view.Gravity.CENTER
            }
            
            val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
                .setCustomTitle(titleView)
                .setView(messageView)
                .setPositiveButton(getString(L10nR.string.postCallDialog_ok), null)
                .create()

            // Nền trắng cho dialog
            dialog.setOnShowListener {
                dialog.window?.setBackgroundDrawableResource(android.R.color.white)
                dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                    ?.apply {
                        setTextColor(android.graphics.Color.BLACK)
                        textSize = 16f
                        setTypeface(null, android.graphics.Typeface.NORMAL)
                        setPadding(32, 16, 32, 16)
                    }
            }

            if (!isFinishing && !isDestroyed) {
                dialog.show()
            }
        } catch (e: Exception) {
            android.util.Log.e("PostCallDialog", "Error showing error message", e)
        }
    }
    
    /**
     * Lấy default SIM index từ SharedPreferences
     */
    private fun getDefaultSimIndex(): String? {
        return baseConfig.useMainSIM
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
     * Ẩn PostCallDialog và hiển thị dialog chặn
     */
    private fun hidePostCallDialogAndShowBlockDialog(phoneNumber: String) {
        android.util.Log.d("PostCallDialog", "hidePostCallDialogAndShowBlockDialog called")
        
        // Ẩn PostCallDialog với animation
        binding.root.animate()
            .alpha(0f)
            .scaleX(0.8f)
            .scaleY(0.8f)
            .setDuration(200)
            .withEndAction {
                // Sau khi ẩn xong, hiển thị dialog chặn
                showBlockConfirmationDialog(phoneNumber)
            }
            .start()
    }
    
    /**
     * Ẩn PostCallDialog và hiển thị dialog bỏ chặn
     */
    private fun hidePostCallDialogAndShowUnblockDialog(phoneNumber: String) {
        android.util.Log.d("PostCallDialog", "hidePostCallDialogAndShowUnblockDialog called")
        
        // Ẩn PostCallDialog với animation
        binding.root.animate()
            .alpha(0f)
            .scaleX(0.8f)
            .scaleY(0.8f)
            .setDuration(200)
            .withEndAction {
                showUnblockConfirmationDialog(phoneNumber)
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
                text = getString(L10nR.string.postCallDialog_selectSimToCall)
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
                    val selectedSim = SIMInfo(
                        id = which-1,
                        label = selectedSimInfo.label,
                        phoneNumber = selectedSimInfo.phoneNumber,
                        color = 1
                    )
                    CallUtils.callContactWithSelectedSim(this, phoneNumber, selectedSim)
                    finish()
                }
                .setNegativeButton(getString(L10nR.string.postCallDialog_cancel)) { dialog, _ ->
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
    
    /**
     * Hiển thị dialog xác nhận chặn với style giống dialog chọn SIM
     */
    private fun showBlockConfirmationDialog(phoneNumber: String) {
        android.util.Log.d("PostCallDialog", "showBlockConfirmationDialog called for $phoneNumber")

        try {
            val titleView = TextView(this).apply {
                text = getString(L10nR.string.postCallDialog_blockNumber)
                setPadding(48, 32, 48, 24)
                setTextColor(Color.BLACK)
                textSize = 20f
                setTypeface(null, Typeface.BOLD)
                setLineSpacing(2f, 1.1f)
                gravity = android.view.Gravity.CENTER
            }
            
            val messageView = TextView(this).apply {
                text = getString(L10nR.string.postCallDialog_confirmBlockNumber, phoneNumber)
                setPadding(48, 24, 48, 32)
                setTextColor(Color.BLACK)
                textSize = 16f
                setTypeface(null, Typeface.NORMAL)
                setLineSpacing(4f, 1.2f)
                gravity = android.view.Gravity.CENTER
            }
            
            val builder = androidx.appcompat.app.AlertDialog.Builder(this)
                .setCustomTitle(titleView)
                .setView(messageView)
                .setPositiveButton(getString(L10nR.string.postCallDialog_block)) { _, _ ->
                    android.util.Log.d("PostCallDialog", "Block confirmed for $phoneNumber")
                    blockPhoneNumber(phoneNumber)
                }
                .setNegativeButton(getString(L10nR.string.postCallDialog_cancel)) { dialog, _ ->
                    android.util.Log.d("PostCallDialog", "Block cancelled")
                    dialog.dismiss()
                    finish()
                }

            val dialog = builder.create()

            // Nền trắng cho dialog
            dialog.setOnShowListener {
                dialog.window?.setBackgroundDrawableResource(android.R.color.white)

                // Nút "Chặn" với style đẹp hơn
                dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                    ?.apply {
                        setTextColor(android.graphics.Color.RED)
                        textSize = 16f
                        setTypeface(null, android.graphics.Typeface.BOLD)
                        setPadding(32, 16, 32, 16)
                    }
                    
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
                android.util.Log.d("PostCallDialog", "Block confirmation dialog shown successfully")
            } else {
                android.util.Log.w("PostCallDialog", "Activity is finishing or destroyed, cannot show dialog")
            }
        } catch (e: Exception) {
            android.util.Log.e("PostCallDialog", "Error showing block confirmation dialog", e)
        }
    }
    
    /**
     * Hiển thị dialog xác nhận bỏ chặn với style giống dialog chọn SIM
     */
    private fun showUnblockConfirmationDialog(phoneNumber: String) {
        android.util.Log.d("PostCallDialog", "showUnblockConfirmationDialog called for $phoneNumber")

        try {
            val titleView = TextView(this).apply {
                text = getString(L10nR.string.postCallDialog_unblockNumber)
                setPadding(48, 32, 48, 24)
                setTextColor(Color.BLACK)
                textSize = 20f
                setTypeface(null, Typeface.BOLD)
                setLineSpacing(2f, 1.1f)
                gravity = android.view.Gravity.CENTER
            }
            
            val messageView = TextView(this).apply {
                text = getString(L10nR.string.postCallDialog_confirmUnblockNumber, phoneNumber)
                setPadding(48, 24, 48, 32)
                setTextColor(Color.BLACK)
                textSize = 16f
                setTypeface(null, Typeface.NORMAL)
                setLineSpacing(4f, 1.2f)
                gravity = android.view.Gravity.CENTER
            }
            
            val builder = androidx.appcompat.app.AlertDialog.Builder(this)
                .setCustomTitle(titleView)
                .setView(messageView)
                .setPositiveButton(getString(L10nR.string.postCallDialog_unblock)) { _, _ ->
                    android.util.Log.d("PostCallDialog", "Unblock confirmed for $phoneNumber")
                    unblockPhoneNumber(phoneNumber)
                }
                .setNegativeButton(getString(L10nR.string.postCallDialog_cancel)) { dialog, _ ->
                    android.util.Log.d("PostCallDialog", "Unblock cancelled")
                    dialog.dismiss()
                    finish()
                }

            val dialog = builder.create()

            // Nền trắng cho dialog
            dialog.setOnShowListener {
                dialog.window?.setBackgroundDrawableResource(android.R.color.white)

                // Nút "Bỏ chặn" với style đẹp hơn
                dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                    ?.apply {
                        setTextColor(android.graphics.Color.GREEN)
                        textSize = 16f
                        setTypeface(null, android.graphics.Typeface.BOLD)
                        setPadding(32, 16, 32, 16)
                    }
                    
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
                android.util.Log.d("PostCallDialog", "Unblock confirmation dialog shown successfully")
            } else {
                android.util.Log.w("PostCallDialog", "Activity is finishing or destroyed, cannot show dialog")
            }
        } catch (e: Exception) {
            android.util.Log.e("PostCallDialog", "Error showing unblock confirmation dialog", e)
        }
    }
    
    /**
     * Thực hiện bỏ chặn số điện thoại
     */
    private fun unblockPhoneNumber(phoneNumber: String) {
        blockedContactManager.removeBlockedContact(
            coroutineScope = coroutineScope,
            phone = phoneNumber,
            onLoading = {
                android.util.Log.d("PostCallDialog", "Đang bỏ chặn số $phoneNumber...")
            },
            onSuccess = {
                android.util.Log.d("PostCallDialog", "Đã bỏ chặn thành công số $phoneNumber")
                // Cập nhật trạng thái
                isPhoneNumberBlocked = false
                // Hiển thị thông báo thành công
                showUnblockSuccessMessage(phoneNumber)
                finish() // Đóng dialog sau khi bỏ chặn thành công
            },
            onError = { errorMessage ->
                android.util.Log.e("PostCallDialog", "Lỗi khi bỏ chặn số $phoneNumber: $errorMessage")
                // Hiển thị thông báo lỗi
                showUnblockErrorMessage(errorMessage)
            }
        )
    }
    
    /**
     * Hiển thị thông báo bỏ chặn thành công
     */
    private fun showUnblockSuccessMessage(phoneNumber: String) {
        try {
            val titleView = TextView(this).apply {
                text = getString(L10nR.string.postCallDialog_success)
                setPadding(48, 32, 48, 24)
                setTextColor(Color.BLACK)
                textSize = 20f
                setTypeface(null, Typeface.BOLD)
                setLineSpacing(2f, 1.1f)
                gravity = android.view.Gravity.CENTER
            }
            
            val messageView = TextView(this).apply {
                text = getString(L10nR.string.postCallDialog_unblockedNumber, phoneNumber)
                setPadding(48, 24, 48, 32)
                setTextColor(Color.BLACK)
                textSize = 16f
                setTypeface(null, Typeface.NORMAL)
                setLineSpacing(4f, 1.2f)
                gravity = android.view.Gravity.CENTER
            }
            
            val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
                .setCustomTitle(titleView)
                .setView(messageView)
                .setPositiveButton(getString(L10nR.string.postCallDialog_ok), null)
                .create()

            // Nền trắng cho dialog
            dialog.setOnShowListener {
                dialog.window?.setBackgroundDrawableResource(android.R.color.white)
                dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                    ?.apply {
                        setTextColor(android.graphics.Color.BLACK)
                        textSize = 16f
                        setTypeface(null, android.graphics.Typeface.NORMAL)
                        setPadding(32, 16, 32, 16)
                    }
            }

            if (!isFinishing && !isDestroyed) {
                dialog.show()
            }
        } catch (e: Exception) {
            android.util.Log.e("PostCallDialog", "Error showing unblock success message", e)
        }
    }
    
    /**
     * Hiển thị thông báo lỗi khi bỏ chặn
     */
    private fun showUnblockErrorMessage(errorMessage: String) {
        try {
            val titleView = TextView(this).apply {
                text = getString(L10nR.string.postCallDialog_error)
                setPadding(48, 32, 48, 24)
                setTextColor(Color.BLACK)
                textSize = 20f
                setTypeface(null, Typeface.BOLD)
                setLineSpacing(2f, 1.1f)
                gravity = android.view.Gravity.CENTER
            }
            
            val messageView = TextView(this).apply {
                text = errorMessage
                setPadding(48, 24, 48, 32)
                setTextColor(Color.BLACK)
                textSize = 16f
                setTypeface(null, Typeface.NORMAL)
                setLineSpacing(4f, 1.2f)
                gravity = android.view.Gravity.CENTER
            }
            
            val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
                .setCustomTitle(titleView)
                .setView(messageView)
                .setPositiveButton(getString(L10nR.string.postCallDialog_ok), null)
                .create()

            // Nền trắng cho dialog
            dialog.setOnShowListener {
                dialog.window?.setBackgroundDrawableResource(android.R.color.white)
                dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                    ?.apply {
                        setTextColor(android.graphics.Color.BLACK)
                        textSize = 16f
                        setTypeface(null, android.graphics.Typeface.NORMAL)
                        setPadding(32, 16, 32, 16)
                    }
            }

            if (!isFinishing && !isDestroyed) {
                dialog.show()
            }
        } catch (e: Exception) {
            android.util.Log.e("PostCallDialog", "Error showing unblock error message", e)
        }
    }

}