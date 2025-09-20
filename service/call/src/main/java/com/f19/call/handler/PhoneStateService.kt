package com.f19.call.handler

import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.telephony.PhoneStateListener
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager
import android.util.Log
import com.f19.call.activity.post_call_dialog.PostCallDialogActivity
import com.f19.call.activity.spam_call_dialog.SpamCallDialogActivity
import com.f19.call.extensions.getCarrierNameForCall
import com.f19.call.extensions.getSimLabelForLastIncomingCall
import com.f19.call.extensions.isDefaultDialer
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.call.model.CallEndDetail
import com.f19.call.handler.IncomingCallAlert
import com.f19.call.helpers.SpamHelper

class PhoneStateService : Service() {

    companion object {
        private const val TAG = "PhoneStateService"
    }

    private lateinit var telephony: TelephonyManager
    private var callback31: TelephonyCallback? = null
    private var listenerLegacy: PhoneStateListener? = null
    private var lastCallState = TelephonyManager.CALL_STATE_IDLE
    private var phoneNumber: String? = null
    private var isCallInProgress = false
    private var hasCallStateChanged = false
    private var isListenerInitialized = false

    override fun onCreate() {
        super.onCreate()
        telephony = getSystemService(TelephonyManager::class.java)
        initializeCurrentCallState()
        registerCallStateListener()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        phoneNumber = intent?.getStringExtra("EXTRA_PHONE_NUMBER")
        return START_STICKY
    }

    private fun getStateString(state: Int): String {
        return when (state) {
            TelephonyManager.CALL_STATE_IDLE -> "IDLE"
            TelephonyManager.CALL_STATE_RINGING -> "RINGING"
            TelephonyManager.CALL_STATE_OFFHOOK -> "OFFHOOK"
            else -> "UNKNOWN($state)"
        }
    }

    private fun initializeCurrentCallState() {
        try {
            val currentCallState = telephony.callState
            lastCallState = currentCallState
            isCallInProgress = currentCallState != TelephonyManager.CALL_STATE_IDLE
            
            Log.d(TAG, "Service khởi tạo - trạng thái hiện tại: ${getStateString(currentCallState)}")
        } catch (e: SecurityException) {
            Log.e(TAG, "Không có quyền READ_PHONE_STATE", e)
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi khi kiểm tra trạng thái cuộc gọi hiện tại", e)
        }
    }

    private fun handleCallStateChange(state: Int, incomingNumber: String? = null) {
        if (!isListenerInitialized) {
            isListenerInitialized = true
            Log.d(TAG, "Bỏ qua callback đầu tiên: state = ${getStateString(state)}")
            return
        }

        if (lastCallState == state) return

        Log.d(TAG, "Thay đổi trạng thái: ${getStateString(lastCallState)} -> ${getStateString(state)}")
        hasCallStateChanged = true

        when (state) {
            TelephonyManager.CALL_STATE_RINGING -> {
                // Có cuộc gọi mới đến - đóng tất cả dialog cũ nếu có
                Log.d(TAG, "New call ringing - closing any existing dialogs")
                PostCallDialogActivity.closeCurrentDialog()
                SpamCallDialogActivity.closeCurrentDialog()
                isCallInProgress = true
            }
            TelephonyManager.CALL_STATE_OFFHOOK -> {
                isCallInProgress = true
            }
            TelephonyManager.CALL_STATE_IDLE -> {
                if (isCallInProgress && hasCallStateChanged) {
                    onCallEnded(incomingNumber ?: phoneNumber)
                    isCallInProgress = false
                }
            }
        }
        lastCallState = state
    }

    private fun registerCallStateListener() {
        if (Build.VERSION.SDK_INT >= 31) {
            callback31 = object : TelephonyCallback(), TelephonyCallback.CallStateListener {
                override fun onCallStateChanged(state: Int) {
                    handleCallStateChange(state)
                }
            }
            telephony.registerTelephonyCallback(mainExecutor, callback31 as TelephonyCallback)
        } else {
            listenerLegacy = object : PhoneStateListener() {
                override fun onCallStateChanged(state: Int, incomingNumber: String?) {
                    handleCallStateChange(state, incomingNumber)
                }
            }
            @Suppress("DEPRECATION")
            telephony.listen(listenerLegacy, PhoneStateListener.LISTEN_CALL_STATE)
        }
    }

    private fun onCallEnded(incomingNumber: String?) {
        Log.d(TAG, "Cuộc gọi kết thúc - hiển thị dialog")
        if(!isDefaultDialer()){
            showPostCallDialog(incomingNumber)
        }
        hasCallStateChanged = false
        stopSelf()
    }

    private fun showPostCallDialog(phoneNumber: String?) {
        try {

            val standardizedNumber = phoneNumber?.toStandardPhoneNumber()

            val spamResult = SpamHelper(this).checkSpamSync(standardizedNumber?:"",phoneNumber?:"")

            if(spamResult.isSpam){
                IncomingCallAlert.closeCurrentDialog()
                startActivity(SpamCallDialogActivity.getStartIntent(this,spamResult))
            }else{
                // Đóng tất cả dialog cũ trước khi hiển thị PostCallDialog
                IncomingCallAlert.closeCurrentDialog()
                SpamCallDialogActivity.closeCurrentDialog()

                var isVloAccount=false
                var callName: String? = null
                if(spamResult.blockContact!=null){
                    isVloAccount= spamResult.blockContact.userId?.isNotEmpty() == true
                    callName =if(spamResult.blockContact.name!=null){spamResult.blockContact.name}else{null}
                }
                startActivity(
                    PostCallDialogActivity.getStartIntent(
                        this,
                        CallEndDetail(
                            isVloAccount = isVloAccount,
                            incomingCallSIM = this.getSimLabelForLastIncomingCall(),
                            phoneNumber = phoneNumber,
                            callName =callName,
                            avatar = spamResult.blockContact?.avatar?:""
                        )
                    )
                )

            }
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi khi hiển thị PostCallDialog", e)
        }
    }

    override fun onDestroy() {
        if (Build.VERSION.SDK_INT >= 31) {
            callback31?.let { telephony.unregisterTelephonyCallback(it) }
        } else {
            @Suppress("DEPRECATION")
            telephony.listen(listenerLegacy, PhoneStateListener.LISTEN_NONE)
        }
        
        isListenerInitialized = false
        hasCallStateChanged = false
        super.onDestroy()
    }

    override fun onBind(p0: Intent?) = null
}
