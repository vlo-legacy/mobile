package com.f19.model.response

data class GetBlockedContactsResponse(
    val data: BlockedContactsData,
    val code: Int,
    val message: String,
    val success: Boolean
)

data class BlockedContactsData(
    val content: List<BlockedContact>,
)

data class BlockedContact(
    val id: String,
    val primaryPhone: String?,
    val fileAs: String?
)

data class BlockedContactToDB(
    val id: String,
    val primaryPhone: String?,
    val fileAs: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val blockCount: Int
)