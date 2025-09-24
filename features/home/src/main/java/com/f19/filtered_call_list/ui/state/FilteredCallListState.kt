package com.f19.filtered_call_list.ui.state

import com.f19.call.model.CallLogItem
import com.f19.call.model.RecentCall
import com.f19.call.model.contacts.Contact
import com.f19.phone.ui.state.ProfileLoadingState

data class FilteredCallListState(
    val page: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: String? = null,
    val isSuccess: Boolean = false,
    val allLogs: List<CallLogItem> = emptyList(),
    val allRecentCalls: List<RecentCall> = emptyList(),
    val profileLoadingStates: Map<String, ProfileLoadingState> = emptyMap(),
    // Selection mode data
    val selectedItems: Set<RecentCall> = emptySet(),
    val selectionMode: Boolean = false,
    val phoneNumber: String = "",
    val showCallUiHandle: Boolean = false,
    val showSetDefaultSim: Boolean = false,
    val allContacts: ArrayList<Contact> = arrayListOf(),
    val matchingContacts: List<Contact> = arrayListOf(),
    // Dial Pad data
    val searchPhoneNumber: String = "",
    val showDialPad: Boolean = false,
    // SIM data
    val simAccounts: List<com.f19.model.SIMInfo> = emptyList()
) 