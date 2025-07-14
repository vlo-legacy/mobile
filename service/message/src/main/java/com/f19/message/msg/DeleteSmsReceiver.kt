package com.f19.message.msg

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Telephony
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.f19.common.Events
import org.greenrobot.eventbus.EventBus

class DeleteSmsReceiver : BroadcastReceiver() {

    companion object {
        private const val CHANNEL_ID = "message_channel"
        private const val DELETE_ACTION = "com.f19.message.msg.action.delete"
    }

    override fun onReceive(context: Context, intent: Intent) {
        android.util.Log.d("DeleteSmsReceiver", "Received intent: ${intent.action}")
        if (intent.action == DELETE_ACTION) {
            try {
                val threadId = intent.getLongExtra("THREAD_ID", 0L)
                val messageId = intent.getLongExtra("MESSAGE_ID", 0L)
                val isMms = intent.getBooleanExtra("IS_MMS", false)
                android.util.Log.d("DeleteSmsReceiver", "Deleting message: threadId=$threadId, messageId=$messageId, isMms=$isMms")

                // Xóa tin nhắn
                val uri = if (isMms) {
                    Uri.parse("content://mms/$messageId")
                } else {
                    Uri.parse("content://sms/$messageId")
                }
                context.contentResolver.delete(uri, null, null)
                android.util.Log.d("DeleteSmsReceiver", "Deleted message")

                // Gửi sự kiện EventBus để cập nhật hội thoại
                EventBus.getDefault().post(Events.RefreshConversations())
                android.util.Log.d("DeleteSmsReceiver", "Posted RefreshConversations event")

                // Hủy thông báo
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                    @Suppress("MissingPermission")
                    NotificationManagerCompat.from(context).cancel(threadId.hashCode())
                    android.util.Log.d("DeleteSmsReceiver", "Notification canceled: threadId=$threadId")
                } else {
                    android.util.Log.d("DeleteSmsReceiver", "Missing POST_NOTIFICATIONS permission")
                }
            } catch (e: SecurityException) {
                android.util.Log.e("DeleteSmsReceiver", "SecurityException: ${e.message}")
                e.printStackTrace()
            }
        }
    }
}