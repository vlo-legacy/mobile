package com.f19.message.msg

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import android.provider.Telephony
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import com.f19.common.Events
import org.greenrobot.eventbus.EventBus

class WapPushReceiver : BroadcastReceiver() {

    companion object {
        private const val CHANNEL_ID = "message_channel"
        private const val CHANNEL_NAME = "Tin nhắn"
        private const val READ_ACTION = "com.f19.service.message.ACTION_MARK_AS_READ"
        private const val REPLY_ACTION = "com.f19.message.msg.action.reply"
        private const val DELETE_ACTION = "com.f19.message.msg.action.delete"
    }

    @SuppressLint("Range")
    override fun onReceive(context: Context, intent: Intent) {
        android.util.Log.d("WapPushReceiver", "Received intent: ${intent.action}")
        if (intent.action == Telephony.Sms.Intents.WAP_PUSH_DELIVER_ACTION) {
            // Kiểm tra quyền RECEIVE_MMS
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_MMS) != PackageManager.PERMISSION_GRANTED) {
                android.util.Log.d("WapPushReceiver", "Missing RECEIVE_MMS permission")
                return
            }

            try {
                // Tạo notification channel
                createNotificationChannel(context)

                val uri = intent.data ?: return
                val contentResolver = context.contentResolver
                val cursor = contentResolver.query(
                    uri,
                    arrayOf(
                        Telephony.Mms._ID,
                        Telephony.Mms.THREAD_ID,
                        Telephony.Mms.DATE,
                        Telephony.Mms.SUBJECT,
                        Telephony.Mms.READ
                    ),
                    null,
                    null,
                    null
                )

                cursor?.use {
                    if (it.moveToFirst()) {
                        val messageId = it.getLong(it.getColumnIndex(Telephony.Mms._ID))
                        val threadId = it.getLong(it.getColumnIndex(Telephony.Mms.THREAD_ID))
                        val date = it.getLong(it.getColumnIndex(Telephony.Mms.DATE)) * 1000
                        val subject = it.getString(it.getColumnIndex(Telephony.Mms.SUBJECT)) ?: "MMS Content"
                        val isRead = it.getInt(it.getColumnIndex(Telephony.Mms.READ)) == 1

                        val address = getMmsAddress(context, messageId) ?: "Unknown"
                        android.util.Log.d("WapPushReceiver", "Processing MMS: address=$address, subject=$subject")

                        // Gửi sự kiện EventBus để cập nhật hội thoại
//                        EventBus.getDefault().post(Events.RefreshConversations())
                        android.util.Log.d("WapPushReceiver", "Posted RefreshConversations event")

                        // Hiển thị thông báo
                        showNotification(context, threadId, address, subject, messageId, isRead)
                    }
                }
            } catch (e: SecurityException) {
                android.util.Log.e("WapPushReceiver", "SecurityException: ${e.message}")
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
                description = "Kênh thông báo cho tin nhắn MMS"
                setSound(android.provider.Settings.System.DEFAULT_NOTIFICATION_URI, audioAttributes)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 200, 100, 200)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
            android.util.Log.d("WapPushReceiver", "Notification channel created/updated: $CHANNEL_ID")
        }
    }

    private fun showNotification(context: Context, threadId: Long, address: String, body: String, messageId: Long, isRead: Boolean) {
        val notificationId = threadId.hashCode()
        android.util.Log.d("WapPushReceiver", "App log: Creating notification for address: $address, body: $body")

        val inboxStyle = NotificationCompat.InboxStyle()
            .setBigContentTitle("Từ $address")
            .setSummaryText("1 tin mới")
            .addLine(if (isRead) "[Đã đọc] $body" else body)

        val replyIntent = Intent(context, DirectReplyReceiver::class.java).apply {
            putExtra("THREAD_ID", threadId)
            putExtra("ADDRESS", address)
            action = REPLY_ACTION
        }
        val replyPendingIntent = PendingIntent.getBroadcast(
            context,
            threadId.hashCode(),
            replyIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
        val replyAction = NotificationCompat.Action.Builder(
            android.R.drawable.ic_menu_send,
            "Trả lời",
            replyPendingIntent
        ).addRemoteInput(
            RemoteInput.Builder("REPLY_TEXT")
                .setLabel("Nhập tin nhắn...")
                .build()
        ).build()

        val markAsReadIntent = Intent(context, MarkAsReadReceiver::class.java).apply {
            putExtra("THREAD_ID", threadId)
            action = READ_ACTION
        }
        val markAsReadPendingIntent = PendingIntent.getBroadcast(
            context,
            threadId.hashCode(),
            markAsReadIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val markAsReadAction = NotificationCompat.Action.Builder(
            android.R.drawable.ic_menu_view,
            "Đánh dấu đã đọc",
            markAsReadPendingIntent
        ).build()

        val deleteIntent = Intent(context, DeleteSmsReceiver::class.java).apply {
            putExtra("THREAD_ID", threadId)
            putExtra("MESSAGE_ID", messageId)
            putExtra("IS_MMS", true)
            action = DELETE_ACTION
        }
        val deletePendingIntent = PendingIntent.getBroadcast(
            context,
            threadId.hashCode(),
            deleteIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
        val deleteAction = NotificationCompat.Action.Builder(
            android.R.drawable.ic_menu_delete,
            "Xóa",
            deletePendingIntent
        ).build()

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.sym_action_chat)
            .setContentTitle("Tin nhắn từ $address")
            .setContentText(body)
            .setStyle(inboxStyle)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSound(android.provider.Settings.System.DEFAULT_NOTIFICATION_URI)
            .setVibrate(longArrayOf(0, 200, 100, 200))
            .setAutoCancel(true)
            .setGroup(address)
            .setGroupSummary(true)
            .addAction(replyAction)
            .addAction(markAsReadAction)
            .addAction(deleteAction)
            .build()

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            @Suppress("MissingPermission")
            with(NotificationManagerCompat.from(context)) {
                notify(notificationId, notification)
                android.util.Log.d("WapPushReceiver", "Notification posted: threadId=$threadId, notificationId=$notificationId")
            }
        } else {
            android.util.Log.d("WapPushReceiver", "Missing POST_NOTIFICATIONS permission")
        }
    }

    @SuppressLint("Range")
    private fun getMmsAddress(context: Context, messageId: Long): String? {
        val cursor = context.contentResolver.query(
            Uri.parse("content://mms/$messageId/addr"),
            arrayOf(Telephony.Mms.Addr.ADDRESS),
            "${Telephony.Mms.Addr.TYPE} = 137",
            null,
            null
        )
        cursor?.use {
            if (it.moveToFirst()) {
                return it.getString(it.getColumnIndex(Telephony.Mms.Addr.ADDRESS))
            }
        }
        return null
    }
}