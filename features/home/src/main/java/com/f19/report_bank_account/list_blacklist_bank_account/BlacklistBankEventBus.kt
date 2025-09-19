package com.f19.report_bank_account.list_blacklist_bank_account

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed class BlacklistBankEvent {
    data object RefreshBlacklistBank : BlacklistBankEvent()
}

object BlacklistBankEventBus {
    private val _events = MutableSharedFlow<BlacklistBankEvent>()
    val events = _events.asSharedFlow()

    suspend fun postEvent(event: BlacklistBankEvent) {
        _events.emit(event)
    }
}
