package com.f19.service.message.model

import com.f19.message.msg.util.Address

data class NotificationInd(
    val from: Address, // Dùng spam.blocker.util.pdu.Address
    val transactionId: ByteArray
)