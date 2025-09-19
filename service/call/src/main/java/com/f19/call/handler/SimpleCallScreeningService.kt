package com.f19.call.handler

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService
import android.telephony.SubscriptionManager
import android.util.Log
import android.widget.TextView
import androidx.annotation.RequiresApi
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getContactInfo
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.extensions.isDefaultDialer
import com.f19.call.extensions.isNumberBlocked
import com.f19.call.extensions.normalizePhoneNumber
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.call.extensions.userSettingVlo
import com.f19.call.helpers.SimpleContactsHelper
import com.f19.call.helpers.SpamHelper
import com.f19.call.helpers.SpamHelperProvider
import com.f19.call.helpers.TTSHelper
import com.f19.designsystem.R
import com.f19.model.BlockContact
import com.f19.call.activity.post_call_dialog.PostCallDialogActivity
import com.f19.call.activity.spam_call_dialog.SpamCallDialogActivity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

@RequiresApi(Build.VERSION_CODES.N)
class SimpleCallScreeningService : CallScreeningService() {

    private val incomingCallAlert = IncomingCallAlert()
    private val blockedCallNotificationManager by lazy { BlockedCallNotificationManager(this) }
    private var ttsHelper: TTSHelper? = null

    override fun onScreenCall(callDetails: Call.Details) {
        val number = callDetails.handle?.schemeSpecificPart
        
        // Đóng tất cả dialog cũ ngay khi có cuộc gọi mới (đến hoặc đi)
        android.util.Log.d("SimpleCallScreening", "Call detected - closing any existing dialogs")
        IncomingCallAlert.closeCurrentDialog()
        PostCallDialogActivity.closeCurrentDialog()
        SpamCallDialogActivity.closeCurrentDialog()
        
        // Khởi tạo TTS Helper nếu chưa có
        if (ttsHelper == null) {
            ttsHelper = TTSHelper(this)
            android.util.Log.d("TTS", "TTSHelper initialized")
        }
        // Early return nếu không có số
        if (number.isNullOrEmpty()) {
            handleHiddenNumber(callDetails)
            return
        }
        
        // Priority 1: Check blocked numbers (nhanh nhất)
        if (isNumberBlocked(number.normalizePhoneNumber())) {
            // Hiển thị thông báo cuộc gọi bị chặn
            blockedCallNotificationManager.showBlockedCallNotification(
                phoneNumber = number,
                reason = "Số đã bị chặn"
            )
            Log.d("SimpleCallScreening", "Bị chặn r")
            respondToCall(callDetails, isBlocked = true)
            return
        }
        
        // Parse và standardize số điện thoại (auto-detect country)
        val standardizedNumber = number.toStandardPhoneNumber()

        startPhoneStateService(this,standardizedNumber)
        Log.d("SpamHelper", "Number receive: ${number.normalizePhoneNumber()}")

        // Priority 2: Check spam (sync - nhanh nhất với API support)
        val spamResult = SpamHelperProvider.createWithApi(this).checkSpamSync(number.normalizePhoneNumber(),number)

        when {
            // Nếu là spam -> Block ngay
            spamResult.isBlocked -> {
                val isScreenLocked = (getSystemService(KEYGUARD_SERVICE) as KeyguardManager).isDeviceLocked
                showDialog(callDetails, isScreenLocked, true, spamResult.blockContact)
                // Hiển thị thông báo cuộc gọi spam bị chặn
                blockedCallNotificationManager.showBlockedCallNotification(
                    phoneNumber = standardizedNumber,
                    blockContact = spamResult.blockContact,
                    reason = "Cuộc gọi spam"
                )
                respondToCall(callDetails, isBlocked = true)
            }

            // Nếu có thông tin blockContact nhưng không bị chặn -> Hiển thị thông tin
            spamResult.blockContact != null -> {
                val isScreenLocked = (getSystemService(KEYGUARD_SERVICE) as KeyguardManager).isDeviceLocked
                showDialog(callDetails, isScreenLocked, false, spamResult.blockContact)
                // Đọc tên người gọi (có thông tin từ API)
                voiceNotiCall(standardizedNumber, spamResult.blockContact)
                respondToCall(callDetails, isBlocked = false)
            }

            // Priority 3: Check unknown numbers (nếu enabled)
            baseConfig.blockUnknownNumbers -> {
                checkIsKnownContactFast(number) { isKnownContact ->
                    if (!isKnownContact) {
                        // Hiển thị thông báo cuộc gọi không xác định bị chặn
                        blockedCallNotificationManager.showBlockedCallNotificationForUnknown(number)
                        respondToCall(callDetails, isBlocked = true)
                    } else {
                        allowCall(callDetails, false, number)
                    }
                }
            }
            
            // Priority 4: Allow call
            else -> {
                allowCall(callDetails, false, standardizedNumber)
            }
        }
    }


         /**
      * Check nhanh xem số có phải contact đã biết không (với callback)
      */
     private fun checkIsKnownContactFast(number: String, callback: (Boolean) -> Unit) {
         try {
             val simpleContactsHelper = SimpleContactsHelper(this)
             val privateCursor = getMyContactsCursor(favoritesOnly = false, withPhoneNumbersOnly = true)
             simpleContactsHelper.exists(number, privateCursor) { exists ->
                 callback(exists)
             }
         } catch (e: Exception) {
             callback(false) // Default allow nếu có lỗi
         }
     }
    
