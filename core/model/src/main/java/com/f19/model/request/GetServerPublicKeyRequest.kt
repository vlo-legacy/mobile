package com.f19.model.request

data class GetServerPublicKeyRequest(
    val appVersion: String,
    val platform: String,
    val clientPublicKey: String,
)