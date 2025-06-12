package com.f19.general_setting.setting.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.general_setting.setting.ui.event.GeneralSettingEvent
import com.f19.general_setting.setting.ui.state.GeneralSettingState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GeneralSettingViewModel @Inject constructor(
) : ViewModel() {
    private val _state = MutableStateFlow(GeneralSettingState())
    val state = _state.asStateFlow()

    fun clearMessage() {
        _state.update { it.copy(error = null, successMessage = null) }
    }

    fun onEvent(event: GeneralSettingEvent) {
        when (event) {
            is GeneralSettingEvent.CallClicked -> {
                // Xử lý logic cho Cuộc gọi
                _state.update { it.copy(successMessage = "Chuyển đến cài đặt Cuộc gọi") }
            }
            is GeneralSettingEvent.MessageClicked -> {
                // Xử lý logic cho Tin nhắn
                _state.update { it.copy(successMessage = "Chuyển đến cài đặt Tin nhắn") }
            }
            is GeneralSettingEvent.InsertClicked -> {
                // Xử lý logic cho Chèn
                _state.update { it.copy(successMessage = "Chuyển đến cài đặt Chèn") }
            }
            is GeneralSettingEvent.IncomingClicked -> {
                // Xử lý logic cho Ngõ vào
                _state.update { it.copy(successMessage = "Chuyển đến cài đặt Ngõ vào") }
            }
            is GeneralSettingEvent.VolumeClicked -> {
                // Xử lý logic cho Âm lượng
                _state.update { it.copy(successMessage = "Chuyển đến cài đặt Âm lượng") }
            }
            is GeneralSettingEvent.NotificationClicked -> {
                // Xử lý logic cho Thông báo
                _state.update { it.copy(successMessage = "Chuyển đến cài đặt Thông báo") }
            }
            is GeneralSettingEvent.SupportClicked -> {
                // Xử lý logic cho Liên hệ hỗ trợ
                _state.update { it.copy(successMessage = "Chuyển đến Liên hệ hỗ trợ") }
            }
            is GeneralSettingEvent.ShareClicked -> {
                // Xử lý logic cho Chia sẻ với bạn bè
                _state.update { it.copy(successMessage = "Chia sẻ với bạn bè") }
            }
            is GeneralSettingEvent.SearchRegistrationClicked -> {
                // Xử lý logic cho Đăng ký tìm kiếm
                _state.update { it.copy(successMessage = "Chuyển đến Đăng ký tìm kiếm") }
            }
            is GeneralSettingEvent.ManageSTKClicked -> {
                // Xử lý logic cho Quản lý danh sách STK
                _state.update { it.copy(successMessage = "Chuyển đến Quản lý STK") }
            }
            is GeneralSettingEvent.EditFilterClicked -> {
                // Xử lý logic cho Chỉnh sửa bộ lọc cuộc gọi
                _state.update { it.copy(successMessage = "Chuyển đến Chỉnh sửa bộ lọc") }
            }
            is GeneralSettingEvent.ShowVLOClicked -> {
                // Xử lý logic cho Hiển thị số dưng VLO
                _state.update { it.copy(successMessage = "Chuyển đến cài đặt Hiển thị VLO") }
            }
            is GeneralSettingEvent.DeleteAccountClicked -> {
                // Xử lý logic cho Xóa tài khoản
                _state.update { it.copy(isLoading = true) }
                viewModelScope.launch {
                    try {
                        // Gọi API xóa tài khoản (giả lập)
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
                        _state.update {
                            it.copy(
                                isLoading = false,
                                successMessage = "Đăng xuất thành công",
                                isLogoutConfirmed = true
                            )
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