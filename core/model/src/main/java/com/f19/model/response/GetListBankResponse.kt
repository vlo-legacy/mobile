package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class GetListBankResponse(
    override val code: Int,
    override val message: String,
    override val success: Boolean,
    val data: BankListData? = null
) : BaseResponse, Parcelable {
    constructor(data: BankListData? = null) : this(
        code = 0,
        message = "",
        success = false,
        data = data
    )
}

@Parcelize
data class BankListData(
    val content: List<BankInfo> = emptyList(),
    val total: Int = 0,
    val page: Int = 0,
    val size: Int = 0,
    val totalPages: Int = 0
) : Parcelable

@Parcelize
data class BankInfo(
    val id: String,
    val name: String,
    val code: String,
    val swiftCode: String,
    val imageUrl: String,
    val status: String
) : Parcelable
