package com.f19.chat.message_archive.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.f19.chat.message_setting.event.MessageSettingEvent
import com.f19.chat.message_setting.state.MessageSettingState
import com.f19.local.repository.UserSettingLocalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class MessageArchiveViewModel @Inject constructor(
    private val context: Context,
    private val userSettingRepository: UserSettingLocalRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MessageSettingState())
    val state = _state.asStateFlow()

    fun onEvent(event: MessageSettingEvent) {
        when (event) {
            is MessageSettingEvent.OpenArchivedConversations -> {
                // TODO: Điều hướng hoặc thực hiện xử lý tương ứng
            }

            is MessageSettingEvent.OpenStarredMessages -> {
                // TODO
            }

            is MessageSettingEvent.OpenMessageLock -> {
                // TODO: Mở màn hình nhập passcode hoặc toggle khoá
            }

            is MessageSettingEvent.OpenDeleteMessages -> {
                // TODO: Mở màn hình chọn và xoá tin nhắn
            }

            is MessageSettingEvent.RequestDefaultSmsApp -> {
                // TODO: Gửi intent để đặt app làm mặc định
            }
        }
    }
}
