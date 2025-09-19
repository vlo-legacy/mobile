package com.f19.contacts.ui.state

import com.f19.call.model.RecentCall
import com.f19.call.model.contacts.Contact
import com.f19.model.response.BlockedContactToDB

enum class Seg { MY_CONTACT, BLOCK_CONTACT, REPORTED_BANK_ACCOUNT }

data class ContactsScreenState(
    val searchQuery: String = "",
    val allContacts: ArrayList<Contact> = arrayListOf(),
    val filteredContacts: ArrayList<Contact> = arrayListOf(),
    val filteredBlockContacts: List<BlockedContactToDB> = arrayListOf(),
    val groupedContacts: Map<Char, List<Contact>> = emptyMap(),
    val isLoading: Boolean = false,
    var blockContactsVlo: List<BlockedContactToDB> = arrayListOf(),
    val segFilter: Seg = Seg.MY_CONTACT,
    var selectBlockedNumber: BlockedContactToDB? = null,
    val blockSuccess: Boolean = false,
    val unblockSuccess: Boolean = false,
    var recentCallsToBlock: List<RecentCall> = arrayListOf(),
)