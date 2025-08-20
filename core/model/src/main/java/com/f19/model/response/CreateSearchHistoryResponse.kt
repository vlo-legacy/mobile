package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class CreateSearchHistoryResponse(
    @SerializedName("data")
    val data: CreateSearchHistoryData?,
    
    @SerializedName("code")
    val code: Int,
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("success")
    val success: Boolean
)

data class CreateSearchHistoryData(
    @SerializedName("id")
    val id: String?,
    
    @SerializedName("user_id")
    val userId: String?,
    
    @SerializedName("entity_type")
    val entityType: String?,
    
    @SerializedName("created_at")
    val createdAt: String?
)
