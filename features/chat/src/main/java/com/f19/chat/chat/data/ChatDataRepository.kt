package com.f19.chat.chat.data

import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.Telephony
import android.util.Log
import com.f19.chat.chat.model.ChatMessage
import com.f19.chat.chat.model.ChatMessageType
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatDataRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val contentResolver: ContentResolver = context.contentResolver

    /**
     * Load messages from database for a specific thread
     */
    suspend fun loadMessagesFromDatabase(threadId: Long): List<ChatMessage> {
        return try {
            val messages = mutableListOf<ChatMessage>()
            
            // Load SMS messages
            val smsUri = Uri.parse("content://sms")
            val smsSelection = "${Telephony.Sms.THREAD_ID} = ?"
            val smsSelectionArgs = arrayOf(threadId.toString())
            val smsProjection = arrayOf(
                Telephony.Sms._ID,
                Telephony.Sms.ADDRESS,
                Telephony.Sms.BODY,
                Telephony.Sms.DATE,
                Telephony.Sms.DATE_SENT,
                Telephony.Sms.READ,
                Telephony.Sms.SEEN,
                Telephony.Sms.TYPE,
                Telephony.Sms.SUBSCRIPTION_ID
            )
            
            contentResolver.query(smsUri, smsProjection, smsSelection, smsSelectionArgs, "${Telephony.Sms.DATE} DESC")?.use { cursor ->
                while (cursor.moveToNext()) {
                    val message = cursor.toChatMessage()
                    if (message != null) {
                        messages.add(message)
                    }
                }
            }
            
            // Sort messages by date (oldest first)
            messages.sortedBy { it.timestamp }
            
        } catch (e: Exception) {
            Log.e("ChatDataRepository", "Error loading messages from database", e)
            emptyList()
        }
    }

    /**
     * Save sent message to database
     */
    suspend fun saveSentMessageToDatabase(content: String, recipientPhone: String, threadId: Long): Uri? {
        return try {
            val values = ContentValues().apply {
                put(Telephony.Sms.ADDRESS, recipientPhone)
                put(Telephony.Sms.BODY, content)
                put(Telephony.Sms.DATE, System.currentTimeMillis())
                put(Telephony.Sms.DATE_SENT, System.currentTimeMillis())
                put(Telephony.Sms.READ, 1)
                put(Telephony.Sms.SEEN, 1)
                put(Telephony.Sms.SUBJECT, null as String?)
                put(Telephony.Sms.SUBSCRIPTION_ID, -1)
                put(Telephony.Sms.THREAD_ID, threadId)
                put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_SENT)
            }
            
            contentResolver.insert(Telephony.Sms.CONTENT_URI, values)
            
        } catch (e: Exception) {
            Log.e("ChatDataRepository", "Error saving sent message to database", e)
            null
        }
    }

    /**
     * Mark messages as read
     */
    suspend fun markMessagesAsRead(threadId: Long) {
        try {
            val values = ContentValues().apply {
                put(Telephony.Sms.READ, 1)
                put(Telephony.Sms.SEEN, 1)
            }
            
            val selection = "${Telephony.Sms.THREAD_ID} = ? AND ${Telephony.Sms.READ} = 0"
            val selectionArgs = arrayOf(threadId.toString())
            
            contentResolver.update(Telephony.Sms.CONTENT_URI, values, selection, selectionArgs)
            
        } catch (e: Exception) {
            Log.e("ChatDataRepository", "Error marking messages as read", e)
        }
    }

    /**
     * Get conversation info
     */
    suspend fun getConversationInfo(threadId: Long): ConversationInfo? {
        return try {
            val uri = Uri.parse("content://mms-sms/conversations/$threadId")
            val projection = arrayOf(
                Telephony.Threads.DATE,
                Telephony.Threads.MESSAGE_COUNT,
                Telephony.Threads.RECIPIENT_IDS
            )
            
            contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val dateIndex = cursor.getColumnIndex(Telephony.Threads.DATE)
                    val messageCountIndex = cursor.getColumnIndex(Telephony.Threads.MESSAGE_COUNT)
                    val recipientIdsIndex = cursor.getColumnIndex(Telephony.Threads.RECIPIENT_IDS)
                    
                    if (dateIndex >= 0 && messageCountIndex >= 0 && recipientIdsIndex >= 0) {
                        ConversationInfo(
                            threadId = threadId,
                            date = cursor.getLong(dateIndex),
                            messageCount = cursor.getInt(messageCountIndex),
                            recipientIds = cursor.getString(recipientIdsIndex) ?: ""
                        )
                    } else null
                } else null
            }
            
        } catch (e: Exception) {
            Log.e("ChatDataRepository", "Error getting conversation info", e)
            null
        }
    }

    /**
     * Get participants for a thread
     */
    suspend fun getParticipants(threadId: Long): List<String> {
        return try {
            val participants = mutableListOf<String>()
            
            val smsUri = Uri.parse("content://sms")
            val smsSelection = "${Telephony.Sms.THREAD_ID} = ?"
            val smsSelectionArgs = arrayOf(threadId.toString())
            val smsProjection = arrayOf(Telephony.Sms.ADDRESS)
            
            contentResolver.query(smsUri, smsProjection, smsSelection, smsSelectionArgs, null)?.use { cursor ->
                while (cursor.moveToNext()) {
                    val addressIndex = cursor.getColumnIndex(Telephony.Sms.ADDRESS)
                    if (addressIndex >= 0) {
                        val address = cursor.getString(addressIndex)
                        if (!address.isNullOrEmpty() && !participants.contains(address)) {
                            participants.add(address)
                        }
                    }
                }
            }
            
            participants
            
        } catch (e: Exception) {
            Log.e("ChatDataRepository", "Error getting participants", e)
            emptyList()
        }
    }

    private fun Cursor.toChatMessage(): ChatMessage? {
        return try {
            val idIndex = getColumnIndex(Telephony.Sms._ID)
            val addressIndex = getColumnIndex(Telephony.Sms.ADDRESS)
            val bodyIndex = getColumnIndex(Telephony.Sms.BODY)
            val dateIndex = getColumnIndex(Telephony.Sms.DATE)
            val typeIndex = getColumnIndex(Telephony.Sms.TYPE)
            val subscriptionIdIndex = getColumnIndex(Telephony.Sms.SUBSCRIPTION_ID)
            
            if (idIndex >= 0 && addressIndex >= 0 && bodyIndex >= 0 && dateIndex >= 0 && typeIndex >= 0) {
                ChatMessage(
                    id = getLong(idIndex),
                    content = getString(bodyIndex) ?: "",
                    timestamp = getLong(dateIndex),
                    isFromMe = getInt(typeIndex) == Telephony.Sms.MESSAGE_TYPE_SENT,
                    threadId = 0L, // Will be set by caller
                    senderPhoneNumber = getString(addressIndex) ?: "",
                    subscriptionId = if (subscriptionIdIndex >= 0) getInt(subscriptionIdIndex) else -1,
                    messageType = ChatMessageType.SMS
                )
            } else null
            
        } catch (e: Exception) {
            Log.e("ChatDataRepository", "Error converting cursor to ChatMessage", e)
            null
        }
    }

    data class ConversationInfo(
        val threadId: Long,
        val date: Long,
        val messageCount: Int,
        val recipientIds: String
    )
}
