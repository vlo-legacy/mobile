package com.f19.model.request

import com.f19.model.SerialType

data class BlockBySerialPhoneNumberRequest(
    val serialType: SerialType,
    val phoneNumberValid: String
) 