package com.f19.message.presentation.createConversation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.model.contacts.Contact
import com.f19.message.domain.repository.MessageRepository
import com.f19.message.presentation.chat.ChatScreenUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateNewConversationViewModel @Inject constructor(
    private val messageRepository: MessageRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateConversationUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadContacts()
    }

    fun updateSearchText(text: String) {
        _uiState.update{
            it.copy(searchText = text)
        }
        updateFilteredContacts()
    }

    private fun loadContacts() {
        viewModelScope.launch {
            try {
                val contacts = getContacts()
                _uiState.update{
                    it.copy(
                        contacts = contacts,
                        isLoading = false
                    )
                }
                updateFilteredContacts()
                updateGroupedContacts()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    private fun updateFilteredContacts() {
        val currentState = _uiState.value
        val filtered = if (currentState.searchText.isEmpty()) {
            emptyList()
        } else {
            currentState.contacts?.filter { contact ->
                contact.name.contains(currentState.searchText, ignoreCase = true) ||
                        contact.address.contains(currentState.searchText)
            } ?: emptyList()
        }
        _uiState.update{
            currentState.copy(filteredContacts = filtered)
        }
    }

    private fun updateGroupedContacts() {
        val currentState = _uiState.value
        val grouped = currentState.contacts
            ?.groupBy {
                if (it.name.isNotEmpty()) it.name.first().uppercaseChar().toString() else "#"
            }
            ?.toSortedMap()
        _uiState.update{ currentState.copy(groupedContacts = grouped)}
    }

    private suspend fun getContacts(): List<SmsContactItem> {
        val contacts = messageRepository.getContacts()
        return contacts.map { contact ->
            val phoneNumber = contact.phoneNumbers.firstOrNull()?.value ?: ""
            SmsContactItem(
                threadId = if (phoneNumber.isNotEmpty()) messageRepository.getThreadId(phoneNumber) else 0,
                address = phoneNumber,
                name = contact.name,
                avatarUri = contact.photoUri
            )
        }
    }

    fun getThreadId(phoneNumber: String) = messageRepository.getThreadId(phoneNumber)
}