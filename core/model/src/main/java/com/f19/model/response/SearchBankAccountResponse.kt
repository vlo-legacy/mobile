package com.f19.model.response

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

data class SearchBankAccountResponse(
    val data: SearchBankAccountData?,
    val code: Int?,
    val message: String?,
    val success: Boolean?,
)

data class SearchBankAccountData(
    val content: List<BankAccountInfo>?,
    val total: Int?,
    val page: Int?,
    val size: Int?,
    val totalPages: Int?,
)

@Parcelize
data class BankAccountInfo(
    @SerializedName("id")
    val bank_account_id: String?,
    val bank_code: String?,
    val bank_name: String?,
    val bank_swift_code: String?,
    val bank_image_url: String?,
    val name: String?,
    val number: String?,
    val type: Int?,
) : Parcelable

data class SearchBankAccountDomainEntity(
    val content: List<BankAccountInfoDomainEntity> = emptyList(),
    val total: Int = 0,
    val page: Int = 0,
    val size: Int = 0,
    val totalPages: Int = 0,
) {
    @Parcelize
    data class BankAccountInfoDomainEntity(
        val bank_account_id: String = "",
        val bank_code: String = "",
        val bank_name: String = "",
        val bank_swift_code: String = "",
        val bank_image_url: String = "",
        val name: String = "",
        val number: String = "",
        val type: Int = 0,
    ): Parcelable
}

fun SearchBankAccountResponse.toDomainEntity(): SearchBankAccountDomainEntity {
    return SearchBankAccountDomainEntity(
        content = this.data?.content?.map { it.toDomainEntity() } ?: emptyList(),
        total = this.data?.total ?: 0,
        page = this.data?.page ?: 0,
        size = this.data?.size ?: 0,
        totalPages = this.data?.totalPages ?: 0,
    )
}

fun BankAccountInfo.toDomainEntity(): SearchBankAccountDomainEntity.BankAccountInfoDomainEntity {
    return SearchBankAccountDomainEntity.BankAccountInfoDomainEntity(
        bank_account_id = this.bank_account_id.orEmpty(),
        bank_code = this.bank_code.orEmpty(),
        bank_name = this.bank_name.orEmpty(),
        bank_swift_code = this.bank_swift_code.orEmpty(),
        bank_image_url = this.bank_image_url.orEmpty(),
        name = this.name.orEmpty(),
        number = this.number.orEmpty(),
        type = this.type ?: 0,
    )
}