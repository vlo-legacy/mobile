package com.f19.chat.message.data

data class MessageAttachment(
    val id: Long,
    var text: String,
    var attachments: List<Attachment>
)
