package com.f19.service.message.util

data class Address(val phoneNumber: String) {
    val string: String
        get() = phoneNumber
}