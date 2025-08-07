package com.f19.model.response

data class CreateMultipleFavoriteContactsResponse(
    val data: Map<String, Any>,
    val code: Int,
    val message: String,
    val success: Boolean
) 