package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class BlackListResponse(
    override val code: Int,
    override val message: String,
    override val success: Boolean,
    val data: BlackListData? = null
) : BaseResponse, Parcelable {
    constructor(data: BlackListData? = null) : this(
        code = 0,
        message = "",
        success = false,
        data = data
    )
}

@Parcelize
data class BlackListData(
    val content: List<AccountBlocked> = emptyList(),
    val total: Int = 0,
    val page: Int = 0,
    val size: Int = 0,
    val totalPages: Int = 0
) : Parcelable

@Parcelize
data class AccountBlocked(
    val id: String,
    val bankName: String,
    val bankCode: String,
    val countryName: String,
    val countryCode: String,
    val accountName: String,
    val accountNumber: String,
    val bankImageUrl: String
) : Parcelable
