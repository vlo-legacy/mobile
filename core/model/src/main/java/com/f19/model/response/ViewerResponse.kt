package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class ViewerResponse(
    @SerializedName("code")
    val code: Int?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?,
    @SerializedName("data")
    val data: ViewerData?
)

data class ViewerData(
    @SerializedName("content")
    val content: List<Viewer>?,
    @SerializedName("total")
    val total: Int?,
    @SerializedName("page")
    val page: Int?,
    @SerializedName("size")
    val size: Int?,
    @SerializedName("totalPages")
    val totalPages: Int?
)

data class Viewer(
    @SerializedName("userId")
    val userId: String?,
    @SerializedName("phone")
    val phone: String?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("avatarUrl")
    val avatarUrl: String?,
    @SerializedName("viewedAt")
    val viewedAt: String?,
    @SerializedName("timestamp")
    val timestamp: String?
)

data class ViewerDomainEntity(
    val code: Int = 0,
    val message: String = "",
    val success: Boolean = false,
    val data: ViewerDataDomainEntity = ViewerDataDomainEntity()
)

data class ViewerDataDomainEntity(
    val content: List<ViewerItemDomainEntity> = emptyList(),
    val total: Int = 0,
    val page: Int = 0,
    val size: Int = 0,
    val totalPages: Int = 0
)

data class ViewerItemDomainEntity(
    val userId: String = "",
    val phone: String = "",
    val name: String = "",
    val avatarUrl: String = "",
    val timestamp: String = ""
)

fun ViewerResponse.toDomainEntity(): ViewerDomainEntity {
    return ViewerDomainEntity(
        code = this.code ?: 0,
        message = this.message ?: "",
        success = this.success ?: false,
        data = this.data?.toDomainEntity() ?: ViewerDataDomainEntity()
    )
}

fun ViewerData.toDomainEntity(): ViewerDataDomainEntity {
    return ViewerDataDomainEntity(
        content = this.content?.map { it.toDomainEntity() } ?: emptyList(),
        total = this.total ?: 0,
        page = this.page ?: 0,
        size = this.size ?: 0,
        totalPages = this.totalPages ?: 0
    )
}

fun Viewer.toDomainEntity(): ViewerItemDomainEntity {
    return ViewerItemDomainEntity(
        userId = this.userId ?: "",
        phone = this.phone ?: "",
        name = this.name ?: "",
        avatarUrl=this.avatarUrl ?: "",
        timestamp = this.viewedAt ?: this.timestamp ?: ""
    )
}