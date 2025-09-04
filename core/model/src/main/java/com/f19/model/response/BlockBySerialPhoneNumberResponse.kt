package com.f19.model.response

data class BlockBySerialPhoneNumberResponse(
    val data: String?,
    val code: Int?,
    val message: String?,
    val success: Boolean?
)

data class BlockBySerialPhoneNumberDomainEntity(
    val data: String = "",
)

fun BlockBySerialPhoneNumberResponse.toDomainEntity() = BlockBySerialPhoneNumberDomainEntity(
    data = data.orEmpty(),
)