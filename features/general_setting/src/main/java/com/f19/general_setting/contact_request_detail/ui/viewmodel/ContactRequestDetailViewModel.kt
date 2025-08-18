package com.f19.general_setting.contact_request_detail.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.search.AcceptContactRequestUseCase
import com.f19.domain.usecase.search.GetContactRequestUseCase
import com.f19.domain.usecase.search.RejectContactRequestUseCase
import com.f19.general_setting.contact_request_detail.ui.event.ContactRequestDetailEvent
import com.f19.general_setting.contact_request_detail.ui.state.ContactRequestDetailState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactRequestDetailViewModel @Inject constructor(
    private val getContactRequestUseCase: GetContactRequestUseCase,
    private val acceptContactRequestUseCase: AcceptContactRequestUseCase,
    private val rejectContactRequestUseCase: RejectContactRequestUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ContactRequestDetailState())
    val state = _state.asStateFlow()

    init {
        getContactRequest()
    }

    private fun getContactRequest(){
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            getContactRequestUseCase.execute(page = 0, size = 10)
                .onSuccess { response ->
                    _state.update {
                        it.copy(
                            contactRequestResponse = response.data,
                            isLoading = false,
                            successMessage = "Lấy danh sách yêu cầu liên lạc thành công"
                        )
                    }
                }
                .onFailure { exception ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Có lỗi xảy ra khi lấy danh sách yêu cầu liên lạc"
                        )
                    }
                }
        }
    }

    fun onEvent(event: ContactRequestDetailEvent) {
        when (event) {
            is ContactRequestDetailEvent.AcceptContactRequest -> {
                acceptContactRequest(event.requestId)
            }
            is ContactRequestDetailEvent.RejectContactRequest -> {
                rejectContactRequest(event.requestId)
            }
        }
    }

    private fun acceptContactRequest(requestId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            
            acceptContactRequestUseCase.execute(requestId)
                .onSuccess { response ->
                    _state.update { 
                        it.copy(
                            isLoading = false,
                            successMessage = "Chấp nhận yêu cầu liên lạc thành công"
                        ) 
                    }
                    // Refresh danh sách sau khi chấp nhận
                    getContactRequest()
                }
                .onFailure { exception ->
                    _state.update { 
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Có lỗi xảy ra khi chấp nhận yêu cầu liên lạc"
                        ) 
                    }
                }
        }
    }

    private fun rejectContactRequest(requestId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            
            rejectContactRequestUseCase.execute(requestId)
                .onSuccess { response ->
                    _state.update { 
                        it.copy(
                            isLoading = false,
                            successMessage = "Từ chối yêu cầu liên lạc thành công"
                        ) 
                    }
                    // Refresh danh sách sau khi từ chối
                    getContactRequest()
                }
                .onFailure { exception ->
                    _state.update { 
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Có lỗi xảy ra khi từ chối yêu cầu liên lạc"
                        ) 
                    }
                }
        }
    }
}