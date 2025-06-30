package com.f19.general_setting.setting.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.common.constants.Destination
import com.f19.general_setting.setting.ui.event.GeneralSettingEvent
import com.f19.general_setting.setting.ui.state.GeneralSettingState
import com.f19.local.repository.UserSettingLocalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GeneralSettingViewModel @Inject constructor(
    private val userSettingRepository: UserSettingLocalRepository
) : ViewModel() {
    private val _state = MutableStateFlow(GeneralSettingState())
    val state = _state.asStateFlow()

    fun clearMessage() {
        _state.update { it.copy(error = null, successMessage = null) }
    }

    fun onEvent(event: GeneralSettingEvent, navController: androidx.navigation.NavController? = null) {
        when (event) {
            is GeneralSettingEvent.CallClicked -> {
                navController?.navigate(Destination.BlockManage.path)
            }
            is GeneralSettingEvent.MyProfileClicked -> {
                navController?.navigate(Destination.MyProfile.path)
            }
            is GeneralSettingEvent.MessageClicked -> {
                _state.update { it.copy(successMessage = "Chuyển đến cài đặt Tin nhắn") }
            }
            is GeneralSettingEvent.InsertClicked -> {
                _state.update { it.copy(successMessage = "Chuyển đến cài đặt Chèn") }
            }
            is GeneralSettingEvent.IncomingClicked -> {
                _state.update { it.copy(successMessage = "Chuyển đến cài đặt Ngõ vào") }
            }
            is GeneralSettingEvent.VolumeClicked -> {
                _state.update { it.copy(successMessage = "Chuyển đến cài đặt Âm lượng") }
            }
            is GeneralSettingEvent.NotificationClicked -> {
                _state.update { it.copy(successMessage = "Chuyển đến cài đặt Thông báo") }
            }
            is GeneralSettingEvent.SupportClicked -> {
                _state.update { it.copy(successMessage = "Chuyển đến Liên hệ hỗ trợ") }
            }
            is GeneralSettingEvent.ShareClicked -> {
                _state.update { it.copy(successMessage = "Chia sẻ với bạn bè") }
            }
            is GeneralSettingEvent.SearchRegistrationClicked -> {
                _state.update { it.copy(successMessage = "Chuyển đến Đăng ký tìm kiếm") }
            }
            is GeneralSettingEvent.ManageSTKClicked -> {
                _state.update { it.copy(successMessage = "Chuyển đến Quản lý STK") }
            }
            is GeneralSettingEvent.EditFilterClicked -> {
                _state.update { it.copy(successMessage = "Chuyển đến Chỉnh sửa bộ lọc") }
            }
            is GeneralSettingEvent.ShowVLOClicked -> {
                _state.update { it.copy(successMessage = "Chuyển đến cài đặt Hiển thị VLO") }
            }
            is GeneralSettingEvent.DeleteAccountClicked -> {
                _state.update { it.copy(isLoading = true) }
                viewModelScope.launch {
                    try {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                successMessage = "Tài khoản đã được xóa",
                                isLogoutConfirmed = true
                            )
                        }
                    } catch (e: Exception) {
                        _state.update {
                            it.copy(isLoading = false, error = "Lỗi xóa tài khoản: ${e.message}")
                        }
                    }
                }
            }
            is GeneralSettingEvent.LogoutClicked -> {
                _state.update { it.copy(isLoading = true) }
                viewModelScope.launch {
                    try {
                        userSettingRepository.clearUserSetting()
                        _state.update {
                            it.copy(
                                isLoading = false,
                                successMessage = "Đăng xuất thành công",
                                isLogoutConfirmed = true
                            )
                        }
                        // Điều hướng khi có NavController
                        navController?.navigate("auth_route") { // Thay "auth_route" bằng NavRoute.AuthRoute.route
                            popUpTo("home_route") { inclusive = true } // Thay "home_route" bằng NavRoute.HomeRoute.route
                            launchSingleTop = true
                        }
                    } catch (e: Exception) {
                        _state.update {
                            it.copy(isLoading = false, error = "Lỗi đăng xuất: ${e.message}")
                        }
                    }
                }
            }
        }
    }
}