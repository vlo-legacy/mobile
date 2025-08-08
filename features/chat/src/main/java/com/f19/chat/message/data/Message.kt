package com.f19.chat.message.data

import com.f19.model.Message as CoreMessage
import com.f19.model.MessageAttachment as CoreMessageAttachment
import com.f19.local.model.CachedMessageEntity
import com.google.gson.Gson

typealias Message = CoreMessage
typealias MessageAttachment = CoreMessageAttachment

fun Message.toCachedMessage(threadId: Long): CachedMessageEntity {
    val gson = Gson()
    val attachmentJson = attachment?.let { gson.toJson(it) }
    
    return CachedMessageEntity(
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
        attachmentJson = attachmentJson,
        status = when {
            isFailed -> "FAILED"
            isSent -> "SENT"
            else -> "SENDING"
        }
    )
}