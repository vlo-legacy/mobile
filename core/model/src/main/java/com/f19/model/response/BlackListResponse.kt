package com.f19.model.response

import android.os.Parcelable
import androidx.lifecycle.viewmodel.CreationExtras
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize


data class BlackListResponse(
    @SerializedName("code")
    val code: Int?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?,
    @SerializedName("data")
    val data: BlackListData?
)

data class BlackListData(
    @SerializedName("content")
    val content: List<AccountBlocked> = emptyList(),
    @SerializedName("total")
    val total: Int?,
    @SerializedName("page")
    val page: Int?,
    @SerializedName("size")
    val size: Int?,
    @SerializedName("totalPages")
    val totalPages: Int?
)

data class AccountBlocked(
    @SerializedName("id")
    val id: String?,
    @SerializedName("bankName")
    val bankName: String?,
    @SerializedName("bankCode")
    val bankCode: String?,
    @SerializedName("countryName")
    val countryName: String?,
    @SerializedName("countryCode")
    val countryCode: String?,
    @SerializedName("accountName")
    val accountName: String?,
    @SerializedName("accountNumber")
    val accountNumber: String?,
    @SerializedName("bankImageUrl")
    val bankImageUrl: String?
)

data class BlackListDomainEntity(
    val code: Int = 0,
    val message: String = "",
    val success: Boolean = false,
    val data: BlackListDataDomain = BlackListDataDomain()
)

data class BlackListDataDomain(
    val content: List<AccountBlockedDomain> = emptyList<AccountBlockedDomain>(),
    val total: Int = 0,
    val page: Int = 0,
    val size: Int = 0,
    val totalPages: Int = 0
)

data class AccountBlockedDomain(
    val id: String ="",
    val bankName: String="",
    val bankCode: String="",
    val countryName: String="",
    val countryCode: String="",
    val accountName: String="",
    val accountNumber: String="",
    val bankImageUrl: String=""
)


fun BlackListResponse.toDomainEntity(): BlackListDomainEntity {
    return BlackListDomainEntity(
        code = this.code ?: 0,
        message = this.message ?: "",
        success = this.success ?: false,
        data = this.data?.toDomainEntity() ?: BlackListDataDomain()
    )
}

fun BlackListData.toDomainEntity(): BlackListDataDomain {
    return BlackListDataDomain(
        content = this.content.map { it.toDomainEntity() },
        total = this.total ?: 0,
        page = this.page ?: 0,
        size = this.size ?: 0,
        totalPages = this.totalPages ?: 0
    )
}

fun AccountBlocked.toDomainEntity(): AccountBlockedDomain {
    return AccountBlockedDomain(
        id = this.id ?: "",
        bankName = this.bankName ?: "",
        bankCode = this.bankCode ?: "",
        countryName = this.countryName ?: "",
        countryCode = this.countryCode ?: "",
        accountName = this.accountName ?: "",
        accountNumber = this.accountNumber ?: "",
        bankImageUrl = this.bankImageUrl ?: ""
    )
}
