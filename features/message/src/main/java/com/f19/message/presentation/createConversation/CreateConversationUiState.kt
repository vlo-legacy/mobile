package com.f19.message.presentation.createConversation


data class CreateConversationUiState(
    val searchText: String = "",
    val contacts: List<SmsContactItem>? = null,
    val isLoading: Boolean = true,
    val filteredContacts: List<SmsContactItem> = emptyList(),
    val groupedContacts: Map<String, List<SmsContactItem>>? = null
)