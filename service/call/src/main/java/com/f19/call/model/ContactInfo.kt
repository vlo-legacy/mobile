package com.f19.call.model

data class ContactInfo(
    val id: Long,
    val name: String,
    val phoneNumber: String,
    val photoUri: String?,
    val starred: Boolean,
    val firstName: String? = null,
    val lastName: String? = null,
    val countryCode: String? = null,
)