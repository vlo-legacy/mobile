package com.f19.model.response

data class PersonalTaxDetailResponse(
    val data: PersonalTaxInfoRemoteDto?,
    val code: Int?,
    val message: String?,
    val success: Boolean?,
)
