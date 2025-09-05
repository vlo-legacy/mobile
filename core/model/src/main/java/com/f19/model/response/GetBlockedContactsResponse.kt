package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class GetBlockedContactsResponse(
    @SerializedName("data")
    val data: BlockedContactsData?,
    @SerializedName("code")
    val code: Int?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
)

data class BlockedContactsData(
    @SerializedName("content")
    val content: List<BlockedContact>?
)

data class BlockedContact(
    @SerializedName("id")
    val id: String?,
    @SerializedName("primaryPhone")
    val primaryPhone: String?,
    @SerializedName("fileAs")
    val fileAs: String?
)

data class GetBlockedContactsDomainEntity(
    val data: BlockedContactsDataDomainEntity = BlockedContactsDataDomainEntity(),
    val code: Int = 0,
    val message: String = "",
    val success: Boolean = false
)

data class BlockedContactsDataDomainEntity(
    val content: List<BlockedContactDomainEntity> = emptyList()
)

data class BlockedContactDomainEntity(
    val id: String = "",
    val primaryPhone: String = "",
    val fileAs: String = ""
)

fun GetBlockedContactsResponse.toDomainEntity(): GetBlockedContactsDomainEntity {
    return GetBlockedContactsDomainEntity(
        data = this.data?.toDomainEntity() ?: BlockedContactsDataDomainEntity(),
        code = this.code ?: 0,
        message = this.message ?: "",
        success = this.success ?: false
    )
}

fun BlockedContactsData.toDomainEntity(): BlockedContactsDataDomainEntity {
    return BlockedContactsDataDomainEntity(
        content = this.content?.map { it.toDomainEntity() } ?: emptyList()
    )
}

fun BlockedContact.toDomainEntity(): BlockedContactDomainEntity {
    return BlockedContactDomainEntity(
        id = this.id ?: "",
        primaryPhone = this.primaryPhone ?: "",
        fileAs = this.fileAs ?: ""
    )
}


data class BlockedContactToDB(
    val id: String,
    val primaryPhone: String,
    val fileAs: String? = "",
    val createdAt: Long,
    val updatedAt: Long,
    val blockCount: Int
)