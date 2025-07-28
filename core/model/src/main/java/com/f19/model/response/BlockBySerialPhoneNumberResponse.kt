package com.f19.model.response

data class BlockBySerialPhoneNumberResponse(
    val data: String,
    val code: Int,
    val message: String,
    val success: Boolean
) 