package com.f19.model

data class  ContactLocal (
    val id: String,
    val name: String,
    val phoneNumbers: String,
    val photoUri: String?,
    val starred: Int,
    val lookupKey: String?,
    val contactId: Long,

//    id = this.id,
//    name = this.name,
//    phoneNumbers = listOf(com.f19.call.model.contacts.PhoneNumber(this.phoneNumber, this.phoneNumber)),
//    photoUri = this.photoUri,
//    starred = this.starred,
//    lookupKey = this.lookupKey,
//    contactId = this.contactId
)