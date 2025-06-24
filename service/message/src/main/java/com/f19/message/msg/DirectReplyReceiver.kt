package com.f19.message.msg

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.RemoteInput

class DirectReplyReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "com.f19.message.msg.action.reply") {
            val replyText = RemoteInput.getResultsFromIntent(intent)?.getCharSequence("key_text_reply")
            val number = intent.getStringExtra("number")
            if (replyText != null && number != null) {
                Log.d("DirectReplyReceiver", "Reply to $number: $replyText")
                val smsManager = android.telephony.SmsManager.getDefault()
                smsManager.sendTextMessage(number, null, replyText.toString(), null, null)
            }
        }
    }
}