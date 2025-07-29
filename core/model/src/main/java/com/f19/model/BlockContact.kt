package com.f19.model

data class BlockContact(
    val phone: String,
    val name: String?,
    val spamType: String,
    val countryCode:String,
    val score:Double
)