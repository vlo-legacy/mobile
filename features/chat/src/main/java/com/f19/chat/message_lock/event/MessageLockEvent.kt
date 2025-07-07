package com.f19.chat.message_lock.event

import androidx.navigation.NavController
import com.f19.chat.message_setting.event.MessageSettingEvent

sealed class MessageLockEvent {
    data class CreatePasswordMessage(val navController: NavController) : MessageLockEvent()
}
