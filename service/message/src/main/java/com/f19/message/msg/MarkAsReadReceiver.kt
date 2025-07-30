package com.f19.message.msg

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Telephony
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.f19.common.Events
import com.f19.common.utils.SmsUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus

class MarkAsReadReceiver : BroadcastReceiver() {

    companion object {
        private const val CHANNEL_ID = "message_channel"
        private const val READ_ACTION = "com.f19.service.message.ACTION_MARK_AS_READ"
    }

    override fun onReceive(context: Context, intent: Intent) {
        android.util.Log.d("MarkAsReadReceiver", "Received intent: ${intent.action}")
        if (intent.action == READ_ACTION) {
            // Kiểm tra quyền READ_SMS và RECEIVE_MMS
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_MMS) != PackageManager.PERMISSION_GRANTED) {
                android.util.Log.d("MarkAsReadReceiver", "Missing READ_SMS or RECEIVE_MMS permission")
                return
            }

            try {
                val threadId = intent.getLongExtra("THREAD_ID", 0L)
                CoroutineScope(Dispatchers.IO).launch {
                    val success = SmsUtils.markMessagesAsRead(context, threadId)
                    if (success) {
                        // Gửi sự kiện EventBus để cập nhật hội thoại
                        EventBus.getDefault().post(Events.RefreshConversations())
                        android.util.Log.d("MarkAsReadReceiver", "Posted RefreshConversations event")
                    } else {
                        android.util.Log.d("MarkAsReadReceiver", "Không thể đánh dấu tin nhắn đã đọc (có thể do không phải SMS mặc định)")
                    }
                }

                // Hủy thông báo
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                    @Suppress("MissingPermission")
                    NotificationManagerCompat.from(context).cancel(threadId.hashCode())
                    android.util.Log.d("MarkAsReadReceiver", "Notification canceled: threadId=$threadId")
                } else {
                    android.util.Log.d("MarkAsReadReceiver", "Missing POST_NOTIFICATIONS permission")
                }
            } catch (e: SecurityException) {
                android.util.Log.e("MarkAsReadReceiver", "SecurityException: ${e.message}")
                e.printStackTrace()
            }
        }
    }
}