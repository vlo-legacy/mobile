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
)
