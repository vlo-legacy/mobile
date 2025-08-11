package com.f19.local.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_messages")
data class CachedMessageEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "text")
    val text: String,
    @ColumnInfo(name = "timestamp")
    val timestamp: Long,
    @ColumnInfo(name = "is_sent")
    val isSent: Boolean,
    @ColumnInfo(name = "is_read")
    val isRead: Boolean,
    @ColumnInfo(name = "sim_slot")
    val simSlot: Int,
    @ColumnInfo(name = "is_failed")
    val isFailed: Boolean,
    @ColumnInfo(name = "type")
    val type: Int,
    @ColumnInfo(name = "is_mms")
    val isMMS: Boolean = false,
    @ColumnInfo(name = "thread_id")
    val threadId: Long,
    @ColumnInfo(name = "attachment_json")
    val attachmentJson: String? = null,
    @ColumnInfo(name = "status")
    val status: String = "SENT"
)
