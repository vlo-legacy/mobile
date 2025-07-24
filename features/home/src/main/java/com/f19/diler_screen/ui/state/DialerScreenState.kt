package com.f19.diler_screen.ui.state

import com.f19.call.model.BlockedNumber
import com.f19.call.model.CallLogItem
import com.f19.call.model.RecentCall
import com.f19.call.model.SIMAccount
import com.f19.call.model.SIMInfo
import com.f19.call.model.contacts.Contact
import com.f19.phone.ui.state.Seg

data class DialerScreenState(
    val phoneCall:String="",
    val simAccounts: List<SIMInfo> = emptyList(),
    val showSelectSim: Boolean? = false,
    val allContacts: ArrayList<Contact> = arrayListOf(),
    val matchingContacts: List<Contact> = arrayListOf()
)