package com.f19.local.repository

import com.f19.model.Message

interface CachedMessageLocalRepository {
    suspend fun getCachedMessages(threadId: Long): List<Message>
    
    suspend fun cacheMessages(messages: List<Message>, threadId: Long)
    
    suspend fun updateMessageStatus(messageId: String, status: String)
    
    suspend fun clearThreadCache(threadId: Long)
    
    suspend fun clearCache()
}
