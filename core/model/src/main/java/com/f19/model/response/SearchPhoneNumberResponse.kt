package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class SearchPhoneNumberResponse(
    val data: SearchPhoneNumberData?,
    val code: Int?,
    val message: String?,
    val success: Boolean?
)

data class SearchPhoneNumberData(
    val content: List<PhoneNumberInfo>?,
    val total: Int?,
    val page: Int?,
    val size: Int?,
    val totalPages: Int?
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

data class SearchPhoneNumberDomainEntity(
    val content: List<PhoneNumberInfoDomainEntity> = emptyList(),
    val total: Int = 0,
    val page: Int = 0,
    val size: Int = 0,
    val totalPages: Int = 0,
) {
    @Parcelize
    data class PhoneNumberInfoDomainEntity(
        val bank_account_id: String = "",
        val bank_code: String = "",
        val bank_name: String = "",
        val bank_swift_code: String = "",
        val classification: String = "",
        val created_at: Long = 0L,
        val name: String = "",
        val name_id: String = "",
        val number: String = "",
        val phone_id: String = "",
        val phone_type: String = "",
        val profile_id: String = "",
        val spam_type: String = "",
        val type: Int = 0,
        val updated_at: Long = 0L,
        val user_id: String = "",
        val spam_score: Double = 0.0,
    ): Parcelable
}

fun SearchPhoneNumberResponse.toDomainEntity(): SearchPhoneNumberDomainEntity {
    return SearchPhoneNumberDomainEntity(
        content = this.data?.content?.map { it.toDomainEntity() } ?: emptyList(),
        total = this.data?.total ?: 0,
        page = this.data?.page ?: 0,
        size = this.data?.size ?: 0,
        totalPages = this.data?.totalPages ?: 0,
    )
}

fun PhoneNumberInfo.toDomainEntity(): SearchPhoneNumberDomainEntity.PhoneNumberInfoDomainEntity {
    return SearchPhoneNumberDomainEntity.PhoneNumberInfoDomainEntity(
        bank_account_id = this.bank_account_id.orEmpty(),
        bank_code = this.bank_code.orEmpty(),
        bank_name = this.bank_name.orEmpty(),
        bank_swift_code = this.bank_swift_code.orEmpty(),
        classification = this.classification.orEmpty(),
        created_at = this.created_at ?: 0L,
        name = this.name.orEmpty(),
        name_id = this.name_id.orEmpty(),
        number = this.number.orEmpty(),
        phone_id = this.phone_id.orEmpty(),
        phone_type = this.phone_type.orEmpty(),
        profile_id = this.profile_id.orEmpty(),
        spam_type = this.spam_type.orEmpty(),
        type = this.type ?: 0,
        updated_at = this.updated_at ?: 0L,
        user_id = this.user_id.orEmpty(),
        spam_score = this.spam_score ?: 0.0,
    )
}