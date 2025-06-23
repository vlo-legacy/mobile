package com.f19.call.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.f19.call.activity.call.CallActivity
import com.f19.call.helpers.ACCEPT_CALL
import com.f19.call.helpers.CallManager
import com.f19.call.helpers.DECLINE_CALL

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