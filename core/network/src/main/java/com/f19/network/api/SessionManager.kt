package com.f19.network.api

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object SessionManager {
    private val _tokenExpiredFlow = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val tokenExpiredFlow = _tokenExpiredFlow.asSharedFlow()

    fun notifyTokenExpired() {
        _tokenExpiredFlow.tryEmit(Unit)
    }
}