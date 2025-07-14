package com.f19.phone.ui.state

import com.f19.call.model.BlockedNumber
import com.f19.call.model.CallLogItem
import com.f19.call.model.RecentCall
import com.f19.call.model.contacts.Contact

enum class Seg { ALL, BLOCKED, FAVORITE }

data class PhoneScreenState(
    val blockSuccess: Boolean = false,
    val unblockSuccess: Boolean = false,
    val isLoading: Boolean = false,
    var allLogs: List<CallLogItem> =  arrayListOf(),
    var searchQuery: String = "",
    var selectedSegment: Seg = Seg.ALL,
    var recentCalls : List<RecentCall> =  arrayListOf(),
    var recentCallsToBlock : List<RecentCall> =  arrayListOf(),
    var favoriteCalls : List<Contact> =  arrayListOf(),
    var selectBlockedNumber : BlockedNumber?=null,
    var blockContacts : List<BlockedNumber> =  arrayListOf(),
)