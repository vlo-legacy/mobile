package com.f19.model.response

data class GetBlockedContactsResponse(
    val data: BlockedContactsData,
    val code: Int,
    val message: String,
    val success: Boolean
)

data class BlockedContactsData(
    val content: List<BlockedContact>,
    val total: Int,
    val page: Int,
    val size: Int,
    val totalPages: Int
)

data class BlockedContact(
    val id: String,
    val name: String?,
    val givenName: String?,
    val phone: String?,
    val email: String?,
    val address: String?,
    val company: String?,
    val birthday: String?,
    val note: String?,
    val blocked: Boolean,
    val favorite: Boolean
) 