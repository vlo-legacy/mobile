package com.f19.call.model

import android.telecom.PhoneAccountHandle

data class SIMInfo (
    val id: Int,
    val label: String,
    val phoneNumber: String,
    val color: Int,
    )