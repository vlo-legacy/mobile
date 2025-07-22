package com.f19.model.response

data class CreateBlockedContactResponse(
    val data: BlockedContact,
    val code: Int,
    val message: String,
    val success: Boolean
) 