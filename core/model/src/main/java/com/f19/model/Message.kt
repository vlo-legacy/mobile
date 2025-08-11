package com.f19.model

data class Message(
    val id: String,
    val text: String,
    val timestamp: Long,
    val isSent: Boolean,
    var isRead: Boolean = false,
    val simSlot: Int = 1,
    val isFailed: Boolean = false,
    val type: Int = 0,
    val isMMS: Boolean = false,
    val attachment: MessageAttachment? = null,
    val status: Int = 0
)

data class MessageAttachment(
    val id: Long,
    var text: String,
    var attachments: List<Attachment>
)

data class Attachment(
    val id: Long,
    val messageId: Long,
    val uriString: String,
    val mimetype: String,
    val width: Int,
    val height: Int,
    val filename: String = ""
) {
    fun getUri(): String = uriString
}
