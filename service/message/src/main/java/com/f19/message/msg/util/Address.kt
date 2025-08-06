package com.f19.message.msg.util

data class Address(val phoneNumber: String) {
    val string: String
        get() = phoneNumber
}