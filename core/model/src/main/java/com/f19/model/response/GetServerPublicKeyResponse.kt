package com.f19.model.response

data class GetServerPublicKeyResponse(
    val data: DataGetServerPublicKey,
    val code: Long,
    val message: String,
    val success: Boolean,
)

data class DataGetServerPublicKey(
    val sessionId: String,
    val serverPublicKey: String,
    val nonce: String,
    val sessionKey: String,
    val expiresIn: Long,
    val userId: String,
    val message: String,
    val nextStep: String,
)