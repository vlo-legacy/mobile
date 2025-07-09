package com.f19.chat.create_message.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.chat.create_message.state.ContactModel
import com.f19.chat.create_message.state.CreateMessageState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CreateMessageViewModel : ViewModel() {

    private val _state = MutableStateFlow(CreateMessageState())
    val state = _state.asStateFlow()

    init {
        loadContacts()
    }

    fun onSearchQueryChange(query: String) {
        _state.update { it.copy(searchQuery = query) }
        filterContacts(query)
    }

    private fun filterContacts(query: String) {
        viewModelScope.launch {
            val filtered = sampleContacts().filter {
                it.name.contains(query, ignoreCase = true) || it.phoneNumber.contains(query)
            }
            _state.update { it.copy(contacts = filtered) }
        }
    }

    private fun loadContacts() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            delay(500) // Giả lập loading
            val contacts = sampleContacts()
            _state.update { it.copy(contacts = contacts, isLoading = false) }
        }
    }

    private fun sampleContacts(): List<ContactModel> = listOf(
        ContactModel("Nhà Máy Spam", "024 5558 3263", isSpam = true),
        ContactModel("Spam", "023 7775 5838", isSpam = true),
        ContactModel("A Khoa", "0389 356 271", isTrueCallerContact = true),
        ContactModel("D-t-long Dff", "0386 113 225", isTrueCallerContact = true),
        ContactModel("Diep Tr.", "0357 987 838", isTrueCallerContact = true),
        ContactModel("Huong Nguyen", "0938 553 692", isTrueCallerContact = true)
    )
}