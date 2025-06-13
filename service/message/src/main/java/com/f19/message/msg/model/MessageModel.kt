package com.f19.service.message.model

data class MessageModel(
    val type: String, // "SMS" hoặc "MMS"
    val sender: String,
    val content: String
)
