//package com.f19.chat.conversation.enter_password_mesage.viewmodel
//
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import com.f19.chat.conversation.enter_password_mesage.event.EnterPasswordMessageEvent
//import com.f19.chat.create_password_mesage.state.CreatePasswordMessageState
//import com.f19.local.repository.UserSettingLocalRepository
//import dagger.hilt.android.lifecycle.HiltViewModel
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.flow.asStateFlow
//import kotlinx.coroutines.flow.first
//import kotlinx.coroutines.flow.update
//import kotlinx.coroutines.launch
//import javax.inject.Inject
//
//@HiltViewModel
//class EnterPasswordMessageViewModel @Inject constructor(
//    private val userSettingRepository: UserSettingLocalRepository
//) : ViewModel() {
//
//    private val _state = MutableStateFlow(CreatePasswordMessageState())
//    val state: StateFlow<CreatePasswordMessageState> = _state.asStateFlow()
//
//    init {
//        viewModelScope.launch {
//            // Lấy UserSetting từ repository
//            val userSetting = userSettingRepository.getUserSetting().first()
//            userSetting?.let {
//                _state.update { state ->
//                    state.copy(
////                        isMessageLockEnabled = it.isMessageLockEnabled,
//                        password = it.passcode ?: "",
//                        isFingerprintEnabled = it.isFingerprintLockEnabled
//                    )
//                }
//            }
//        }
//    }
//
//    fun onEvent(event: EnterPasswordMessageEvent) {
//        when (event) {
//            is EnterPasswordMessageEvent.OnKeyPressed -> {
////                _state.update { it.copy(passwordInput = event.value) }
//            }
//            is EnterPasswordMessageEvent.OnBackspace -> {
////                _state.update { currentState ->
////                    currentState.copy(passwordInput = currentState.passwordInput.dropLast(1))
////                }
//            }
//            is EnterPasswordMessageEvent.VerifyPassword -> {
//                val inputPassword = event.value
//                val savedPassword = state.value.password
//                if (inputPassword == savedPassword && savedPassword.isNotEmpty()) {
//                    // Xác thực thành công, cập nhật trạng thái
////                    _state.update { it.copy(isAuthenticated = true, error = null) }
//                } else {
////                    _state.update { it.copy(error = "Mật khẩu không đúng", isAuthenticated = false) }
//                }
//            }
//        }
//    }
//}