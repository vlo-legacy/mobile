package com.f19.diler_screen.ui.state

//import com.f19.call.model.SIMInfo
import com.f19.call.model.contacts.Contact
import com.f19.model.SIMInfo

data class DialerScreenState(
    val phoneCall:String="",
    val simAccounts: List<SIMInfo> = emptyList(),
    val showCallUiHandle: Boolean = false,
    val allContacts: ArrayList<Contact> = arrayListOf(),
    val matchingContacts: List<Contact> = arrayListOf()
)