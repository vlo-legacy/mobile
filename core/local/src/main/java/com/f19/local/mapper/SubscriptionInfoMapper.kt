package com.f19.local.mapper

import android.telephony.SubscriptionInfo
import com.f19.model.SimCardInfoDomainEntity

fun SubscriptionInfo.toDomainEntity() = SimCardInfoDomainEntity(
    subscriptionId = this.subscriptionId,
    simSlotIndex = this.simSlotIndex,
)