package com.f19.report_phone.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.report_phone.ui.event.ReportPhoneEvent
import com.f19.report_phone.ui.state.ReportPhoneState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ReportPhoneViewModel : ViewModel() {
    
    private val _state = MutableStateFlow(ReportPhoneState())
    val state: StateFlow<ReportPhoneState> = _state.asStateFlow()
    
    fun onEvent(event: ReportPhoneEvent) {
        when (event) {
            is ReportPhoneEvent.SetPhoneNumber -> {
                _state.update { it.copy(phoneNumber = event.phoneNumber) }
            }
            is ReportPhoneEvent.SetSelectedEmotion -> {
                _state.update { it.copy(selectedEmotion = event.emotion) }
            }
            is ReportPhoneEvent.SetSelectedDisturbanceType -> {
                _state.update { it.copy(selectedDisturbanceType = event.type) }
            }
            is ReportPhoneEvent.SetSuggestedName -> {
                _state.update { it.copy(suggestedName = event.name) }
            }
            is ReportPhoneEvent.SetComment -> {
                _state.update { it.copy(comment = event.comment) }
            }
            is ReportPhoneEvent.SubmitReport -> {
                submitReport()
            }
            is ReportPhoneEvent.ResetState -> {
                _state.value = ReportPhoneState()
            }
        }
    }
    
    private fun submitReport() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            
            try {
                // TODO: Gọi API để submit báo cáo
                // val result = reportPhoneUseCase.execute(
                //     phoneNumber = state.value.phoneNumber,
                //     emotion = state.value.selectedEmotion,
                //     disturbanceType = state.value.selectedDisturbanceType,
                //     suggestedName = state.value.suggestedName,
                //     comment = state.value.comment
                // )
                
                // Giả lập delay để test
                kotlinx.coroutines.delay(1000)
                
                _state.update { 
                    it.copy(
                        isLoading = false,
                        isSuccess = true
                    )
                }
            } catch (e: Exception) {
                _state.update { 
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Có lỗi xảy ra"
                    )
                }
            }
        }
    }
} 