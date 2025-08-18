package com.f19.search_phone_detail.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.model.Events
import com.f19.domain.usecase.search.CreateSearchHistoryUseCase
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
    private val createSearchHistoryUseCase: CreateSearchHistoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchPhoneDetailState())
    val state = _uiState.asStateFlow()

    fun init(phoneInfo: PhoneNumberInfo?) {
        phoneInfo?.let { info ->
            _uiState.update { it.copy(phoneInfo = info) }
            if(info.number!=null) {

            }
            else{
                savePhoneNumberToHistory(info)
            }
        }
    }

    private fun savePhoneNumberToHistory(phoneNumberInfo: PhoneNumberInfo) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingHistory = true, errorMessage = null, successMessage = null) }

            try {
                val request = SearchHistoryRequestHelper.createPhoneNumberHistory(
                    phoneNumberInfo = phoneNumberInfo
                )

                val result = createSearchHistoryUseCase.execute(request)
                result.fold(
                    onSuccess = { response ->
                        _uiState.update { 
                            it.copy(
                                isSavingHistory = false,
                                successMessage = "Đã lưu vào lịch sử tìm kiếm"
                            )
                        }
                        EventBus.getDefault().post(Events.RefreshSearchProfileHistory)
                    },
                    onFailure = { exception ->
                        _uiState.update { 
                            it.copy(
                                isSavingHistory = false,
                                errorMessage = exception.message ?: "Có lỗi xảy ra khi lưu lịch sử"
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isSavingHistory = false,
                        errorMessage = e.message ?: "Có lỗi xảy ra khi lưu lịch sử"
                    )
                }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}