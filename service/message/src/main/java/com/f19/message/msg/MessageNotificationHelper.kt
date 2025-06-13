package com.f19.service.message

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import android.media.AudioAttributes

object MessageNotificationHelper {
    private const val CHANNEL_ID = "message_channel"
    private const val CHANNEL_NAME = "Tin nhắn"

    fun showNotification(context: Context, title: String, content: String) {
        Log.d("MessageNotificationHelper", "Creating notification: Title=$title, Content=$content")
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Tạo hoặc cập nhật channel với âm thanh và rung
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .build()
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Channel for message notifications"
                setSound(android.provider.Settings.System.DEFAULT_NOTIFICATION_URI, audioAttributes) // Cấu hình âm thanh
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 200, 100, 200) // Mẫu rung: 200ms on, 100ms off, 200ms on
            }
            manager.createNotificationChannel(channel)
            Log.d("MessageNotificationHelper", "Channel created/updated: $CHANNEL_ID with sound and vibration")
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.sym_action_chat)
            .setContentTitle(title)
            .setContentText(content)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSound(android.provider.Settings.System.DEFAULT_NOTIFICATION_URI) // Âm thanh
            .setVibrate(longArrayOf(0, 200, 100, 200)) // Rung
            .setAutoCancel(true)
            .build()

        Log.d("MessageNotificationHelper", "Notification built, notifying...")
        manager.notify(System.currentTimeMillis().toInt(), notification)
        Log.d("MessageNotificationHelper", "Notification sent")
    }
}