package com.f19.chat.message.data

/**
 * Thread item representations for the message list. [Message] is also a [ThreadItem]
 */
sealed class ThreadItem {
    data class ThreadLoading(val id: Long) : ThreadItem()
    data class ThreadDateTime(val date: Long, val simID: String) : ThreadItem()
    data class ThreadError(val messageId: String, val messageText: String) : ThreadItem()
    data class ThreadSent(val messageId: String, val delivered: Boolean) : ThreadItem()
    data class ThreadSending(val messageId: String) : ThreadItem()
} 