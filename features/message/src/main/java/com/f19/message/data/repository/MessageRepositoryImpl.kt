package com.f19.message.data.repository

import android.content.ContentUris
import android.content.Intent
import android.provider.Telephony
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import com.f19.call.model.contacts.Contact
import com.f19.message.data.local.datasource.BlockPhoneNumberLocalDataSource
import com.f19.message.data.local.datasource.MessageLocalDataSource
import com.f19.message.data.local.pagingsource.ConversationPagingSource
import com.f19.message.data.local.pagingsource.MessageDetailPagingSource
import com.f19.message.data.remote.MessageRemoteDataSource
import com.f19.model.message.ConversationDomainEntity
import com.f19.message.domain.entity.ConversationFilterCriteria
import com.f19.message.domain.entity.MessageDetailEntity
import com.f19.message.domain.repository.MessageRepository
import com.f19.model.common.Resource
import com.f19.model.common.UnknownException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

class MessageRepositoryImpl @Inject constructor(
    private val localDataSource: MessageLocalDataSource,
    private val blockPhoneNumberLocalDataSource: BlockPhoneNumberLocalDataSource,
    private val remoteDataSource: MessageRemoteDataSource,
) : MessageRepository {
    override fun getConversationPaginated(filterCriteria: ConversationFilterCriteria): Flow<PagingData<ConversationDomainEntity>> =
        Pager(
            config = PagingConfig(
                pageSize = MESSAGE_PAGE_SIZE,
                prefetchDistance = MESSAGE_PAGE_SIZE / 2,
                initialLoadSize = MESSAGE_PAGE_SIZE,
            ),
            pagingSourceFactory = {
                ConversationPagingSource(
                    localDataSource = localDataSource,
                    blockPhoneNumberLocalDataSource = blockPhoneNumberLocalDataSource,
                    filterCriteria = filterCriteria
                )
            }
        ).flow

    override fun searchConversationPaginated(query: String): Flow<PagingData<ConversationDomainEntity>> =
        Pager(
            config = PagingConfig(
                pageSize = MESSAGE_PAGE_SIZE,
                prefetchDistance = MESSAGE_PAGE_SIZE / 2,
                initialLoadSize = MESSAGE_PAGE_SIZE,
            ),
            pagingSourceFactory = {
                ConversationPagingSource(
                    localDataSource = localDataSource,
                    blockPhoneNumberLocalDataSource = blockPhoneNumberLocalDataSource,
                    query = query
                )
            }
        ).flow

    override fun getMessagePagingSource(threadId: Long): PagingSource<Int, MessageDetailEntity> =
        MessageDetailPagingSource(localDataSource, threadId)

    override suspend fun getLastMessageByThreadId(threadId: Long): MessageDetailEntity? =
        localDataSource.getMessagesByThreadId(threadId, pageSize = 1, offset = 0).firstOrNull()

    override suspend fun markThreadAsRead(threadId: Long) = localDataSource.markConversationAsRead(threadId)

    override suspend fun sendNewSms(address: String, messageBody: String, subscriptionId: Int?): Resource<Long> {
        val messageUri = localDataSource.insertMessage(
            address = address,
            messageBody = messageBody,
            messageType = Telephony.Sms.MESSAGE_TYPE_OUTBOX,
            status = Telephony.Sms.STATUS_PENDING,
            subscriptionId = subscriptionId
        )

        return if (messageUri != null) {
            val id = ContentUris.parseId(messageUri)
            try {
                remoteDataSource.sendSms(
                    address = address,
                    messageBody = messageBody,
                    messageUri = messageUri,
                    subscriptionId = subscriptionId
                )
                Resource.success(id)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                localDataSource.updateMessageStatus(
                    messageUri = messageUri,
                    newStatus = Telephony.Sms.STATUS_FAILED
                )
                Resource.error(
                    UnknownException(
                        error = null,
                        message = e.message ?: "Unknown error occurred while sending SMS",
                        requestUrl = ""
                    )
                )
            }
        } else {
            Resource.error(
                UnknownException(
                    error = null,
                    message = "Failed to insert message into local database",
                    requestUrl = ""
                )
            )
        }
    }

    override suspend fun retrySms(message: MessageDetailEntity): Resource<Long> {
        val messageUri = ContentUris.withAppendedId(Telephony.Sms.CONTENT_URI, message.id)

        localDataSource.updateMessageStatus(messageUri, Telephony.Sms.STATUS_PENDING)

        return try {
            remoteDataSource.sendSms(
                address = message.address,
                messageBody = message.body,
                messageUri = messageUri,
                subscriptionId = message.subscriptionId
            )
            Resource.success(message.id)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            localDataSource.updateMessageStatus(messageUri, Telephony.Sms.STATUS_FAILED)
            Resource.error(
                UnknownException(
                    error = null,
                    message = e.message ?: "Unknown error occurred while retrying SMS",
                    requestUrl = ""
                )
            )

        }
    }

    override suspend fun registerIncomingMessage(intent: Intent): MessageDetailEntity? {
        return localDataSource.registerIncomingMessage(intent)
    }

    override suspend fun getContactNameByAddress(address: String): String? {
        return localDataSource.getContactByAddress(address)?.displayName
    }
    override suspend fun getContactIdByAddress(address: String): Long? {
        return localDataSource.getContactByAddress(address)?.contactId
    }

    override suspend fun getContacts(): ArrayList<Contact> = withContext(Dispatchers.IO) {
        localDataSource.getContacts()
    }

    override fun getThreadId(phoneNumber: String): Long {
        return localDataSource.getThreadIdByPhoneNumber(phoneNumber)
    }

    override fun deleteConversationThread(threadIds: Set<Long>) {
        localDataSource.deleteConversationThread(threadIds)
    }

    override fun deleteMessages(messageIds: List<Long>) {
        localDataSource.deleteMessages(messageIds)
    }

    companion object {
        const val MESSAGE_PAGE_SIZE = 20
    }
}