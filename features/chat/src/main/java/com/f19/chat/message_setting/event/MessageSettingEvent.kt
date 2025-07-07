package com.f19.chat.message_setting.event

import androidx.navigation.NavController
import com.f19.chat.conversation.data_class.Seg

sealed class MessageSettingEvent {
    data class OpenArchivedConversations(val navController: NavController) : MessageSettingEvent()
    data class OpenStarredMessages(val navController: NavController) : MessageSettingEvent()
    data class  OpenMessageLock (val navController: NavController): MessageSettingEvent()
    data class OpenDeleteMessages(val navController: NavController)  : MessageSettingEvent()
    object RequestDefaultSmsApp : MessageSettingEvent()
}
