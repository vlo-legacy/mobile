package com.f19.chat.message.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.f19.common.Events
import org.greenrobot.eventbus.EventBus

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return
        
        when (intent.action) {
            Telephony.Sms.Intents.SMS_RECEIVED_ACTION -> {
                // Khi có tin nhắn mới đến, gửi RefreshMessages event
                EventBus.getDefault().post(Events.RefreshMessages())
            }
        }
    }
} 