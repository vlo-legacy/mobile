package com.f19.model

data class ViewProfileArgs(
    val phoneNumber: String = "",
    val contactId: String = "",
    val fromDialog: Boolean = false
)