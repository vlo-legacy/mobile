package com.f19.local.repository

import com.f19.local.dao.MessageDAO
import com.f19.local.model.MessageEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MessageRepository @Inject constructor(
    private val messageDAO: MessageDAO
) {
    
    companion object {
        const val MESSAGES_LIMIT = 30 // Giống Messages app
        const val CACHE_EXPIRY_DAYS = 7L // Cache hết hạn sau 7 ngày
    }
    
    // Lấy 30 tin nhắn gần nhất (cache ban đầu)
    suspend fun getRecentMessages(threadId: Long, limit: Int = MESSAGES_LIMIT): List<MessageEntity> {
        return messageDAO.getRecentMessages(threadId, limit)
    }
    
    // Lazy loading - lấy tin nhắn cũ hơn
    suspend fun getOlderMessages(threadId: Long, timestamp: Long, limit: Int = MESSAGES_LIMIT): List<MessageEntity> {
        return messageDAO.getOlderMessages(threadId, timestamp, limit)
    }
    
    // Lấy tin nhắn mới hơn (cho real-time updates)
    suspend fun getNewerMessages(threadId: Long, timestamp: Long): List<MessageEntity> {
        return messageDAO.getNewerMessages(threadId, timestamp)
    }
    
    // Lấy tất cả tin nhắn (cho search/export)
    fun getAllMessagesByThread(threadId: Long): Flow<List<MessageEntity>> {
        return messageDAO.getAllMessagesByThread(threadId)
    }
    
    // Cache tin nhắn mới
    suspend fun cacheMessages(messages: List<MessageEntity>) {
        if (messages.isNotEmpty()) {
            messageDAO.insertAllMessages(messages)
        }
    }
    
    // Cache tin nhắn đơn lẻ
    suspend fun cacheMessage(message: MessageEntity) {
        messageDAO.insertMessage(message)
    }
    
    // Update tin nhắn
    suspend fun updateMessage(message: MessageEntity) {
        messageDAO.updateMessage(message)
    }
    
    // Update status tin nhắn
    suspend fun updateMessageStatus(messageId: Long, status: Int) {
        messageDAO.updateMessageStatus(messageId, status)
    }
    
    // Delete tin nhắn
    suspend fun deleteMessage(message: MessageEntity) {
        messageDAO.deleteMessage(message)
    }
    
    // Delete tin nhắn theo ID
    suspend fun deleteMessageById(messageId: Long) {
        messageDAO.deleteMessageById(messageId)
    }
    
    // Delete tất cả tin nhắn của thread
    suspend fun deleteAllMessagesByThread(threadId: Long) {
        messageDAO.deleteAllMessagesByThread(threadId)
    }
    
    // Đếm số tin nhắn
    suspend fun getMessageCount(threadId: Long): Int {
        return messageDAO.getMessageCountByThread(threadId)
    }
    
    // Lấy timestamp tin nhắn cũ nhất
    suspend fun getOldestMessageTimestamp(threadId: Long): Long? {
        return messageDAO.getOldestMessageTimestamp(threadId)
    }
    
    // Lấy timestamp tin nhắn mới nhất
    suspend fun getNewestMessageTimestamp(threadId: Long): Long? {
        return messageDAO.getNewestMessageTimestamp(threadId)
    }
    
    // Đánh dấu tin nhắn đã đọc
    suspend fun markMessageAsRead(messageId: Long) {
        messageDAO.markMessageAsRead(messageId)
    }
    
    // Clear cache cũ
    suspend fun clearOldCache() {
        val expiryTimestamp = System.currentTimeMillis() - (CACHE_EXPIRY_DAYS * 24 * 60 * 60 * 1000)
        messageDAO.clearOldCache(expiryTimestamp)
    }
    
    // Kiểm tra xem có tin nhắn cũ hơn để load không
    suspend fun hasMoreMessages(threadId: Long, currentOldestTimestamp: Long): Boolean {
        val oldestTimestamp = getOldestMessageTimestamp(threadId)
        return oldestTimestamp != null && oldestTimestamp < currentOldestTimestamp
    }
    
    // Lấy tin nhắn theo chunk (giống Messages app)
    suspend fun getMessagesByChunk(threadId: Long, chunkSize: Int = MESSAGES_LIMIT): List<List<MessageEntity>> {
        val allMessages = mutableListOf<MessageEntity>()
        messageDAO.getAllMessagesByThread(threadId).collect { messages ->
            allMessages.clear()
            allMessages.addAll(messages)
        }
        return allMessages.chunked(chunkSize)
    }
}
