package com.f19.model.request

data class CreateBlockedContactRequest(
    val name: String?,
    val phone: String?,
    val address: String?,
    val company: String?,
    val birthday: String?,
    val email: String?,
    val note: String?,
) 