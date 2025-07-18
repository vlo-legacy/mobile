package com.f19.chat.create_message.state

import com.f19.call.model.contacts.Contact

data class CreateMessageState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val contacts: List<ContactModel> = emptyList(),
    val allContacts: List<Contact> = emptyList(),
    val matchingContacts: List<Contact> = emptyList()
)

data class ContactModel(
    val name: String,
    val phoneNumber: String,
    val isSpam: Boolean = false,
    val isTrueCallerContact: Boolean = false
)