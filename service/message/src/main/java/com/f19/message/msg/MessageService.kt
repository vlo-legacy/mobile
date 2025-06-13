package com.f19.service.message

import android.content.Context
import com.f19.service.message.model.MessageModel

object MessageService {

    fun handleSms(context: Context, sender: String, content: String) {
        val message = MessageModel(type = "SMS", sender = sender, content = content)
        showNotification(context, message)
    }

    fun handleMms(context: Context, sender: String, content: String) {
        val message = MessageModel(type = "MMS", sender = sender, content = content)
        showNotification(context, message)
    }

    private fun showNotification(context: Context, message: MessageModel) {
        MessageNotificationHelper.showNotification(
            context,
            "${message.type} từ ${message.sender}",
            message.content
        )
    }
}
