package com.f19.model.response

data class GetContactRequestResponse(
    val data: ContactRequestData,
    val code: Long,
    val message: String,
    val success: Boolean,
)

data class ContactRequestData(
    val content: List<ContactRequestItem>,
    val total: Long,
    val page: Long,
    val size: Long,
    val totalPages: Long,
)

data class ContactRequestItem(
    val id: String,
    val requesterName: String,
    val requesterPhone: String,
    val status: String,
    val requesterImg: String,
    val updatedAt: String,
)
data class GetContactHistoryRequestResponse(
    val data: ContactHistoryRequestData,
    val code: Long,
    val message: String,
    val success: Boolean,
)
data class ContactHistoryRequestData(
    val content: List<ContactHistoryRequestItem>,
    val total: Long,
    val page: Long,
    val size: Long,
    val totalPages: Long,
)

data class ContactHistoryRequestItem(
    val id: String,
    val requesterId: String,
    val requesterName: String,
    val requesterPhone: String,
    val requesterImg: String?, // Cho phép null vì API trả về null
    val targetId: String,
    val targetName: String,
    val targetPhone: String,
    val targetImg: String?, // Thêm targetImg, cho phép null
    val updatedAt: String,
    val status: String,
    val direction: String,
)
