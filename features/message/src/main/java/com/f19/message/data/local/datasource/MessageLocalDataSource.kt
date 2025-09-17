package com.f19.message.data.local.datasource

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import android.provider.Telephony
import androidx.collection.LruCache
import androidx.core.net.toUri
import android.telephony.PhoneNumberUtils
import android.util.Log
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.call.model.contacts.Contact
import com.f19.message.data.local.entity.ContactInfo
import com.f19.message.data.local.entity.ConversationContact
import com.f19.message.data.local.entity.RawConversation
import com.f19.message.domain.entity.ConversationFilterCriteria
import com.f19.message.domain.entity.MessageDetailEntity
import com.f19.message.sms.SmsReceiver.Companion.KEY_SUBSCRIPTION
import com.f19.model.message.ConversationDomainEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class MessageLocalDataSource @Inject constructor(@ApplicationContext private val context: Context) {
    private val contactCache = LruCache<String, ContactInfo>(100)

    companion object {
        private val SMS_PROJECTION = arrayOf(
            Telephony.Sms._ID,
            Telephony.Sms.THREAD_ID,
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE,
            Telephony.Sms.TYPE,
            Telephony.Sms.READ,
            Telephony.Sms.STATUS,
            Telephony.Sms.SUBSCRIPTION_ID
        )

        private val CONVERSATION_PROJECTION = arrayOf(
            Telephony.Threads._ID,
            Telephony.Threads.RECIPIENT_IDS,
            Telephony.Threads.SNIPPET,
            Telephony.Threads.DATE,
            Telephony.Threads.READ,
            Telephony.Threads.MESSAGE_COUNT,
        )

        private val CONTACT_PROJECTION = arrayOf(
            ContactsContract.PhoneLookup.DISPLAY_NAME,
            ContactsContract.PhoneLookup.PHOTO_THUMBNAIL_URI,
            ContactsContract.PhoneLookup._ID
        )

        private val CANONICAL_ADDRESSES_URI = "content://mms-sms/canonical-addresses".toUri()
    }

    suspend fun getMessagesByThreadId(
        threadId: Long,
        pageSize: Int,
        offset: Int,
    ): List<MessageDetailEntity> = withContext(Dispatchers.IO) {
        val messages = ArrayList<MessageDetailEntity>(pageSize)

        val selection = "${Telephony.Sms.THREAD_ID} = ?"
        val selectionArgs = arrayOf(threadId.toString())
        val sortOrder = "${Telephony.Sms.DATE} DESC LIMIT $pageSize OFFSET $offset"

        context.contentResolver.query(
            Telephony.Sms.CONTENT_URI,
            SMS_PROJECTION,
            selection,
            selectionArgs,
            sortOrder
        )?.use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow(Telephony.Sms._ID)
            val addressIndex = cursor.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
            val bodyIndex = cursor.getColumnIndexOrThrow(Telephony.Sms.BODY)
            val dateIndex = cursor.getColumnIndexOrThrow(Telephony.Sms.DATE)
            val typeIndex = cursor.getColumnIndexOrThrow(Telephony.Sms.TYPE)
            val readIndex = cursor.getColumnIndexOrThrow(Telephony.Sms.READ)
            val statusIndex = cursor.getColumnIndexOrThrow(Telephony.Sms.STATUS)
            val subscriptionIdIndex = cursor.getColumnIndexOrThrow(Telephony.Sms.SUBSCRIPTION_ID)
            while (cursor.moveToNext()) {
                messages.add(
                    MessageDetailEntity(
                        id = cursor.getLong(idIndex),
                        threadId = threadId,
                        address = cursor.getString(addressIndex) ?: "",
                        body = cursor.getString(bodyIndex) ?: "",
                        date = cursor.getLong(dateIndex),
                        read = cursor.getInt(readIndex) == 1,
                        subscriptionId = cursor.getInt(subscriptionIdIndex),
                        direction = when (cursor.getInt(typeIndex)) {
                            Telephony.Sms.MESSAGE_TYPE_INBOX, Telephony.Sms.MESSAGE_TYPE_ALL -> MessageDetailEntity.Direction.INCOMING
                            else -> MessageDetailEntity.Direction.OUTGOING
                        },
                        status = when (cursor.getInt(statusIndex)) {
                            Telephony.Sms.STATUS_PENDING -> MessageDetailEntity.Status.PENDING
                            Telephony.Sms.STATUS_FAILED -> MessageDetailEntity.Status.FAILED
                            else -> MessageDetailEntity.Status.SENT
                        }
                    )
                )
            }
        }
        messages
    }

    suspend fun getConversationsPaginated(
        pageSize: Int,
        offset: Int,
        query: String? = null,
        filterCriteria: ConversationFilterCriteria?,
    ): List<ConversationDomainEntity> = withContext(Dispatchers.IO) {
        val rawConversations = fetchRawConversations(
            limit = pageSize,
            offset = offset,
            query = query,
            isUnreadOnly = filterCriteria == ConversationFilterCriteria.UNREAD
        )

        if (rawConversations.isEmpty()) {
            return@withContext emptyList()
        }

        val threadIds = rawConversations.map { it.threadId }
        val recipientIds = rawConversations.map { it.recipientIds }

        val unreadCountsMap = getUnreadCountsInBulk(threadIds)
        val contactsMap = getContactsInBulk(recipientIds)

        val finalConversations = rawConversations
            .asSequence()
            .map { raw ->
                val conversationContact = contactsMap[raw.recipientIds]
                    ?: return@map null

                ConversationDomainEntity(
                    threadId = raw.threadId,
                    address = conversationContact.address,
                    snippet = raw.snippet,
                    date = raw.date,
                    read = raw.read,
                    contactName = conversationContact.contactName ?: "",
                    avatarUri = conversationContact.avatarUri,
                    unreadCount = unreadCountsMap[raw.threadId] ?: 0
                )
            }

        return@withContext finalConversations.filterNotNull().toList()
    }

    private fun fetchRawConversations(
        limit: Int,
        offset: Int,
        isUnreadOnly: Boolean,
        query: String? = null,
    ): List<RawConversation> {
        val conversations = ArrayList<RawConversation>(limit)
        val uri = Telephony.Threads.CONTENT_URI.buildUpon()
            .appendQueryParameter("simple", "true")
            .build()

        val threadIds = mutableSetOf<Long>()
        val smsConversationSelectionArgs: Array<String>? = if (query.isNullOrBlank()) null else arrayOf("%${query.trim()}%", "%${query.trim()}%")
        context.contentResolver.query(
            Telephony.Sms.Conversations.CONTENT_URI,
            arrayOf(Telephony.Sms.Conversations.THREAD_ID),
            when {
                isUnreadOnly -> "${Telephony.Sms.Conversations.READ} = 0"
                query.isNullOrBlank() -> null
                else -> "${Telephony.Sms.Conversations.BODY} LIKE ? COLLATE NOCASE OR ${Telephony.Sms.Conversations.ADDRESS} LIKE ? COLLATE NOCASE"
            },
            smsConversationSelectionArgs,
            "${Telephony.Sms.Conversations.DATE} DESC LIMIT $limit OFFSET $offset"
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val idIndex = cursor.getColumnIndexOrThrow(Telephony.Sms.Conversations.THREAD_ID)
                threadIds.add(cursor.getLong(idIndex))
            }
        }

        val placeholders = threadIds.joinToString(",") { "?" }
        val selection = "${Telephony.Threads._ID} IN ($placeholders)"
        val selectionArgs = threadIds.map { it.toString() }.toTypedArray()
        val sortOrder = "${Telephony.Threads.DATE} DESC"
        context.contentResolver.query(
            uri,
            CONVERSATION_PROJECTION,
            selection,
            selectionArgs,
            sortOrder
        )?.use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow(Telephony.Threads._ID)
            val recipientIdsIndex = cursor.getColumnIndexOrThrow(Telephony.Threads.RECIPIENT_IDS)
            val snippetIndex = cursor.getColumnIndexOrThrow(Telephony.Threads.SNIPPET)
            val dateIndex = cursor.getColumnIndexOrThrow(Telephony.Threads.DATE)
            val readIndex = cursor.getColumnIndexOrThrow(Telephony.Threads.READ)
            val messageCountIndex = cursor.getColumnIndexOrThrow(Telephony.Threads.MESSAGE_COUNT)

            while (cursor.moveToNext()) {
                val messageCount = cursor.getInt(messageCountIndex)
                if (messageCount > 0) {
                    val recipientIds = cursor.getString(recipientIdsIndex)
                    if (recipientIds.isNullOrBlank().not() && recipientIds.contains(" ").not()) {
                        conversations.add(
                            RawConversation(
                                threadId = cursor.getLong(idIndex),
                                snippet = cursor.getString(snippetIndex) ?: "",
                                date = cursor.getLong(dateIndex),
                                read = cursor.getInt(readIndex) == 1,
                                recipientIds = recipientIds
                            )
                        )
                    }
                }
            }
        }
        return conversations
    }

    private fun getUnreadCountsInBulk(threadIds: List<Long>): Map<Long, Int> {
        if (threadIds.isEmpty()) return emptyMap()

        val unreadCounts = HashMap<Long, Int>(threadIds.size)
        val placeholders = threadIds.joinToString(",") { "?" }
        val selection =
            "${Telephony.Sms.THREAD_ID} IN ($placeholders) AND ${Telephony.Sms.READ} = 0"
        val selectionArgs = threadIds.map { it.toString() }.toTypedArray()

        context.contentResolver.query(
            Telephony.Sms.CONTENT_URI,
            arrayOf(Telephony.Sms.THREAD_ID),
            selection,
            selectionArgs,
            null
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val threadId = cursor.getLong(0)
                unreadCounts[threadId] = (unreadCounts[threadId] ?: 0) + 1
            }
        }
        return unreadCounts
    }

    private fun getContactsInBulk(recipientIds: List<String>): Map<String, ConversationContact> {
        if (recipientIds.isEmpty()) return emptyMap()

        val result = mutableMapOf<String, ConversationContact>()

        val idPlaceholders = recipientIds.joinToString(",") { "?" }
        val idSelection = "${Telephony.CanonicalAddressesColumns._ID} IN ($idPlaceholders)"
        val selectionArgs = recipientIds.toTypedArray()
        context.contentResolver.query(
            CANONICAL_ADDRESSES_URI,
            null,
            idSelection,
            selectionArgs,
            null
        )?.use { cursor ->
            val recipientIdColumnIndex = cursor.getColumnIndexOrThrow(Telephony.CanonicalAddressesColumns._ID)
            val addressColumnIndex = cursor.getColumnIndexOrThrow(Telephony.CanonicalAddressesColumns.ADDRESS)

            while (cursor.moveToNext()) {
                val recipientId = cursor.getString(recipientIdColumnIndex)
                if (!result.containsKey(recipientId)) {
                    val address = cursor.getString(addressColumnIndex)
                    if (address != null) {
                        val contact = getContactByAddress(address)
                        result[recipientId] = ConversationContact(
                            address = address,
                            contactName = contact?.displayName,
                            avatarUri = contact?.photoUri
                        )
                    }
                }
            }
        }

        return result
    }

    suspend fun insertMessage(
        address: String,
        messageBody: String,
        messageType: Int,
        status: Int = Telephony.Sms.STATUS_NONE,
        subscriptionId: Int? = null,
    ): Uri? = withContext(Dispatchers.IO) {
        try {
            val values = ContentValues().apply {
                put(Telephony.Sms.ADDRESS, address)
                put(Telephony.Sms.BODY, messageBody)
                put(Telephony.Sms.READ, 1)
                put(Telephony.Sms.DATE, System.currentTimeMillis())
                put(Telephony.Sms.TYPE, messageType)
                put(Telephony.Sms.STATUS, status)
                subscriptionId?.let {
                    put(Telephony.Sms.SUBSCRIPTION_ID, it)
                }
            }

            when (messageType) {
                Telephony.Sms.MESSAGE_TYPE_SENT -> context.contentResolver.insert(Telephony.Sms.Sent.CONTENT_URI, values)
                Telephony.Sms.MESSAGE_TYPE_FAILED -> context.contentResolver.insert(Telephony.Sms.CONTENT_URI, values)
                else -> context.contentResolver.insert(Telephony.Sms.CONTENT_URI, values)
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            null
        }
    }

    suspend fun updateMessageStatus(messageUri: Uri, newStatus: Int) = withContext(Dispatchers.IO) {
        val values = ContentValues().apply {
            put(Telephony.Sms.STATUS, newStatus)
            put(Telephony.Sms.DATE, System.currentTimeMillis())
        }
        context.contentResolver.update(messageUri, values, null, null)
    }

    suspend fun markConversationAsRead(threadId: Long) {
        withContext(Dispatchers.IO) {
            try {
                val values = ContentValues().apply {
                    put(Telephony.Sms.READ, 1)
                }

                val selection = "${Telephony.Sms.THREAD_ID} = ? AND ${Telephony.Sms.READ} = 0"
                val selectionArgs = arrayOf(threadId.toString())

                context.contentResolver.update(
                    Telephony.Sms.CONTENT_URI,
                    values,
                    selection,
                    selectionArgs
                )
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    suspend fun getContacts(): ArrayList<Contact> = withContext(Dispatchers.IO) {
        suspendCoroutine { continuation ->
            val privateCursor = context.getMyContactsCursor(favoritesOnly = false, withPhoneNumbersOnly = true)
            ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
                val allContacts = contacts

                if (SMT_PRIVATE !in context.baseConfig.ignoredContactSources) {
                    val privateContacts = MyContactsContentProvider.getContacts(context, privateCursor)
                    if (privateContacts.isNotEmpty()) {
                        allContacts.addAll(privateContacts)
                        allContacts.sort()
                    }
                }
                continuation.resume(allContacts)
            }
        }
    }

    fun deleteConversationThread(threadIds: Set<Long>) {
        try {
            if (threadIds.isEmpty()) return

            val inClause = threadIds.joinToString(",") { "?" }
            val selection = "${Telephony.Sms.THREAD_ID} IN ($inClause)"
            val selectionArgs = threadIds.map { it.toString() }.toTypedArray()

            context.contentResolver.delete(Telephony.Sms.CONTENT_URI, selection, selectionArgs)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
        }
    }

    fun deleteMessages(messageIds: List<Long>) {
        try {
            if (messageIds.isEmpty()) return

            val inClause = messageIds.joinToString(",") { "?" }
            val selection = "${Telephony.Sms._ID} IN ($inClause)"
            val selectionArgs = messageIds.map { it.toString() }.toTypedArray()

            context.contentResolver.delete(Telephony.Sms.CONTENT_URI, selection, selectionArgs)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
        }
    }

    suspend fun registerIncomingMessage(
        intent: Intent,
    ): MessageDetailEntity? = withContext(Dispatchers.IO) {
        try {
            val messageId = System.currentTimeMillis()
            val bundle = intent.extras
            val subscriptionId = bundle?.getInt(KEY_SUBSCRIPTION, -1) ?: -1

            var address = ""
            val bodyBuffer = StringBuilder()
            var dateSent: Long = 0
            val date = System.currentTimeMillis()
            for (currentSMS in Telephony.Sms.Intents.getMessagesFromIntent(intent)) {
                address = currentSMS.displayOriginatingAddress
                val textMessage = currentSMS.displayMessageBody
                dateSent = currentSMS.timestampMillis
                bodyBuffer.append(textMessage)
            }

            val body = bodyBuffer.toString()

            val contentValues = ContentValues().apply {
                put(Telephony.Sms._ID, messageId)
                put(Telephony.TextBasedSmsColumns.ADDRESS, address)
                put(Telephony.TextBasedSmsColumns.BODY, body)
                put(Telephony.TextBasedSmsColumns.SUBSCRIPTION_ID, subscriptionId)
                put(Telephony.TextBasedSmsColumns.DATE_SENT, dateSent)
                put(Telephony.TextBasedSmsColumns.DATE, date)
                put(Telephony.TextBasedSmsColumns.READ, 0)
                put(
                    Telephony.TextBasedSmsColumns.TYPE,
                    Telephony.TextBasedSmsColumns.MESSAGE_TYPE_INBOX
                )
            }

            val uri = context.contentResolver.insert(
                Telephony.Sms.CONTENT_URI,
                contentValues
            )

            if (uri != null) {
                val threadId = getThreadIdFromUri(uri)

                return@withContext MessageDetailEntity(
                    threadId = threadId,
                    id = messageId,
                    body = body,
                    address = address,
                    subscriptionId = subscriptionId,
                    date = date,
                    direction = MessageDetailEntity.Direction.INCOMING,
                    read = false,
                    status = MessageDetailEntity.Status.SENT,
                    isStarred = false
                )
            }

            return@withContext null
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            return@withContext null
        }
    }

    fun getThreadIdByPhoneNumber(phoneNumber: String): Long {
        return Telephony.Threads.getOrCreateThreadId(context, phoneNumber)
    }

    private fun getThreadIdFromUri(uri: Uri): Long {
        return try {
            context.contentResolver.query(
                uri,
                arrayOf(Telephony.Sms.THREAD_ID),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    cursor.getLong(0)
                } else {
                    -1L
                }
            } ?: -1L
        } catch (e: Exception) {
            -1L
        }
    }

    fun getContactByAddress(address: String): ContactInfo? {
        return try {
            if (contactCache[address] != null) {
                return contactCache[address]
            }
            val uri = Uri.withAppendedPath(
                ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                Uri.encode(address)
            )

            context.contentResolver.query(
                uri,
                CONTACT_PROJECTION,
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(ContactsContract.PhoneLookup.DISPLAY_NAME)
                    val photoIndex = cursor.getColumnIndex(ContactsContract.PhoneLookup.PHOTO_THUMBNAIL_URI)
                    val idIndex = cursor.getColumnIndex(ContactsContract.PhoneLookup._ID)
                    if (nameIndex >= 0) {
                        val name = cursor.getString(nameIndex)
                        if (name != null && name != address) {
                            val res = ContactInfo(
                                displayName = name,
                                photoUri = if (photoIndex >= 0) cursor.getString(photoIndex) else null,
                                contactId = if (idIndex >= 0) cursor.getLong(idIndex) else 0L
                            )
                            contactCache.put(address, res)
                            return res
                        }
                    }
                }
            }
            null
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            null
        }
    }
}