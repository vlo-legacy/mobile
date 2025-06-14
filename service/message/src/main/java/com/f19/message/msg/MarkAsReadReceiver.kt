package com.f19.message.msg

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import com.f19.service.message.MessageNotificationHelper
import com.f19.service.message.MessageService

class MarkAsReadReceiver : BroadcastReceiver() {
    private val TAG = "MarkAsReadReceiver"

    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "App log: Received action: ${intent.action}")
        if (intent.action == MessageNotificationHelper.READ_ACTION) {
            val sender = intent.getStringExtra("sender") ?: run {
                Log.e(TAG, "App log: Sender is null")
                return
            }
            val content = intent.getStringExtra("content") ?: run {
                Log.e(TAG, "App log: Content is null")
                return
            }
            Log.d(TAG, "App log: Marking message as read: sender=$sender, content=$content")

            // Đánh dấu tin nhắn là đã đọc
            MessageService.markAsRead(sender, content)

            // Lấy danh sách tin nhắn cập nhật
            val messages = MessageService.messageCache[sender] ?: emptyList()
            Log.d(TAG, "App log: Updated messages list size: ${messages.size}, all read: ${messages.all { it.isRead }}")

            // Kiểm tra nếu tất cả tin nhắn đã đọc, hủy thông báo
            if (messages.isEmpty() || messages.all { it.isRead }) {
                val notificationId = sender.hashCode()
                NotificationManagerCompat.from(context).cancel(notificationId)
                Log.d(TAG, "App log: Notification cleared for sender: $sender with ID: $notificationId")
            } else {
                // Nếu còn tin nhắn chưa đọc, cập nhật thông báo
                MessageNotificationHelper.showGroupedNotification(context, sender, messages)
                Log.d(TAG, "App log: Notification updated for sender: $sender with remaining unread messages")
            }
        } else {
            Log.w(TAG, "App log: Unexpected action: ${intent.action}")
        }
    }
}