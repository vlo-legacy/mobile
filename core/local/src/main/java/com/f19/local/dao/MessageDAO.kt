package com.f19.local.dao

import androidx.room.*
import com.f19.local.model.MessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDAO {
    
    // Lấy 30 tin nhắn gần nhất của một thread
    @Query("SELECT * FROM messages WHERE threadId = :threadId ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentMessages(threadId: Long, limit: Int = 30): List<MessageEntity>
    
    // Lấy tin nhắn cũ hơn từ một timestamp cụ thể (cho lazy loading)
    @Query("SELECT * FROM messages WHERE threadId = :threadId AND timestamp < :timestamp ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getOlderMessages(threadId: Long, timestamp: Long, limit: Int = 30): List<MessageEntity>
    
    // Lấy tin nhắn mới hơn từ một timestamp cụ thể
    @Query("SELECT * FROM messages WHERE threadId = :threadId AND timestamp > :timestamp ORDER BY timestamp ASC")
    suspend fun getNewerMessages(threadId: Long, timestamp: Long): List<MessageEntity>
    
    // Lấy tất cả tin nhắn của một thread (cho search hoặc export)
    @Query("SELECT * FROM messages WHERE threadId = :threadId ORDER BY timestamp DESC")
    fun getAllMessagesByThread(threadId: Long): Flow<List<MessageEntity>>
    
    // Lấy tin nhắn theo ID
    @Query("SELECT * FROM messages WHERE id = :messageId")
    suspend fun getMessageById(messageId: Long): MessageEntity?
    
    // Lấy tin nhắn cuối cùng của một thread
    @Query("SELECT * FROM messages WHERE threadId = :threadId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastMessageByThread(threadId: Long): MessageEntity?
    
    // Lấy tin nhắn đầu tiên của một thread
    @Query("SELECT * FROM messages WHERE threadId = :threadId ORDER BY timestamp ASC LIMIT 1")
    suspend fun getFirstMessageByThread(threadId: Long): MessageEntity?
    
    // Insert tin nhắn mới
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)
    
    // Insert nhiều tin nhắn cùng lúc
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllMessages(messages: List<MessageEntity>)
    
    // Update tin nhắn
    @Update
    suspend fun updateMessage(message: MessageEntity)
    
    // Update status của tin nhắn
    @Query("UPDATE messages SET status = :status WHERE id = :messageId")
    suspend fun updateMessageStatus(messageId: Long, status: Int)
    
    // Delete tin nhắn
    @Delete
    suspend fun deleteMessage(message: MessageEntity)
    
    // Delete tin nhắn theo ID
    @Query("DELETE FROM messages WHERE id = :messageId")
    suspend fun deleteMessageById(messageId: Long)
    
    // Delete tất cả tin nhắn của một thread
    @Query("DELETE FROM messages WHERE threadId = :threadId")
    suspend fun deleteAllMessagesByThread(threadId: Long)
    
    // Delete tin nhắn cũ hơn một timestamp
    @Query("DELETE FROM messages WHERE threadId = :threadId AND timestamp < :timestamp")
    suspend fun deleteOldMessages(threadId: Long, timestamp: Long)
    
    // Đếm số tin nhắn của một thread
    @Query("SELECT COUNT(*) FROM messages WHERE threadId = :threadId")
    suspend fun getMessageCountByThread(threadId: Long): Int
    
    // Lấy timestamp của tin nhắn cũ nhất
    @Query("SELECT MIN(timestamp) FROM messages WHERE threadId = :threadId")
    suspend fun getOldestMessageTimestamp(threadId: Long): Long?
    
    // Lấy timestamp của tin nhắn mới nhất
    @Query("SELECT MAX(timestamp) FROM messages WHERE threadId = :threadId")
    suspend fun getNewestMessageTimestamp(threadId: Long): Long?
    
    // Clear cache - xóa tin nhắn cũ hơn 7 ngày
    @Query("DELETE FROM messages WHERE lastUpdated < :timestamp")
    suspend fun clearOldCache(timestamp: Long)
    
    // Đánh dấu tin nhắn đã đọc
    @Query("UPDATE messages SET isRead = 1 WHERE id = :messageId")
    suspend fun markMessageAsRead(messageId: Long)
}
