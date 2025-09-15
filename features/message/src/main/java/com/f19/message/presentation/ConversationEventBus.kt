package com.f19.message.presentation

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

sealed class ConversationEvent {
    data object ConversationReload : ConversationEvent()
}

object ConversationEventBus {
    private val _events = Channel<ConversationEvent>(Channel.UNLIMITED)
    val events = _events.receiveAsFlow()

    fun postEvent(event: ConversationEvent) {
        _events.trySend(event)
    }
}