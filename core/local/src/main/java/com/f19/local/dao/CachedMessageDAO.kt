package com.f19.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.f19.local.model.CachedMessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CachedMessageDAO {

    @Query("SELECT * FROM cached_messages WHERE thread_id = :threadId ORDER BY timestamp ASC LIMIT 30")
    fun getThreadMessages(threadId: Long): List<CachedMessageEntity>

    @Query("SELECT * FROM cached_messages WHERE thread_id = :threadId ORDER BY timestamp ASC")
    fun getThreadMessagesFlow(threadId: Long): Flow<List<CachedMessageEntity>?>

    @Upsert
    fun insertMessage(vararg message: CachedMessageEntity)

    @Upsert
    fun insertMessages(messages: List<CachedMessageEntity>)

    @Query("UPDATE cached_messages SET status = :status WHERE id = :messageId")
    suspend fun updateMessageStatus(messageId: String, status: String)

    @Query("DELETE FROM cached_messages WHERE thread_id = :threadId")
    fun deleteThreadMessages(threadId: Long)

    @Query("DELETE FROM cached_messages WHERE id = :messageId")
    fun deleteMessage(messageId: String)
}
