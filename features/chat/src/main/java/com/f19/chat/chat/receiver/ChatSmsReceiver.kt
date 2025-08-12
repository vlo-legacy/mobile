package com.f19.chat.chat.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.provider.Telephony
import android.util.Log
import com.f19.chat.chat.model.ChatEvents
import org.greenrobot.eventbus.EventBus

class ChatSmsReceiver : BroadcastReceiver() {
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

            Log.d("ChatSmsReceiver", "Received SMS from: $address, body: $body")

            messages.forEach {
                address = it.originatingAddress ?: ""
                body += it.messageBody
                date = System.currentTimeMillis()
                threadId = getThreadId(context, address)
            }

            // Post event để refresh messages
            Handler(Looper.getMainLooper()).post {
                try {
                    EventBus.getDefault().post(ChatEvents.RefreshMessages())
                    Log.d("ChatSmsReceiver", "Posted RefreshMessages event")
                } catch (e: Exception) {
                    Log.e("ChatSmsReceiver", "Error posting RefreshMessages event", e)
                }
            }

        } catch (e: Exception) {
            Log.e("ChatSmsReceiver", "Error processing received SMS", e)
        }
    }

    private fun getThreadId(context: Context, address: String): Long {
        // TODO: Implement getThreadId logic
        return 0L
    }
}
