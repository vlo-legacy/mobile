package com.f19.model.response

data class SetGivenNameResponse(
    val data: String?,
    val code: Int,
    val message: String,
    val success: Boolean
) 