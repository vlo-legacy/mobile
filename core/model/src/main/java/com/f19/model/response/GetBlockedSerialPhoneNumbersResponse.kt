package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class GetBlockedSerialPhoneNumbersResponse(
    @SerializedName("data")
    val data: BlockedSerialPhoneNumbersData?,
    @SerializedName("code")
    val code: Int?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
)

data class BlockedSerialPhoneNumbersData(
    @SerializedName("content")
    val content: List<BlockedSerialPhoneNumberItem>?,
    @SerializedName("total")
    val total: Int?,
    @SerializedName("page")
    val page: Int?,
    @SerializedName("size")
    val size: Int?,
    @SerializedName("totalPages")
    val totalPages: Int?
)

data class BlockedSerialPhoneNumberItem(
    @SerializedName("id")
    val id: String?,
    @SerializedName("serialType")
    val serialType: String?,
    @SerializedName("phoneNumberValid")
    val phoneNumberValid: String?,
    @SerializedName("createdAt")
    val createdAt: String?
)

data class GetBlockedSerialPhoneNumbersDomainEntity(
    val data: BlockedSerialPhoneNumbersDataDomainEntity = BlockedSerialPhoneNumbersDataDomainEntity(),
    val code: Int = 0,
    val message: String = "",
    val success: Boolean = false
)

data class BlockedSerialPhoneNumbersDataDomainEntity(
    val content: List<BlockedSerialPhoneNumberItemDomainEntity> = emptyList(),
    val total: Int = 0,
    val page: Int = 0,
    val size: Int = 0,
    val totalPages: Int = 0
)

data class BlockedSerialPhoneNumberItemDomainEntity(
    val id: String = "",
    val serialType: String = "",
    val phoneNumberValid: String = "",
    val createdAt: String = ""
)

fun GetBlockedSerialPhoneNumbersResponse.toDomainEntity(): GetBlockedSerialPhoneNumbersDomainEntity {
    return GetBlockedSerialPhoneNumbersDomainEntity(
        data = this.data?.toDomainEntity() ?: BlockedSerialPhoneNumbersDataDomainEntity(),
        code = this.code ?: 0,
        message = this.message ?: "",
        success = this.success ?: false
    )
}

fun BlockedSerialPhoneNumbersData.toDomainEntity(): BlockedSerialPhoneNumbersDataDomainEntity {
    return BlockedSerialPhoneNumbersDataDomainEntity(
        content = this.content?.map { it.toDomainEntity() } ?: emptyList(),
        total = this.total ?: 0,
        page = this.page ?: 0,
        size = this.size ?: 0,
        totalPages = this.totalPages ?: 0
    )
}

fun BlockedSerialPhoneNumberItem.toDomainEntity(): BlockedSerialPhoneNumberItemDomainEntity {
    return BlockedSerialPhoneNumberItemDomainEntity(
        id = this.id ?: "",
        serialType = this.serialType ?: "",
        phoneNumberValid = this.phoneNumberValid ?: "",
        createdAt = this.createdAt ?: ""
    )
}
