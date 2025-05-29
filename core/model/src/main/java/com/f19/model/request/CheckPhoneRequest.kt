package com.f19.model.request

class CheckPhoneRequest (
    val phone: String,
    val fullName: String,
    val transactionId: String,
    val fcmToken: String,
    val platform: String,
    val deviceModel: String,
    val manufacturer: String,
    val retryCount: Long
)