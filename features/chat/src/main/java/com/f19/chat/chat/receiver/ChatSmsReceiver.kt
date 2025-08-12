package com.f19.chat.chat.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Telephony
import android.util.Log
import com.f19.chat.chat.event.ChatEvent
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
                    EventBus.getDefault().post(ChatEvent.RefreshMessages)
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
        try {
            // Sử dụng content://mms-sms/conversations để lấy thread ID
            // Không thể query trực tiếp bằng ADDRESS, cần sử dụng cách khác
            val uri = Uri.parse("content://mms-sms/conversations")
            val projection = arrayOf(Telephony.Threads._ID)
            
            // Không có selection vì cần lấy tất cả conversations
            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                while (cursor.moveToNext()) {
                    val threadIdIndex = cursor.getColumnIndex(Telephony.Threads._ID)
                    if (threadIdIndex >= 0) {
                        val threadId = cursor.getLong(threadIdIndex)
                        
                        // Kiểm tra xem thread này có chứa address không
                        if (isAddressInThread(context, threadId, address)) {
                            return threadId
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("ChatSmsReceiver", "Error getting thread ID for address: $address", e)
        }
        return 0L
    }
    
    private fun isAddressInThread(context: Context, threadId: Long, address: String): Boolean {
        try {
            // Kiểm tra xem thread có chứa SMS với address này không
            val uri = Uri.parse("content://mms-sms/conversations/$threadId")
            val projection = arrayOf(Telephony.Sms.ADDRESS)
            val selection = "${Telephony.Sms.ADDRESS} = ?"
            val selectionArgs = arrayOf(address)
            
            context.contentResolver.query(uri, projection, selection, selectionArgs, null)?.use { cursor ->
                return cursor.count > 0
            }
        } catch (e: Exception) {
            Log.e("ChatSmsReceiver", "Error checking if address is in thread: $address", e)
        }
        return false
    }
}
