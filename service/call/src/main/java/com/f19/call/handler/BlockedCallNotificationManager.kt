package com.f19.call.handler

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.f19.call.extensions.notificationManager
import com.f19.call.helpers.isOreoPlus
import com.f19.designsystem.R
import com.f19.model.BlockContact

class BlockedCallNotificationManager(private val context: Context) {
    
    companion object {
        private const val CHANNEL_ID = "blocked_call_channel"
        private const val CHANNEL_NAME = "Cuộc gọi bị chặn"
        private const val NOTIFICATION_ID_BASE = 10000
    }

    private val notificationManager = context.notificationManager

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (isOreoPlus()) {
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = "Thông báo khi có cuộc gọi bị chặn"
                setSound(null, null) // Không có âm thanh
                enableVibration(false) // Không rung
                setShowBadge(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showBlockedCallNotification(
        phoneNumber: String,
        blockContact: BlockContact? = null,
        reason: String = "Cuộc gọi spam"
    ) {
        val displayName = blockContact?.name ?: phoneNumber
        val notificationId = NOTIFICATION_ID_BASE + phoneNumber.hashCode()
        
        // Tạo intent để điều hướng đến màn hình cuộc gọi bị chặn
        val openAppIntent = Intent().apply {
            action = Intent.ACTION_VIEW
            data = android.net.Uri.parse("vlo://filtered_call_list/blocked")
            setPackage(context.packageName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Tạo notification
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_refuse) // Icon chặn
            .setContentTitle("Đã chặn một cuộc gọi")
            .setContentText("$displayName • $reason")
            .setSubText(phoneNumber)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Cuộc gọi từ $displayName ($phoneNumber) đã bị chặn.\nLý do: $reason")
            )
            .build()

        try {
            // Hiển thị notification
            notificationManager.notify(notificationId, notification)
        } catch (e: Exception) {
            // Log lỗi nếu cần
            android.util.Log.e("BlockedCallNotification", "Failed to show notification", e)
        }
    }

    fun showBlockedCallNotificationForHiddenNumber() {
        val notificationId = NOTIFICATION_ID_BASE + "hidden".hashCode()
        
        val openAppIntent = Intent().apply {
            action = Intent.ACTION_VIEW
            data = android.net.Uri.parse("vlo://filtered_call_list/blocked")
            setPackage(context.packageName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_refuse)
            .setContentTitle("Đã chặn một cuộc gọi")
            .setContentText("Số ẩn danh • Cuộc gọi ẩn danh")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Cuộc gọi từ số ẩn danh đã bị chặn.")
            )
            .build()

        try {
            notificationManager.notify(notificationId, notification)
        } catch (e: Exception) {
            android.util.Log.e("BlockedCallNotification", "Failed to show hidden number notification", e)
        }
    }

    fun showBlockedCallNotificationForUnknown(phoneNumber: String) {
        val notificationId = NOTIFICATION_ID_BASE + phoneNumber.hashCode()
        
        val openAppIntent = Intent().apply {
            action = Intent.ACTION_VIEW
            data = android.net.Uri.parse("vlo://filtered_call_list/blocked")
            setPackage(context.packageName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_refuse)
            .setContentTitle("Đã chặn một cuộc gọi")
            .setContentText("$phoneNumber • Số không xác định")
            .setSubText(phoneNumber)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Cuộc gọi từ số không xác định $phoneNumber đã bị chặn theo cài đặt của bạn.")
            )
            .build()

        try {
            notificationManager.notify(notificationId, notification)
        } catch (e: Exception) {
            android.util.Log.e("BlockedCallNotification", "Failed to show unknown number notification", e)
        }
    }
}
