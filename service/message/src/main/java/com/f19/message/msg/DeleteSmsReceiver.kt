package com.f19.message.msg

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Telephony
import androidx.core.app.NotificationManagerCompat
import com.f19.chat.conversation.viewmodel.ConversationViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class DeleteSmsReceiver @Inject constructor(
    private val viewModel: ConversationViewModel
) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "com.f19.message.msg.action.delete") {
            val threadId = intent.getLongExtra("THREAD_ID", 0L)
            val messageId = intent.getLongExtra("MESSAGE_ID", 0L)
            val isMms = intent.getBooleanExtra("IS_MMS", false)

            // Xóa tin nhắn
            val uri = if (isMms) {
                Uri.parse("content://mms/$messageId")
            } else {
                Uri.parse("content://sms/$messageId")
            }
            context.contentResolver.delete(uri, null, null)

            // Cập nhật ViewModel
            CoroutineScope(Dispatchers.IO).launch {
                viewModel.loadConversations()
            }

            // Hủy thông báo
            NotificationManagerCompat.from(context).cancel(threadId.hashCode())
        }
    }
}