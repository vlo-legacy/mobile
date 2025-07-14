package com.f19.model.request

class RegisterRequest (
    val phone: String,
    val password: String? = null,
    val confirmPassword: String? = null,
    val fcmToken: String? = null,
    val platform: String? = null
    )