package com.f19.chat.message.data

data class Attachment(
    val id: Long?,
    val messageId: Long,
    val uriString: String,
    val mimetype: String,
    val width: Int = 0,
    val height: Int = 0,
    val filename: String = ""
) {
    fun getUri() = android.net.Uri.parse(uriString)
}