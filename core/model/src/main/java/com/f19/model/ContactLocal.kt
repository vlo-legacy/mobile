package com.f19.model

data class  ContactLocal (
    val id: String,
    val name: String,
    val phoneNumbers: String,
    val photoUri: String?,
    val starred: Int,
)