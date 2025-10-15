package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable


data class SearchHotlineResponse(
    val data: SearchHotlineData?,
    val code: Int?,
    val message: String?,
    val success: Boolean?
)

data class SearchHotlineData(
    val content: List<HotlineInfo>?,
    val total: Int?,
    val page: Int?,
    val size: Int?,
    val totalPages: Int?
)
@Parcelize
data class HotlineInfo(
    val classification: String?,
    val name: String?,
    val number: String?,
    val phone_id: String?,
    val phone_type: String?,
    val spam_score: Double?,
    val type: String?,
    val user_id: String?
) : Parcelable

@Serializable
data class SearchHotlineDomainEntity(
    val content: List<HotlineInfoDomainEntity> = emptyList(),
    val total: Int = 0,
    val page: Int = 0,
    val size: Int = 0,
    val totalPages: Int = 0
) {
    @Parcelize
    @Serializable
    data class HotlineInfoDomainEntity(
        val classification: String = "",
        val name: String = "",
        val number: String = "",
        val phone_id: String = "",
        val phone_type: String = "",
        val spam_score: Double = 0.0,
        val type: String = "",
        val user_id: String = ""
    ): Parcelable
}

fun SearchHotlineResponse.toDomainEntity(): SearchHotlineDomainEntity {
    return SearchHotlineDomainEntity(
        content = this.data?.content?.map { it.toDomainEntity() } ?: emptyList(),
        total = this.data?.total ?: 0,
        page = this.data?.page ?: 0,
        size = this.data?.size ?: 0,
        totalPages = this.data?.totalPages ?: 0
    )
}

fun HotlineInfo.toDomainEntity(): SearchHotlineDomainEntity.HotlineInfoDomainEntity {
    return SearchHotlineDomainEntity.HotlineInfoDomainEntity(
        classification = this.classification.orEmpty(),
        name = this.name.orEmpty(),
        number = this.number.orEmpty(),
        phone_id = this.phone_id.orEmpty(),
        phone_type = this.phone_type.orEmpty(),
        spam_score = this.spam_score ?: 0.0,
        type = this.type.orEmpty(),
        user_id = this.user_id.orEmpty()
    )
}