package com.f19.model.response

data class DeleteBlockBySerialPhoneNumberResponse(
    val data: String? = null,
    val code: Int,
    val message: String,
    val success: Boolean
)
