package com.f19.model

data class BlockStatus(
    val phone: String,
    val name: String?,
    val spamType: String,
    val countryCode:String,
    val isBlocked: Boolean
)