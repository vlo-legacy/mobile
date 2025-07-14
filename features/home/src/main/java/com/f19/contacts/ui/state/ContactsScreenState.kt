package com.f19.contacts.ui.state

import com.f19.call.model.contacts.Contact

enum class Seg { MY_CONTACT, BLOCK_CONTACT }

data class ContactsScreenState(
    val allContacts:ArrayList<Contact> =  arrayListOf()
)