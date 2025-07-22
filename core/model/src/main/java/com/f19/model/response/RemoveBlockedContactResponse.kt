package com.f19.model.response

data class RemoveBlockedContactResponse(
    val data: String,
    val code: Int,
    val message: String,
    val success: Boolean
) 