package com.f19.service.message.model

data class NotificationInd(
    val from: com.f19.service.message.util.Address, // Dùng spam.blocker.util.pdu.Address
    val transactionId: ByteArray
)