package com.f19.model.response

data class SearchHistoryResponse(
    val data: SearchHistoryData?,
    val code: Int,
    val message: String,
    val success: Boolean
)

data class SearchHistoryData(
    val content: List<SearchHistoryItem>,
    val total: Int,
    val page: Int,
    val size: Int,
    val totalPages: Int
)

data class SearchHistoryItem(
    val id: String?,
    val entityType: String?,
    val entityId: String?,
    val searchQuery: String?,
    val createdAt: Long?,
    val updatedAt: Long?
) 