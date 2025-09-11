package com.f19.chat.message_setting.viewmodel

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Telephony
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.chat.conversation.data_class.ConversationData
import com.f19.chat.conversation.data_class.Seg
import com.f19.chat.conversation.event.ConversationEvent
import com.f19.chat.conversation.state.ConversationState
import com.f19.chat.message_setting.event.MessageSettingEvent
import com.f19.chat.message_setting.state.MessageSettingState
import com.f19.common.BlockedNumbersManager
import com.f19.common.Events
import com.f19.common.constants.Destination
import com.f19.local.repository.UserSettingLocalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

@HiltViewModel
class MessageSettingViewModel @Inject constructor(
    private val context: Context,
    private val userSettingRepository: UserSettingLocalRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MessageSettingState())
    val state = _state.asStateFlow()

    fun onEvent(event: MessageSettingEvent) {
        when (event) {
            is MessageSettingEvent.OpenArchivedConversations -> {
                event.navController.navigate(Destination.MessageArchive.path)
            }

            is MessageSettingEvent.OpenStarredMessages -> {
                event.navController.navigate(Destination.MessageStar.path)
            }

            is MessageSettingEvent.OpenMessageLock -> {
//                viewModelScope.launch {
//                    val settings = userSettingRepository.getUserSetting().firstOrNull()
//                    if (settings?.passcode.isNullOrEmpty()) {
//                        event.navController.navigate(Destination.MessageLock.path)
//                    } else {
//                        event.navController.navigate(Destination.SettingPasswordMessage.path)
//                    }
//                }
            }

            is MessageSettingEvent.OpenDeleteMessages -> {
                event.navController.navigate(Destination.MessageDelete.path)
            }

            is MessageSettingEvent.RequestDefaultSmsApp -> {
                // TODO: Gửi intent để đặt app làm mặc định
            }
        }
    }
}
