package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class TaxSearchHistoryResponse(
    val data: TaxSearchHistoryData?,
    val code: Int,
    val message: String,
    val success: Boolean
)

data class TaxSearchHistoryData(
    val content: List<TaxSearchHistoryItem>,
    val total: Int,
    val page: Int,
    val size: Int,
    val totalPages: Int
)

data class TaxSearchHistoryItem(
    val id: String?,
    @SerializedName("user_id")
    val userId: String?,
    @SerializedName("entity_type")
    val entityType: String?,
    @SerializedName("created_at")
    val createdAt: String?,
    @SerializedName("entity_id")
    val entityId: String?,
    val name: String?,
    val number: String?,
    val avatar: String?,
    val metadata: Map<String, Any>?
)
