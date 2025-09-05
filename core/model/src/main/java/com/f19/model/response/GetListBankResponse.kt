package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class GetListBankResponse(
    @SerializedName("code")
    val code: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("data")
    val data: BankListData? = null
)

data class BankListData(
    @SerializedName("content")
    val content: List<BankInfo>?,
    @SerializedName("total")
    val total: Int?,
    @SerializedName("page")
    val page: Int?,
    @SerializedName("size")
    val size: Int?,
    @SerializedName("totalPages")
    val totalPages: Int?
)

data class BankInfo(
    @SerializedName("id")
    val id: String?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("code")
    val code: String?,
    @SerializedName("swiftCode")
    val swiftCode: String?,
    @SerializedName("imageUrl")
    val imageUrl: String?,
    @SerializedName("status")
    val status: String?
)

data class GetListBankDomainEntity(
    val code: Int = 0,
    val message: String = "",
    val success: Boolean = false,
    val data: BankListDataDomainEntity? = null
)

data class BankListDataDomainEntity(
    val content: List<BankInfoDomainEntity> = emptyList(),
    val total: Int = 0,
    val page: Int = 0,
    val size: Int = 0,
    val totalPages: Int = 0
)

data class BankInfoDomainEntity(
    val id: String = "",
    val name: String = "",
    val code: String = "",
    val swiftCode: String = "",
    val imageUrl: String = "",
    val status: String = ""
)

fun GetListBankResponse.toDomainEntity(): GetListBankDomainEntity {
    return GetListBankDomainEntity(
        code = this.code,
        message = this.message,
        success = this.success,
        data = this.data?.toDomainEntity()
    )
}

fun BankListData.toDomainEntity(): BankListDataDomainEntity {
    return BankListDataDomainEntity(
        content = this.content?.map { it.toDomainEntity() } ?: emptyList(),
        total = this.total ?: 0,
        page = this.page ?: 0,
        size = this.size ?: 0,
        totalPages = this.totalPages ?: 0
    )
}

fun BankInfo.toDomainEntity(): BankInfoDomainEntity {
    return BankInfoDomainEntity(
        id = this.id ?: "",
        name = this.name ?: "",
        code = this.code ?: "",
        swiftCode = this.swiftCode ?: "",
        imageUrl = this.imageUrl ?: "",
        status = this.status ?: ""
    )
}
