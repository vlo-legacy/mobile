package com.f19.model.request

import com.google.gson.annotations.SerializedName

data class CreateSearchHistoryRequest(
    @SerializedName("avatar")
    val avatar: String?,
    
    @SerializedName("entity_id")
    val entityId: String?,
    
    @SerializedName("entity_type")
    val entityType: String?,
    
    @SerializedName("metadata")
    val metadata: Map<String, Any>?,
    
    @SerializedName("name")
    val name: String?,
    
    @SerializedName("number")
    val number: String?
)
