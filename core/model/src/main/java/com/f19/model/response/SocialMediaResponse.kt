package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class SocialMediaResponse(
    @SerializedName("code")
    val code: Int?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?,
    @SerializedName("data")
    val data: SocialMediaData?
)

data class SocialMediaData(
    @SerializedName("content")
    val content: List<SocialMediaItem>?,
    @SerializedName("total")
    val total: Int?,
    @SerializedName("page")
    val page: Int?,
    @SerializedName("size")
    val size: Int?,
    @SerializedName("totalPages")
    val totalPages: Int?
)

data class SocialMediaItem(
    @SerializedName("id")
    val id: String?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("code")
    val code: String?,
    @SerializedName("description")
    val description: String?,
    @SerializedName("iconUrl")
    val iconUrl: String?,
    @SerializedName("status")
    val status: String?
)

data class SocialMediaDomainEntity(
    val code: Int = 0,
    val message: String = "",
    val success: Boolean = false,
    val data: SocialMediaDataDomainEntity = SocialMediaDataDomainEntity()
)

data class SocialMediaDataDomainEntity(
    val content: List<SocialMediaItemDomainEntity> = emptyList(),
    val total: Int = 0,
    val page: Int = 0,
    val size: Int = 0,
    val totalPages: Int = 0
)

data class SocialMediaItemDomainEntity(
    val id: String = "",
    val name: String = "",
    val code: String = "",
    val description: String = "",
    val iconUrl: String = "",
    val status: String = ""
)

fun SocialMediaResponse.toDomainEntity(): SocialMediaDomainEntity {
    return SocialMediaDomainEntity(
        code = this.code ?: 0,
        message = this.message ?: "",
        success = this.success ?: false,
        data = this.data?.toDomainEntity() ?: SocialMediaDataDomainEntity()
    )
}

fun SocialMediaData.toDomainEntity(): SocialMediaDataDomainEntity {
    return SocialMediaDataDomainEntity(
        content = this.content?.map { it.toDomainEntity() } ?: emptyList(),
        total = this.total ?: 0,
        page = this.page ?: 0,
        size = this.size ?: 0,
        totalPages = this.totalPages ?: 0
    )
}

fun SocialMediaItem.toDomainEntity(): SocialMediaItemDomainEntity {
    return SocialMediaItemDomainEntity(
        id = this.id ?: "",
        name = this.name ?: "",
        code = this.code ?: "",
        description = this.description ?: "",
        iconUrl = this.iconUrl ?: "",
        status = this.status ?: ""
    )
}
