package com.f19.general_setting.profile.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.general_setting.profile.ui.event.MyProfileEvent
import com.f19.general_setting.profile.ui.state.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MyProfileViewModel @Inject constructor() : ViewModel() {
    private val _state = MutableStateFlow(MyProfileState())
    val state = _state.asStateFlow()

    init {
        _state.update {
            it.copy(
                name = "Nguyễn Thu Hương",
                phone = "012345678",
                birthDate = "01/01/1990",
                hometown = "Hà Nội",
                description = "Chưa cập nhật",
                avatarUrl = null,
                relatives = listOf(
                    RelativeInfo(relation = "Con", name = "Chưa cập nhật", phone = "012345678")
                ),
                workInfo = WorkInfo(
                    company = "Công ty ABC",
                    position = "Nhân viên",
                    address = "123 Đường A, Quận B",
                    url = "https://abc.com"
                ),
                socialMedia = listOf(
                    SocialMediaInfo(platform = "Facebook", link = "https://facebook.com/user")
                ),
                isAnonymous = false
            )
        }
    }

    fun onEvent(event: MyProfileEvent) {
        when (event) {
            is MyProfileEvent.UpdateName -> _state.update { it.copy(name = event.name) }
            is MyProfileEvent.UpdatePhone -> _state.update { it.copy(phone = event.phone) }
            is MyProfileEvent.UpdateBirthDate -> _state.update { it.copy(birthDate = event.birthDate) }
            is MyProfileEvent.UpdateHometown -> _state.update { it.copy(hometown = event.hometown) }
            is MyProfileEvent.UpdateDescription -> _state.update { it.copy(description = event.description) }
            is MyProfileEvent.UpdateAnonymous -> _state.update { it.copy(isAnonymous = event.isAnonymous) }
            is MyProfileEvent.AddRelative -> _state.update {
                it.copy(relatives = it.relatives + event.relative)
            }
            is MyProfileEvent.AddSocialMedia -> {
                Log.d("MyProfileViewModel", "Adding social media: ${event.social.platform}, link: ${event.social.link}")
                _state.update {
                    it.copy(socialMedia = it.socialMedia + event.social)
                }
            }
            is MyProfileEvent.UpdateWorkInfo -> _state.update { it.copy(workInfo = event.workInfo) }
            is MyProfileEvent.BlockByGroupClicked -> {
                _state.update { it.copy(successMessage = "Chuyển đến chặn theo nhóm số") }
            }
            is MyProfileEvent.UnblockNumberClicked -> {
                _state.update { it.copy(successMessage = "Số đã được bỏ chặn") }
            }
            is MyProfileEvent.UpdateAvatar -> _state.update { it.copy(avatarUrl = event.avatarUri) }
        }
    }
}