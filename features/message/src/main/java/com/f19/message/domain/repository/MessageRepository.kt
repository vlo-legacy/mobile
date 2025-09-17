package com.f19.message.domain.repository

import android.content.Intent
import androidx.paging.PagingData
import androidx.paging.PagingSource
import com.f19.call.model.contacts.Contact
import com.f19.model.message.ConversationDomainEntity
import com.f19.message.domain.entity.ConversationFilterCriteria
import com.f19.message.domain.entity.MessageDetailEntity
import com.f19.model.common.Resource
import kotlinx.coroutines.flow.Flow

interface MessageRepository {
    fun getConversationPaginated(filterCriteria: ConversationFilterCriteria): Flow<PagingData<ConversationDomainEntity>>
    fun searchConversationPaginated(query: String): Flow<PagingData<ConversationDomainEntity>>
    fun getMessagePagingSource(threadId: Long): PagingSource<Int, MessageDetailEntity>
    suspend fun getLastMessageByThreadId(threadId: Long): MessageDetailEntity?
    suspend fun markThreadAsRead(threadId: Long)
    fun deleteConversationThread(threadIds: Set<Long>)
    fun deleteMessages(messageIds: List<Long>)
    suspend fun getContacts(): ArrayList<Contact>
    fun getThreadId(phoneNumber: String): Long
    suspend fun sendNewSms(address: String, messageBody: String, subscriptionId: Int? = null): Resource<Long>
    suspend fun retrySms(message: MessageDetailEntity): Resource<Long>
    suspend fun registerIncomingMessage(intent: Intent): MessageDetailEntity?
    suspend fun getContactNameByAddress(address: String): String?
    suspend fun getContactIdByAddress(address: String): Long?
}