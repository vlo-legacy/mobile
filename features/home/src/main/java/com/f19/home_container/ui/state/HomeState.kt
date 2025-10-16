package com.f19.home_container.ui.state

import com.f19.call.model.CallLogItem
import com.f19.call.model.contacts.Contact
import com.f19.phone.ui.state.ProfileLoadingState

data class HomeState(
    var allLogs: List<CallLogItem> =  arrayListOf(),
    val contacts: List<Contact> = listOf(),
    val profileLoadingStates: Map<String, ProfileLoadingState> = emptyMap(),
)