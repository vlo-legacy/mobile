package com.f19.message.msg

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Telephony
import android.telephony.SmsManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import com.f19.common.Events
import com.f19.common.utils.SmsUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus

class DirectReplyReceiver : BroadcastReceiver() {

    companion object {
        private const val CHANNEL_ID = "message_channel"
        private const val CHANNEL_NAME = "Tin nhắn"
        private const val REPLY_ACTION = "com.f19.message.msg.action.reply"
        private const val AUTO_CANCEL_DELAY_MS = 2000L // Thời gian tự hủy (2 giây)
    }

    override fun onReceive(context: Context, intent: Intent) {
        android.util.Log.d("DirectReplyReceiver", "Received intent: ${intent.action}")
        if (intent.action == REPLY_ACTION) {
            // Kiểm tra quyền SEND_SMS
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
                android.util.Log.d("DirectReplyReceiver", "Missing SEND_SMS permission")
                return
            }

            try {
                // Tạo notification channel
                createNotificationChannel(context)

                val threadId = intent.getLongExtra("THREAD_ID", 0L)
                val address = intent.getStringExtra("ADDRESS") ?: return
                val replyText = RemoteInput.getResultsFromIntent(intent)?.getCharSequence("REPLY_TEXT")?.toString() ?: return
                android.util.Log.d("DirectReplyReceiver", "Processing reply: address=$address, replyText=$replyText")

                // Gửi tin nhắn
                val smsManager = SmsManager.getDefault()
                smsManager.sendTextMessage(address, null, replyText, null, null)

                // Lưu tin nhắn vào cơ sở dữ liệu hệ thống
                CoroutineScope(Dispatchers.IO).launch {
                    val success = SmsUtils.saveSentSms(context, address, replyText, threadId)
                    if (success) {
                        android.util.Log.d("DirectReplyReceiver", "Inserted sent SMS")
                    } else {
                        android.util.Log.d("DirectReplyReceiver", "Không thể lưu tin nhắn đã gửi (có thể do không phải SMS mặc định)")
                    }
                }

                // Gửi sự kiện EventBus để cập nhật hội thoại
                EventBus.getDefault().post(Events.RefreshConversations())
                android.util.Log.d("DirectReplyReceiver", "Posted RefreshConversations event")

                // Hiển thị thông báo xác nhận và tự hủy sau 2 giây
                val notificationId = threadId.hashCode()
                showNotificationAndAutoCancel(context, notificationId, address, replyText)
            } catch (e: SecurityException) {
                android.util.Log.e("DirectReplyReceiver", "SecurityException: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .build()
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Kênh thông báo cho tin nhắn SMS/MMS"
                setSound(android.provider.Settings.System.DEFAULT_NOTIFICATION_URI, audioAttributes)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 200, 100, 200)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
            android.util.Log.d("DirectReplyReceiver", "Notification channel created/updated: $CHANNEL_ID")
        }
    }

    private fun showNotificationAndAutoCancel(context: Context, notificationId: Int, address: String, replyText: String) {
        android.util.Log.d("DirectReplyReceiver", "App log: Creating confirmation notification for address: $address")

        val inboxStyle = NotificationCompat.InboxStyle()
            .setBigContentTitle("Đã gửi tới $address")
            .setSummaryText("1 tin nhắn đã gửi")
            .addLine(replyText)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.sym_action_chat)
            .setContentTitle("Đã gửi tới $address")
            .setContentText(replyText)
            .setStyle(inboxStyle)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSound(android.provider.Settings.System.DEFAULT_NOTIFICATION_URI)
            .setVibrate(longArrayOf(0, 200, 100, 200))
            .setAutoCancel(true) // Tự hủy khi người dùng tương tác
            .setGroup(address)
            .setGroupSummary(true)
            .build()

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            @Suppress("MissingPermission")
            with(NotificationManagerCompat.from(context)) {
                notify(notificationId, notification)
                android.util.Log.d("DirectReplyReceiver", "Notification posted: threadId=$notificationId")

                // Tự hủy thông báo sau 2 giây
                Handler(Looper.getMainLooper()).postDelayed({
                    cancel(notificationId)
                    android.util.Log.d("DirectReplyReceiver", "Notification auto-canceled: notificationId=$notificationId")
                }, AUTO_CANCEL_DELAY_MS)
            }
        } else {
            android.util.Log.d("DirectReplyReceiver", "Missing POST_NOTIFICATIONS permission")
        }
    }
}