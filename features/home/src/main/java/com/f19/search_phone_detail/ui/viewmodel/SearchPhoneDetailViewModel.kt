package com.f19.search_phone_detail.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.model.Events
import com.f19.domain.usecase.call.GetProfileByUserIdUseCase
import com.f19.domain.usecase.search.AcceptContactRequestUseCase
import com.f19.domain.usecase.search.CancelContactRequestUseCase
import com.f19.domain.usecase.search.CreateSearchHistoryUseCase
import com.f19.domain.usecase.search.SendContactRequestUseCase
import com.f19.model.request.SearchHistoryRequestHelper
import com.f19.model.response.PhoneNumberInfo
import com.f19.search_phone_detail.ui.state.SearchPhoneDetailState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus

@HiltViewModel
class SearchPhoneDetailViewModel @Inject constructor(
    private val createSearchHistoryUseCase: CreateSearchHistoryUseCase,
    private val getProfileByUserIdUseCase: GetProfileByUserIdUseCase,
    private val sendContactRequestUseCase: SendContactRequestUseCase,
    private val cancelContactRequestUseCase: CancelContactRequestUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchPhoneDetailState())
    val state = _uiState.asStateFlow()

    fun init(phoneInfo: PhoneNumberInfo?) {
        phoneInfo?.let { info ->
            _uiState.update { it.copy(phoneInfo = info) }
            if(info.number==null) {
                getProfileByUserId(info.user_id.toString())
            }
            else{
                savePhoneNumberToHistory(info)
            }
        }
    }

    private fun getProfileByUserId(userId: String){
        viewModelScope.launch {
            _uiState.update { it.copy( errorMessage = null, successMessage = null) }

            getProfileByUserIdUseCase.execute(userId)
                .onSuccess { response ->
                    _uiState.update { 
                        it.copy(
                            ukPhoneInfo = response.data,
                            successMessage = "Lấy thông tin profile thành công"
                        ) 
                    }
                }
                .onFailure { exception ->
                    _uiState.update { 
                        it.copy(
                            errorMessage = exception.message ?: "Có lỗi xảy ra khi lấy thông tin profile"
                        ) 
                    }
                }
        }
    }

    private fun savePhoneNumberToHistory(phoneNumberInfo: PhoneNumberInfo) {
        viewModelScope.launch {
            _uiState.update { it.copy(errorMessage = null, successMessage = null) }

            try {
                val request = SearchHistoryRequestHelper.createPhoneNumberHistory(
                    phoneNumberInfo = phoneNumberInfo
                )

                val result = createSearchHistoryUseCase.execute(request)
                result.fold(
                    onSuccess = { response ->
                        _uiState.update { 
                            it.copy(
                                successMessage = "Đã lưu vào lịch sử tìm kiếm"
                            )
                        }
                        EventBus.getDefault().post(Events.RefreshSearchProfileHistory)
                    },
                    onFailure = { exception ->
                        _uiState.update { 
                            it.copy(
                                errorMessage = exception.message ?: "Có lỗi xảy ra khi lưu lịch sử"
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        errorMessage = e.message ?: "Có lỗi xảy ra khi lưu lịch sử"
                    )
                }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun sendContactRequest(targetId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            
            sendContactRequestUseCase.execute(targetId)
                .onSuccess { response ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            successMessage = "Gửi yêu cầu liên lạc thành công"
                        ) 
                    }
                    // Refresh profile data sau khi gửi yêu cầu
                    getProfileByUserId(targetId)
                }
                .onFailure { exception ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            errorMessage = exception.message ?: "Có lỗi xảy ra khi gửi yêu cầu liên lạc"
                        ) 
                    }
                }
        }
    }

    fun cancelContactRequest(targetId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            
            cancelContactRequestUseCase.execute(targetId)
                .onSuccess { response ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            successMessage = "Hủy yêu cầu liên lạc thành công"
                        ) 
                    }
                    // Refresh profile data sau khi hủy yêu cầu
                    getProfileByUserId(targetId)
                }
                .onFailure { exception ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            errorMessage = exception.message ?: "Có lỗi xảy ra khi hủy yêu cầu liên lạc"
                        ) 
                    }
                }
        }
    }
}