         /**
      * Handle hidden number calls
      */
     private fun handleHiddenNumber(callDetails: Call.Details) {
         if (baseConfig.blockHiddenNumbers) {
             val isScreenLocked = (getSystemService(KEYGUARD_SERVICE) as KeyguardManager).isDeviceLocked
             showDialog(callDetails, isScreenLocked, false, null)
             // Hiển thị thông báo cuộc gọi ẩn danh bị chặn
             blockedCallNotificationManager.showBlockedCallNotificationForHiddenNumber()
             respondToCall(callDetails, isBlocked = true)
         } else {
             allowCall(callDetails, false, null)
         }
     }
     
     /**
      * Allow call với minimal processing
      */
     private fun allowCall(callDetails: Call.Details, isSpamCall: Boolean, phoneNumber: String? = null) {
         val isScreenLocked = (getSystemService(KEYGUARD_SERVICE) as KeyguardManager).isDeviceLocked
         showDialog(callDetails, isScreenLocked, isSpamCall, null)
         
         // Đọc tên người gọi nếu có số điện thoại
         phoneNumber?.let { phone ->
             voiceNotiCall(phone)
         }
         
         respondToCall(callDetails, isBlocked = false)
    }


    private fun showDialog(callDetails: Call.Details, isLockScreen: Boolean, isSpamCall: Boolean, blockContact: BlockContact?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q&&!this.isDefaultDialer()) {
            if ((callDetails.callDirection == Call.Details.DIRECTION_INCOMING ||callDetails.callDirection == Call.Details.DIRECTION_OUTGOING) && !isLockScreen) {
                val phoneNumber = callDetails.handle.schemeSpecificPart
                val accountHandle = callDetails.accountHandle   // <-- đúng tên thuộc tính

                // (Tuỳ chọn) Lấy slot SIM nếu cần:
                val subId = accountHandle?.id?.toIntOrNull()
                val slotIndex = subId?.let { SubscriptionManager.getSlotIndex(it) }?:0
                phoneNumber?.let {
                    incomingCallAlert.showWindow(this, it, isSpamCall, blockContact,slotIndex.toString())
                }
            }
        }
    }


    private fun startPhoneStateService(context: Context,phoneNumber: String) {
        try {
            val intent = Intent(context, PhoneStateService::class.java).apply {
                action = "START_PHONE_STATE_MONITORING"
                putExtra("EXTRA_PHONE_NUMBER", phoneNumber)
            }
            context.startService(intent)
        } catch (e: Exception) {
            Log.e("SimpleCallScreening", "Failed to start PhoneStateService", e)
        }
    }

    private fun voiceNotiCall(phoneNumber: String, blockContact: BlockContact? = null) {
        try {
            val upsertUserSetting = this.userSettingVlo.getUserSetting()
            // Kiểm tra setting có cho phép đọc tên người gọi không
            val isCallAnnouncementEnabled = runBlocking { 
                upsertUserSetting.first()?.voiceIncomingCall ?: true 
            }

            // Chỉ tiếp tục TTS nếu setting cho phép
            if (isCallAnnouncementEnabled) {
                // Lấy tên thực tế để đọc (ưu tiên theo thứ tự hiển thị)
                val displayedName = when {
                    // Nếu có blockContact với tên (ưu tiên cao nhất - từ API)
                    blockContact?.name != null && blockContact.name != phoneNumber -> {
                        blockContact.name
                    }
                    // Kiểm tra trong danh bạ
                    else -> {
                        getContactName(phoneNumber) ?: phoneNumber // Fallback về số điện thoại
                    }
                }

                 android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    val isTTSReady = ttsHelper?.isTTSReady() == true

                    if (isTTSReady) {
                        if (displayedName != null && displayedName.isNotEmpty()) {
                            ttsHelper?.speakCallerName(displayedName, phoneNumber)
                        } else {
                        }
                    } else {
                        // TTS chưa sẵn sàng, nhưng sẽ được queue trong TTSHelper
                        if (displayedName != null && displayedName.isNotEmpty()) {
                            ttsHelper?.speakCallerName(displayedName, phoneNumber)
                        } else {
                        }
                    }
                }, 1000) // Tăng delay lên 1 giây để TTS có thời gian khởi tạo
            }
        } catch (e: Exception) {
            android.util.Log.e("TTS", "Error in voiceNotiCall", e)
        }
    }

    /**
     * Lấy tên liên hệ từ số điện thoại
     */
    private fun getContactName(phoneNumber: String): String? {
        return try {
            
            // Sử dụng getContactInfo để lấy thông tin liên hệ
            val dataPhoneInContact = this.getContactInfo(phoneNumber)
            
            val contactName = dataPhoneInContact?.name
            
            return contactName
        } catch (e: Exception) {
            null
        }
    }

    private fun respondToCall(callDetails: Call.Details, isBlocked: Boolean) {
        val response = CallResponse.Builder()
            .setDisallowCall(isBlocked)
            .setRejectCall(isBlocked)
            .setSkipCallLog(isBlocked)
            .setSkipNotification(isBlocked)
            .build()

        respondToCall(callDetails, response)
    }
}
