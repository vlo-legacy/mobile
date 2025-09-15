package com.f19.call.handler

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService
import android.telephony.SubscriptionManager
import android.util.Log
import androidx.annotation.RequiresApi
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.extensions.isDefaultDialer
import com.f19.call.extensions.isNumberBlocked
import com.f19.call.extensions.normalizePhoneNumber
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.call.helpers.SimpleContactsHelper
import com.f19.call.helpers.SpamHelper
import com.f19.call.helpers.SpamHelperProvider
import com.f19.model.BlockContact

@RequiresApi(Build.VERSION_CODES.N)
class SimpleCallScreeningService : CallScreeningService() {

    private val incomingCallAlert = IncomingCallAlert()

    override fun onScreenCall(callDetails: Call.Details) {
        val number = callDetails.handle?.schemeSpecificPart

        // Early return nếu không có số
        if (number.isNullOrEmpty()) {
            handleHiddenNumber(callDetails)
            return
        }
        
        // Priority 1: Check blocked numbers (nhanh nhất)
        if (isNumberBlocked(number.normalizePhoneNumber())) {
            respondToCall(callDetails, isBlocked = true)
            return
        }
        
        // Parse và standardize số điện thoại (auto-detect country)
        val standardizedNumber = number.toStandardPhoneNumber()

        startPhoneStateService(this,standardizedNumber)
        
        // Priority 2: Check spam (sync - nhanh nhất với API support)
        val spamResult = SpamHelperProvider.createWithApi(this).checkSpamSync(standardizedNumber,number)

        when {
            // Nếu là spam -> Block ngay
            spamResult.isBlocked -> {
                val isScreenLocked = (getSystemService(KEYGUARD_SERVICE) as KeyguardManager).isDeviceLocked
                showDialog(callDetails, isScreenLocked, true, spamResult.blockContact)
                respondToCall(callDetails, isBlocked = true)
            }

            // Nếu có thông tin blockContact nhưng không bị chặn -> Hiển thị thông tin
            spamResult.blockContact != null -> {
                val isScreenLocked = (getSystemService(KEYGUARD_SERVICE) as KeyguardManager).isDeviceLocked
                showDialog(callDetails, isScreenLocked, false, spamResult.blockContact)
                respondToCall(callDetails, isBlocked = false)
            }

            // Priority 3: Check unknown numbers (nếu enabled)
            baseConfig.blockUnknownNumbers -> {
                checkIsKnownContactFast(number) { isKnownContact ->
                    if (!isKnownContact) {
                        respondToCall(callDetails, isBlocked = true)
                    } else {
                        allowCall(callDetails, false)
                    }
                }
            }
            
            // Priority 4: Allow call
            else -> {
                allowCall(callDetails, false)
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
             respondToCall(callDetails, isBlocked = true)
         } else {
             allowCall(callDetails, false)
         }
     }
     
     /**
      * Allow call với minimal processing
      */
     private fun allowCall(callDetails: Call.Details, isSpamCall: Boolean) {
         val isScreenLocked = (getSystemService(KEYGUARD_SERVICE) as KeyguardManager).isDeviceLocked
         showDialog(callDetails, isScreenLocked, isSpamCall, null)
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
