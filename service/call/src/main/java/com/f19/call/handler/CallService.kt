package com.f19.call.handler

import android.os.Build
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService
import androidx.annotation.RequiresApi
import com.f19.call.activity.call.CallActivity
import com.f19.call.activity.post_call_dialog.PostCallDialogActivity
import com.f19.call.activity.spam_call_dialog.SpamCallDialogActivity
import com.f19.call.extensions.getCarrierNameForCall
import com.f19.call.extensions.getLastCallEndTime
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.call.helpers.CallManager
import com.f19.call.helpers.NoCall
import com.f19.call.helpers.SpamHelperProvider
import com.f19.call.model.CallEndDetail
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

//        val isScreenLocked = (getSystemService(KEYGUARD_SERVICE) as KeyguardManager).isDeviceLocked
//        if (!powerManager.isInteractive || call.isOutgoing() || isScreenLocked || config.alwaysShowFullscreen) {
//            try {
//                callNotificationManager.setupNotification(true)
//                startActivity(CallActivity.getStartIntent(this))
//            } catch (e: Exception) {
//                // seems like startActivity can throw AndroidRuntimeException and ActivityNotFoundException, not yet sure when and why, lets show a notification
//                callNotificationManager.setupNotification()
//            }
//        } else {
//            callNotificationManager.setupNotification()
//        }
        try {
            callNotificationManager.setupNotification(true)
            startActivity(CallActivity.getStartIntent(this))
        } catch (e: Exception) {
            // seems like startActivity can throw AndroidRuntimeException and ActivityNotFoundException, not yet sure when and why, lets show a notification
            callNotificationManager.setupNotification()
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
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

            val spamResult =
                SpamHelperProvider.createWithApi(this).checkSpamSync(standardizedNumber, number)
            if (spamResult.isSpam) {
                startActivity(SpamCallDialogActivity.getStartIntent(this, spamResult))
            } else {
                startActivity(
                    PostCallDialogActivity.getStartIntent(
                        this,
                        CallEndDetail(
                            isVloAccount = false,
                            incomingCallSIM = this.getCarrierNameForCall(call),
                            phoneNumber = number
                        )
                    )
                )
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
            CallManager.onAudioStateChanged(audioState)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        callNotificationManager.cancelNotification()
    }
}


