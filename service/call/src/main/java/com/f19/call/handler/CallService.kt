package com.f19.call.handler

import android.app.KeyguardManager
import android.content.Context
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService
import android.util.Log
import com.f19.call.activity.call.CallActivity
import com.f19.call.activity.post_call_dialog.PostCallDialogActivity
import com.f19.call.activity.spam_call_dialog.SpamCallDialogActivity
import com.f19.call.extensions.config
import com.f19.call.extensions.getUserSetting
import com.f19.call.extensions.isOutgoing
import com.f19.call.extensions.powerManager
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.call.helpers.CallManager
import com.f19.call.helpers.NoCall
import com.f19.call.helpers.SpamHelper
import com.f19.call.helpers.SpamHelperProvider
import com.f19.call.model.Events
import org.greenrobot.eventbus.EventBus

class CallService : InCallService() {

    private val callNotificationManager by lazy { CallNotificationManager(this) }

    private val callListener = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) {
            super.onStateChanged(call, state)
            if (state == Call.STATE_DISCONNECTED || state == Call.STATE_DISCONNECTING) {
                callNotificationManager.cancelNotification()
            } else {
                callNotificationManager.setupNotification()
            }
        }
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        CallManager.onCallAdded(call)
        CallManager.inCallService = this
        call.registerCallback(callListener)

        val isScreenLocked = (getSystemService(KEYGUARD_SERVICE) as KeyguardManager).isDeviceLocked
        
        // Kiểm tra setting có cho phép full screen không
        val isFullScreenCallEnabled = getUserSetting()?.isFullScreenCallEnabled ?: true
        
        // Luôn mở CallActivity full screen cho cuộc gọi đến (nếu setting cho phép)
        if (call.isOutgoing()) {
            // Cuộc gọi đi: chỉ hiển thị notification
            callNotificationManager.setupNotification()
        } else {
            // Cuộc gọi đến: kiểm tra setting để quyết định có full screen hay không
            if (isFullScreenCallEnabled) {
                // Setting cho phép: mở full screen
                try {
                    callNotificationManager.setupNotification(true)
                    startActivity(CallActivity.getStartIntent(this))
                } catch (e: Exception) {
                    // Fallback: hiển thị notification nếu không thể mở activity
                    callNotificationManager.setupNotification()
                }
            } else {
                // Setting không cho phép: chỉ hiển thị notification
                callNotificationManager.setupNotification()
            }
        }
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        call.unregisterCallback(callListener)
        val wasPrimaryCall = call == CallManager.getPrimaryCall()
        CallManager.onCallRemoved(call)
        if (CallManager.getPhoneState() == NoCall) {
            CallManager.inCallService = null
            callNotificationManager.cancelNotification()
            val number = call.details
                .handle
                .schemeSpecificPart
                .orEmpty()
            val standardizedNumber = number.toStandardPhoneNumber()

            val spamResult = SpamHelperProvider.createWithApi(this).checkSpamSync(standardizedNumber)
            if(spamResult.isSpam){
                startActivity(SpamCallDialogActivity.getStartIntent(this,spamResult))
            }else{
                startActivity(PostCallDialogActivity.getStartIntent(this,number))
            }
        } else {
            callNotificationManager.setupNotification()
            if (wasPrimaryCall) {
                startActivity(CallActivity.getStartIntent(this))
            }
        }

        EventBus.getDefault().post(Events.RefreshCallLog)
    }

    override fun onCallAudioStateChanged(audioState: CallAudioState?) {
        super.onCallAudioStateChanged(audioState)
        if (audioState != null) {
//            CallManager.onAudioStateChanged(audioState)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        callNotificationManager.cancelNotification()
    }
}