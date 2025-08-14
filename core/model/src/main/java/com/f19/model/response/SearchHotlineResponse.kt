package com.f19.model.response

data class SearchHotlineResponse(
    val data: SearchHotlineData?,
    val code: Int,
    val message: String,
    val success: Boolean
)

data class SearchHotlineData(
    val content: List<HotlineInfo>,
    val total: Int,
    val page: Int,
    val size: Int,
    val totalPages: Int
)

data class HotlineInfo(
    val classification: String?,
    val name: String?,
    val number: String?,
    val phone_id: String?,
    val phone_type: String?,
    val spam_score: Double?,
    val type: String?,
    val user_id: String?
)
