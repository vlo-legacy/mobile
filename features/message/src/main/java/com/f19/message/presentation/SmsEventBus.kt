package com.f19.message.presentation

import com.f19.message.domain.entity.MessageDetailEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed class SmsEvent {
    data class MessageStatusChanged(
        val recipientAddress: String,
        val messageId: Long,
        val status: MessageDetailEntity.Status
    ) : SmsEvent()
}

object SmsEventBus {
    private val _events = MutableSharedFlow<SmsEvent>()
    val events = _events.asSharedFlow()

    suspend fun postEvent(event: SmsEvent) {
        _events.emit(event)
    }
}