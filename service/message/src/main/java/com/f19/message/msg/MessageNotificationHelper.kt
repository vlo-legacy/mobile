package com.f19.service.message

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import android.media.AudioAttributes
import com.f19.service.message.model.MessageModel

object MessageNotificationHelper {
    private const val CHANNEL_ID = "message_channel"
    private const val CHANNEL_NAME = "Tin nhắn"
    const val READ_ACTION = "com.f19.service.message.ACTION_MARK_AS_READ"

    fun showGroupedNotification(context: Context, sender: String, messages: List<MessageModel>) {
        Log.d("MessageNotificationHelper", "App log: Creating grouped notification for sender: $sender, messages: $messages")
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .build()
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Channel for message notifications"
                setSound(android.provider.Settings.System.DEFAULT_NOTIFICATION_URI, audioAttributes)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 200, 100, 200)
            }
            manager.createNotificationChannel(channel)
            Log.d("MessageNotificationHelper", "App log: Channel created/updated: $CHANNEL_ID")
        }

        val inboxStyle = NotificationCompat.InboxStyle()
            .setBigContentTitle("Tin nhắn từ $sender")
            .setSummaryText("${messages.size} tin nhắn mới")

        messages.forEach { message ->
            val line = if (message.isRead) "[Đã đọc] ${message.content}" else message.content
            inboxStyle.addLine(line)
        }

        val intent = Intent(READ_ACTION).apply {
            putExtra("sender", sender)
            putExtra("content", messages.lastOrNull()?.content ?: "")
        }
        // Thêm log để kiểm tra context
        Log.d("MessageNotificationHelper", "App log: Creating PendingIntent with context: ${context.javaClass.simpleName}")
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            (System.currentTimeMillis() / 1000).toInt(), // Request code duy nhất
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        Log.d("MessageNotificationHelper", "App log: PendingIntent created with action: $READ_ACTION, sender: $sender")

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.sym_action_chat)
            .setContentTitle("Tin nhắn từ $sender")
            .setContentText(if (messages.isNotEmpty()) messages.last().content else "Không có nội dung")
            .setStyle(inboxStyle)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSound(android.provider.Settings.System.DEFAULT_NOTIFICATION_URI)
            .setVibrate(longArrayOf(0, 200, 100, 200))
            .setAutoCancel(true)
            .setGroup(sender)
            .setGroupSummary(true)
            .addAction(
                android.R.drawable.ic_menu_view,
                "Đánh dấu đã đọc",
                pendingIntent
            )
            .build()

        val notificationId = sender.hashCode()
        manager.notify(notificationId, notification)
        Log.d("MessageNotificationHelper", "App log: Grouped notification sent with ID: $notificationId")
    }
}