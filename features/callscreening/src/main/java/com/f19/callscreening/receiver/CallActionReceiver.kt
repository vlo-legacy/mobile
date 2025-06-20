package com.f19.callscreening.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.f19.callscreening.activity.call.CallActivity
import com.f19.callscreening.helpers.ACCEPT_CALL
import com.f19.callscreening.helpers.CallManager
import com.f19.callscreening.helpers.DECLINE_CALL

//import org.fossify.phone.activities.CallActivity
//import org.fossify.phone.helpers.ACCEPT_CALL
//import org.fossify.phone.helpers.CallManager
//import org.fossify.phone.helpers.DECLINE_CALL

class CallActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACCEPT_CALL -> {
                context.startActivity(CallActivity.getStartIntent(context))
                CallManager.accept()
            }

            DECLINE_CALL -> CallManager.reject()
        }
    }
}