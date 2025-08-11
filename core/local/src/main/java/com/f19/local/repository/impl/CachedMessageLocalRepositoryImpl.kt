package com.f19.local.repository.impl

import com.f19.local.dao.CachedMessageDAO
import com.f19.local.mapper.toEntity
import com.f19.local.mapper.toModel
import com.f19.local.repository.CachedMessageLocalRepository
import com.f19.model.Message
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CachedMessageLocalRepositoryImpl @Inject constructor(
    private val cachedMessageDao: CachedMessageDAO
) : CachedMessageLocalRepository {
    
    override suspend fun getCachedMessages(threadId: Long): List<Message> = withContext(Dispatchers.IO) {
        try {
            cachedMessageDao.getThreadMessages(threadId).map { it.toModel() }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun cacheMessages(messages: List<Message>, threadId: Long) = withContext(Dispatchers.IO) {
        try {
            val entities = messages.map { it.toEntity(threadId) }
            cachedMessageDao.insertMessages(entities)
        } catch (e: Exception) {
            // Handle error
        }
    }
    
    override suspend fun updateMessageStatus(messageId: String, status: String) = withContext(Dispatchers.IO) {
        try {
            cachedMessageDao.updateMessageStatus(messageId, status)
        } catch (e: Exception) {
            // Handle error
        }
    }
    
    override suspend fun clearThreadCache(threadId: Long) = withContext(Dispatchers.IO) {
        try {
            cachedMessageDao.deleteThreadMessages(threadId)
        } catch (e: Exception) {
            // Handle error
        }
    }
    
    override suspend fun clearCache() {
        // Clear all cached messages if needed
    }
}
