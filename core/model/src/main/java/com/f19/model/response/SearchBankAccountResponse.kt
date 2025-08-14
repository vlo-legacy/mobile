package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class SearchBankAccountResponse(
    val data: SearchBankAccountData?,
    val code: Int,
    val message: String,
    val success: Boolean
)

data class SearchBankAccountData(
    val content: List<BankAccountInfo>,
    val total: Int,
    val page: Int,
    val size: Int,
    val totalPages: Int
)
@Parcelize
data class BankAccountInfo(
    val bank_account_id: String?,
    val bank_code: String?,
    val bank_name: String?,
    val bank_swift_code: String?,
    val name: String?,
    val number: String?,
    val type: Int?
) : Parcelable