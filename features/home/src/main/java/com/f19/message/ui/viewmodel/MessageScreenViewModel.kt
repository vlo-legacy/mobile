package com.f19.message.ui.viewmodel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.message.ui.view.Conversation
import com.f19.message.ui.view.Message
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MessageScreenViewModel @Inject constructor(
    private val context: Context
) : ViewModel() {

    val conversations = mutableStateListOf<Conversation>()
    val currentConversation = mutableStateOf<List<Message>?>(null)
    val hasSmsPermission = mutableStateOf(
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED
    )

    init {
        if (hasSmsPermission.value) {
            loadConversations()
        }
    }

    fun loadConversations() {
        if (!hasSmsPermission.value) {
            conversations.clear()
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val cursor: Cursor? = context.contentResolver.query(
                    Uri.parse("content://sms/"),
                    arrayOf("thread_id", "address", "body", "date", "type", "read"),
                    null,
                    null,
                    "date DESC"
                )

                val threadMap = mutableMapOf<Long, MutableList<Message>>()
                cursor?.use {
                    val readColumnIndex = it.getColumnIndex("read")
                    while (it.moveToNext()) {
                        val threadId = it.getLong(it.getColumnIndexOrThrow("thread_id"))
                        val address = it.getString(it.getColumnIndexOrThrow("address"))
                        val body = it.getString(it.getColumnIndexOrThrow("body"))
                        val date = it.getLong(it.getColumnIndexOrThrow("date"))
                        val type = it.getInt(it.getColumnIndexOrThrow("type"))
                        val isSent = type == 2
                        val isRead = if (readColumnIndex >= 0) it.getInt(readColumnIndex) == 1 else true

                        val message = Message(
                            id = "$threadId-$date",
                            phoneNumber = address,
                            body = body,
                            timestamp = date,
                            isSent = isSent,
                            isRead = isRead
                        )
                        threadMap.getOrPut(threadId) { mutableListOf() }.add(message)
                    }
                }

                conversations.clear()
                threadMap.forEach { (_, messages) ->
                    val lastMessage = messages.last()
                    conversations.add(
                        Conversation(
                            phoneNumber = lastMessage.phoneNumber,
                            contactName = null,
                            lastMessage = lastMessage.body,
                            timestamp = lastMessage.timestamp,
                            unreadCount = messages.count { !it.isSent && !it.isRead }
                        )
                    )
                }
                cursor?.close()
            } catch (e: SecurityException) {
                hasSmsPermission.value = false
                conversations.clear()
            }
        }
    }

    fun loadConversation(phoneNumber: String) {
        if (!hasSmsPermission.value) {
            currentConversation.value = emptyList()
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val messages = context.contentResolver.query(
                    Uri.parse("content://sms/"),
                    arrayOf("address", "body", "date", "type", "read"),
                    "address = ?",
                    arrayOf(phoneNumber),
                    "date ASC"
                )?.use { cursor ->
                    val msgList = mutableListOf<Message>()
                    val readColumnIndex = cursor.getColumnIndex("read")
                    while (cursor.moveToNext()) {
                        val address = cursor.getString(cursor.getColumnIndexOrThrow("address"))
                        val body = cursor.getString(cursor.getColumnIndexOrThrow("body"))
                        val date = cursor.getLong(cursor.getColumnIndexOrThrow("date"))
                        val type = cursor.getInt(cursor.getColumnIndexOrThrow("type"))
                        val isRead = if (readColumnIndex >= 0) cursor.getInt(readColumnIndex) == 1 else true
                        msgList.add(
                            Message(
                                id = "$date",
                                phoneNumber = address,
                                body = body,
                                timestamp = date,
                                isSent = type == 2,
                                isRead = isRead
                            )
                        )
                    }
                    msgList
                }
                currentConversation.value = messages ?: emptyList()
            } catch (e: SecurityException) {
                hasSmsPermission.value = false
                currentConversation.value = emptyList()
            }
        }
    }

    fun sendMessage(phoneNumber: String, message: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val smsManager = android.telephony.SmsManager.getDefault()
                smsManager.sendTextMessage(phoneNumber, null, message, null, null)
                loadConversation(phoneNumber)
            } catch (e: SecurityException) {
                // Yêu cầu quyền SEND_SMS nếu cần
            }
        }
    }

    fun updatePermissionStatus() {
        hasSmsPermission.value = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED
        if (hasSmsPermission.value) {
            loadConversations()
        }
    }
}