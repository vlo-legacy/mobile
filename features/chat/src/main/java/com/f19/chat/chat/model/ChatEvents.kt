package com.f19.chat.chat.model

sealed class ChatEvents {
    object RefreshMessages : ChatEvents()
    object SmsSent : ChatEvents()
    object SmsFailed : ChatEvents()
    object SmsDelivered : ChatEvents()
    object SmsNotDelivered : ChatEvents()
}
