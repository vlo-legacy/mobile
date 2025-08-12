package com.f19.chat.message2.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.provider.Telephony
import android.util.Log
import com.f19.chat.message2.model.Events
import org.greenrobot.eventbus.EventBus

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        try {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            var address = ""
            var body = ""
            var date = 0L
            var threadId = 0L
            val type = Telephony.Sms.MESSAGE_TYPE_INBOX
            val read = 0
            val subscriptionId = intent.getIntExtra("subscription", -1)

            Log.d("SmsReceiver", "Received SMS from: $address, body: $body")

            messages.forEach {
                address = it.originatingAddress ?: ""
                body += it.messageBody
                date = System.currentTimeMillis()
                threadId = getThreadId(context, address)
            }

            // Post event để refresh messages
            Handler(Looper.getMainLooper()).post {
                try {
                    EventBus.getDefault().post(Events.RefreshMessages())
                    Log.d("SmsReceiver", "Posted RefreshMessages event")
                } catch (e: Exception) {
                    Log.e("SmsReceiver", "Error posting RefreshMessages event", e)
                }
            }

        } catch (e: Exception) {
            Log.e("SmsReceiver", "Error processing received SMS", e)
        }
    }

    private fun getThreadId(context: Context, address: String): Long {
        // TODO: Implement getThreadId logic
        return 0L
    }
}
