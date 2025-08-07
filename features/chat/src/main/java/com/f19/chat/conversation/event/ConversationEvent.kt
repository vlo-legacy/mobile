package com.f19.chat.conversation.event

import androidx.navigation.NavController
import com.f19.chat.conversation.data_class.Seg

sealed class ConversationEvent {
    object LoadConversations : ConversationEvent()
    data class SegmentChanged(val seg: Seg) : ConversationEvent()
    object RefreshConversations : ConversationEvent()
    object UpdatePermissionStatus : ConversationEvent()
    object ToggleSelectionMode : ConversationEvent()
    data class SelectItem(val threadId: Long) : ConversationEvent()
    object SelectAllItems : ConversationEvent()
    object DeselectAllItems : ConversationEvent()
    data class EnableMessageLock(val passcode: String) : ConversationEvent()
    data class MessageArchive(val navController: NavController)  : ConversationEvent()
    data class MessageStar(val navController: NavController)  : ConversationEvent()
    data class MessageSearch(val navController: NavController)  : ConversationEvent()
    data class MessageDelete(val navController: NavController)  : ConversationEvent()
    data class MessageLock(val navController: NavController)  : ConversationEvent()
    data class EnterPassword(val navController: NavController)  : ConversationEvent()
    data class CreatePasswordMessage(val navController: NavController) : ConversationEvent()
    data class CreateMessage(val navController: NavController) : ConversationEvent()
    object DisableMessageLock : ConversationEvent()
    data class VerifyPasscode(val passcode: String) : ConversationEvent()
    object DeleteSelectedConversations : ConversationEvent()
    object MarkSelectedConversationsAsRead : ConversationEvent()
    data class NavigateToListMessageSpam(val navController: NavController) : ConversationEvent()
    object SettingMore : ConversationEvent()
    object ResetNavigation : ConversationEvent() // Thêm sự kiện để reset
    object PinSelectedConversations : ConversationEvent() // Thêm event ghim cuộc trò chuyện
    object UnpinSelectedConversations : ConversationEvent() // Thêm event bỏ ghim cuộc trò chuyện
    data class CheckPasswordStatus(val navController: NavController) : ConversationEvent() // Kiểm tra trạng thái mật khẩu
    object RefreshPasswordStatus : ConversationEvent() // Refresh trạng thái mật khẩu từ repository
}