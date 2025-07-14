package com.f19.chat.enter_password_mesage.event

sealed class EnterPasswordMessageEvent {
    data class OnKeyPressed(val value: String) : EnterPasswordMessageEvent()
    object OnBackspace : EnterPasswordMessageEvent()
    data class VerifyPassword(val value: String) : EnterPasswordMessageEvent()
}