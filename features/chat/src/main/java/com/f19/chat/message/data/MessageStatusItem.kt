package com.f19.chat.message.data

sealed class MessageStatusItem {
    data class MessageItem(val message: Message) : MessageStatusItem()
    data class SendingItem(val messageId: String) : MessageStatusItem()
    data class SentItem(val messageId: String, val delivered: Boolean) : MessageStatusItem()
    data class ErrorItem(val messageId: String, val errorText: String) : MessageStatusItem()
    data class DateTimeItem(val timestamp: Long) : MessageStatusItem()
}


