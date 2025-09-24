package com.f19.call.activity.dialpad

import com.f19.call.model.contacts.Contact
import com.f19.model.SIMInfo

data class DialpadScreenState(
    val matchingContacts: List<Contact> = arrayListOf(),
    val searchPhoneNumber: String="",
    val phoneCall:String="",
    val simAccounts: List<SIMInfo> = emptyList(),
    val showCallUiHandle: Boolean? = false,
    val allContacts: ArrayList<Contact> = arrayListOf(),
    val hasValidToken: Boolean = false,
)