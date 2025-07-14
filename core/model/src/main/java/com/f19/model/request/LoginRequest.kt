package com.f19.model.request

class LoginRequest (
    val phone: String,
    val otp: String? = null,
    val transactionId: String? = null,
    val step: String? = null,
    val retryCount: String? = null,
    val oldTransactionId: String? = null,
    )

//{
//    "phone": "0386113225",
//    "otp": "string",
//    "transactionId": "string",
//    "step": "REGISTER",
//    "retryCount": 1073741824
//}