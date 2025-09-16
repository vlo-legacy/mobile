package com.f19.model

import android.telecom.PhoneAccountHandle

data class SIMInfo (
    val id: Int,
    val label: String,
    val phoneNumber: String,
    val color: Int,
)

data class SimCardInfoDomainEntity(
    val subscriptionId: Int,
    val simSlotIndex: Int,
)