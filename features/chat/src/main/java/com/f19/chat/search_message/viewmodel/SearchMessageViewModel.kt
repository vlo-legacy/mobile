package com.f19.chat.search_message.viewmodel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Telephony
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.call.model.contacts.Contact
import com.f19.chat.search_message.state.MessageSearchResult
import com.f19.chat.search_message.state.SearchMessageState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SearchMessageViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(SearchMessageState())
    val state: StateFlow<SearchMessageState> = _state.asStateFlow()

    private val _allContacts = MutableStateFlow<List<Contact>>(emptyList())

    init {
        loadContacts()
    }

    fun onSearchQueryChange(query: String) {
        _state.update { it.copy(searchQuery = query) }
        if (query.isNotBlank()) {
            searchMessages(query)
        } else {
            _state.update { it.copy(searchResults = emptyList(), hasSearched = false) }
        }
    }

    private fun loadContacts() {
            val privateCursor =
                context.getMyContactsCursor(favoritesOnly = false, withPhoneNumbersOnly = true)
            ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
                val allContacts = contacts

                if (SMT_PRIVATE !in context.baseConfig.ignoredContactSources) {
                    val privateContacts = MyContactsContentProvider.getContacts(context, privateCursor)
                    if (privateContacts.isNotEmpty()) {
                        allContacts.addAll(privateContacts)
                        allContacts.sort()
                    }
                }

            _allContacts.value = allContacts
        }
    }

    private fun findContactNameByPhoneNumber(phoneNumber: String): String? {
        val cleanedQuery = phoneNumber.replace(" ", "").replace("-", "").replace("(", "").replace(")", "")
        
        return _allContacts.value.find { contact ->
            contact.phoneNumbers.any { phone ->
                val cleanedPhone = phone.value.replace(" ", "").replace("-", "").replace("(", "").replace(")", "")
                cleanedPhone.contains(cleanedQuery) || cleanedQuery.contains(cleanedPhone)
            }
        }?.name
    }

    private fun searchMessages(query: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            
            if (!hasPermission()) {
                _state.update { 
                    it.copy(
                        isLoading = false, 
                        error = "Không có quyền đọc tin nhắn",
                        hasSearched = true
                    ) 
                }
                return@launch
            }

            try {
                val results = withContext(Dispatchers.IO) {
                    searchMessagesInDatabase(query)
                }
                
                _state.update { 
                    it.copy(
                        isLoading = false,
                        searchResults = results,
                        hasSearched = true,
                        error = null
                    ) 
                }
            } catch (e: Exception) {
                _state.update { 
                    it.copy(
                        isLoading = false,
                        error = "Lỗi khi tìm kiếm: ${e.message}",
                        hasSearched = true
                    ) 
                }
            }
        }
    }

    private fun searchMessagesInDatabase(query: String): List<MessageSearchResult> {
        val results = mutableListOf<MessageSearchResult>()
        
        val cursor = context.contentResolver.query(
            Telephony.Sms.CONTENT_URI,
            arrayOf(
                Telephony.Sms._ID,
                Telephony.Sms.ADDRESS,
                Telephony.Sms.BODY,
                Telephony.Sms.DATE,
                Telephony.Sms.TYPE,
                Telephony.Sms.THREAD_ID
            ),
            "${Telephony.Sms.BODY} LIKE ?",
            arrayOf("%$query%"),
            "${Telephony.Sms.DATE} DESC"
        )

        cursor?.use {
            val idIndex = it.getColumnIndex(Telephony.Sms._ID)
            val addressIndex = it.getColumnIndex(Telephony.Sms.ADDRESS)
            val bodyIndex = it.getColumnIndex(Telephony.Sms.BODY)
            val dateIndex = it.getColumnIndex(Telephony.Sms.DATE)
            val typeIndex = it.getColumnIndex(Telephony.Sms.TYPE)
            val threadIdIndex = it.getColumnIndex(Telephony.Sms.THREAD_ID)

            while (it.moveToNext() && results.size < 100) { // Giới hạn 100 kết quả
                val messageId = it.getString(idIndex) ?: ""
                val phoneNumber = it.getString(addressIndex) ?: ""
                val messageBody = it.getString(bodyIndex) ?: ""
                val timestamp = it.getLong(dateIndex)
                val type = it.getInt(typeIndex)
                val threadId = it.getLong(threadIdIndex)
                val isSent = type == Telephony.Sms.MESSAGE_TYPE_SENT
                
                val contactName = findContactNameByPhoneNumber(phoneNumber)

                results.add(
                    MessageSearchResult(
                        messageId = messageId,
                        messageBody = messageBody,
                        phoneNumber = phoneNumber,
                        contactName = contactName,
                        timestamp = timestamp,
                        threadId = threadId,
                        isSent = isSent
                    )
                )
            }
        }

        return results
    }

    private fun hasPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun clearSearch() {
        _state.update { 
            it.copy(
                searchQuery = "",
                searchResults = emptyList(),
                hasSearched = false,
                error = null
            ) 
        }
    }
}