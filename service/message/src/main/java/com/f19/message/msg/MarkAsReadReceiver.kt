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
                    // Cập nhật trạng thái đọc SMS
                    val smsValues = android.content.ContentValues().apply {
                        put(Telephony.Sms.READ, 1)
                    }
                    context.contentResolver.update(
                        Telephony.Sms.CONTENT_URI,
                        smsValues,
                        "${Telephony.Sms.THREAD_ID} = ? AND ${Telephony.Sms.READ} = ?",
                        arrayOf(threadId.toString(), "0")
                    )

                    // Cập nhật trạng thái đọc MMS
                    val mmsValues = android.content.ContentValues().apply {
                        put(Telephony.Mms.READ, 1)
                    }
                    context.contentResolver.update(
                        Telephony.Mms.CONTENT_URI,
                        mmsValues,
                        "${Telephony.Mms.THREAD_ID} = ? AND ${Telephony.Mms.READ} = ?",
                        arrayOf(threadId.toString(), "0")
                    )

                    // Gửi sự kiện EventBus để cập nhật hội thoại
                    EventBus.getDefault().post(Events.RefreshConversations())
                    android.util.Log.d("MarkAsReadReceiver", "Posted RefreshConversations event")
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