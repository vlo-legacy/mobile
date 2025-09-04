package com.f19.model.response

data class BusinessTaxDetailResponse(
    val data: BusinessTaxInfo?,
    val code: Int,
    val message: String,
    val success: Boolean,
)