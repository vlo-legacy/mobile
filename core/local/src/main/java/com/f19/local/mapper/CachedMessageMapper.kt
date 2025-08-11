package com.f19.local.mapper

import com.f19.local.model.CachedMessageEntity
import com.f19.model.Message
import com.f19.model.MessageAttachment
import com.f19.model.Attachment
import com.google.gson.Gson

private val gson = Gson()

fun CachedMessageEntity.toModel() = Message(
    id = id,
    text = text,
    timestamp = timestamp,
    isSent = isSent,
    isRead = isRead,
    simSlot = simSlot,
    isFailed = isFailed,
    type = type,
    isMMS = isMMS,
    attachment = if (attachmentJson != null) {
        try {
            gson.fromJson(attachmentJson, MessageAttachment::class.java)
        } catch (e: Exception) {
            null
        }
    } else null
)

fun Message.toEntity(threadId: Long) = CachedMessageEntity(
    id = id,
    text = text,
    timestamp = timestamp,
    isSent = isSent,
    isRead = isRead,
    simSlot = simSlot,
    isFailed = isFailed,
    type = type,
    isMMS = isMMS,
    threadId = threadId,
    attachmentJson = attachment?.let { gson.toJson(it) },
    status = when {
        isFailed -> "FAILED"
        isSent -> "SENT"
        else -> "SENDING"
    }
)
