package com.f19.general_setting.black_list_account_number.ui.event

import com.f19.model.response.AccountBlocked
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object EventBlacklist {

    // Sử dụng MutableSharedFlow để gửi sự kiện (cần thư viện như accompanist hoặc coroutines)
    private val _eventFlow = MutableSharedFlow<BlacklistEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    /**
     * Gửi sự kiện đến các ViewModel khác đang lắng nghe.
     */
    suspend fun sendEvent(event: BlacklistEvent) {
        _eventFlow.emit(event)
    }

    /**
     * Các loại sự kiện liên quan đến danh sách đen.
     */
    sealed class BlacklistEvent {
        data class AddBlackListAccount(val account: AccountBlocked) : BlacklistEvent()
        data class DeleteBlackListAccount(val id: String) : BlacklistEvent()
        object RefreshBlackList : BlacklistEvent()
    }
}