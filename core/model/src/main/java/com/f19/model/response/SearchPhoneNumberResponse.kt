package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class SearchPhoneNumberResponse(
    val data: SearchPhoneNumberData?,
    val code: Int,
    val message: String,
    val success: Boolean
)

data class SearchPhoneNumberData(
    val content: List<PhoneNumberInfo>,
    val total: Int,
    val page: Int,
    val size: Int,
    val totalPages: Int
)

@Parcelize
data class PhoneNumberInfo(
    val bank_account_id: String?,
    val bank_code: String?,
    val bank_name: String?,
    val bank_swift_code: String?,
    val classification: String?,
    val created_at: Long?,
    val name: String?,
    val name_id: String?,
    val number: String?,
    val phone_id: String?,
    val phone_type: String?,
    val profile_id: String?,
    val spam_type: String?,
    val type: Int?,
    val updated_at: Long?,
    val user_id: String?,
    val spam_score: Double?
) : Parcelable