package com.f19.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = false)
    val id: Long,
    val threadId: Long,
    val content: String,
    val timestamp: Long,
    val isFromMe: Boolean,
    val messageType: Int, // SMS, MMS, etc.
    val simSlot: Int = 1,
    val status: Int = 0, // Sent, delivered, failed, etc.
    val isRead: Boolean = false, // Trạng thái đọc/chưa đọc
    val attachmentUri: String? = null,
    val senderName: String? = null,
    val senderPhone: String? = null,
    val lastUpdated: Long = System.currentTimeMillis()
)
