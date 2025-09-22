package com.f19.report_bank_account.list_blacklist_bank_account

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

sealed class BlacklistBankEvent {
    data object RefreshBlacklistBank : BlacklistBankEvent()
}

object BlacklistBankEventBus {
    private val _events = Channel<BlacklistBankEvent>(capacity = Channel.CONFLATED)
    val events = _events.receiveAsFlow()

    suspend fun postEvent(event: BlacklistBankEvent) {
        _events.send(event)
    }
}
