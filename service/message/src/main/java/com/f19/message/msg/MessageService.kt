package com.f19.service.message

import android.content.Context
import android.util.Log
import com.f19.service.message.model.MessageModel
import java.util.concurrent.ConcurrentHashMap

object MessageService {
    val messageCache = ConcurrentHashMap<String, MutableList<MessageModel>>()

    fun handleSms(context: Context, sender: String, content: String) {
        val message = MessageModel(type = "SMS", sender = sender, content = content)
        updateAndShowNotification(context, message)
    }

    fun handleMms(context: Context, sender: String, content: String) {
        val message = MessageModel(type = "MMS", sender = sender, content = content)
        updateAndShowNotification(context, message)
    }

    private fun updateAndShowNotification(context: Context, message: MessageModel) {
        messageCache.getOrPut(message.sender) { mutableListOf() }.add(message)
        MessageNotificationHelper.showGroupedNotification(context, message.sender, messageCache[message.sender] ?: emptyList())
    }

    fun markAsRead(sender: String, content: String) {
        messageCache[sender]?.find { it.content == content }?.isRead = true
        Log.d("MessageService", "App log: Marked message as read: sender=$sender, content=$content")
    }
}