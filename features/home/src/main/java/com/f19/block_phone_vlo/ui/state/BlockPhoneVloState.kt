package com.f19.block_phone_vlo.ui.state

import com.f19.call.model.contacts.Contact

data class BlockPhoneVloState(
    val allContacts:ArrayList<Contact> =  arrayListOf()
)