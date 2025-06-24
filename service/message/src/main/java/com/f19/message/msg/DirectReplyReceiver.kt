package com.f19.message.msg

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.telephony.SmsManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.RemoteInput
import com.f19.chat.conversation.viewmodel.ConversationViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class DirectReplyReceiver @Inject constructor(
    private val viewModel: ConversationViewModel
) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "com.f19.message.msg.action.reply") {
            val threadId = intent.getLongExtra("THREAD_ID", 0L)
            val address = intent.getStringExtra("ADDRESS") ?: return
            val replyText = RemoteInput.getResultsFromIntent(intent)?.getCharSequence("REPLY_TEXT")?.toString() ?: return

            // Gửi tin nhắn
            val smsManager = SmsManager.getDefault()
            smsManager.sendTextMessage(address, null, replyText, null, null)

            // Lưu tin nhắn vào cơ sở dữ liệu hệ thống
            val values = android.content.ContentValues().apply {
                put(Telephony.Sms.ADDRESS, address)
                put(Telephony.Sms.BODY, replyText)
                put(Telephony.Sms.DATE, System.currentTimeMillis())
                put(Telephony.Sms.READ, 1)
                put(Telephony.Sms.THREAD_ID, threadId)
                put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_SENT)
            }
            context.contentResolver.insert(Telephony.Sms.Sent.CONTENT_URI, values)

            // Cập nhật ViewModel
            CoroutineScope(Dispatchers.IO).launch {
                viewModel.loadConversations()
            }

            // Hiển thị thông báo xác nhận
            val notification = NotificationCompat.Builder(context, "message_channel")
                .setSmallIcon(android.R.drawable.ic_dialog_email)
                .setContentTitle("Đã gửi tới $address")
                .setContentText(replyText)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()

            NotificationManagerCompat.from(context).notify(threadId.hashCode(), notification)
        }
    }
}