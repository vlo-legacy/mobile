package com.f19.report_phone.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.helpers.ViewProfileManager
import com.f19.domain.usecase.call.impl.GetGivenNameUseCase
import com.f19.domain.usecase.call.impl.GetNotSpamFeedbackUseCase
import com.f19.domain.usecase.call.impl.ViewProfileUseCase
import com.f19.domain.usecase.contact.impl.CreatePhoneReportUseCase
import com.f19.domain.usecase.contact.impl.GetMyPhoneReportUseCase
import com.f19.local.repository.ApiPhoneCacheLocalRepository
import com.f19.local.repository.ProfileLocalRepository
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.enum.AnnoyanceCode
import com.f19.model.enum.ReportType
import com.f19.model.request.CreatePhoneReportRequest
import com.f19.report_phone.ui.event.ReportPhoneEvent
import com.f19.report_phone.ui.state.ReportPhoneState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
@HiltViewModel
class ReportPhoneViewModel @Inject constructor(
    private val createPhoneReportUseCase: CreatePhoneReportUseCase,
    @ApplicationContext private val context: Context,
    private val viewProfileUseCase: ViewProfileUseCase,
    private val getGivenNameUseCase: GetGivenNameUseCase,
    private val getMyPhoneReportUseCase: GetMyPhoneReportUseCase,
    private val profileLocalRepository: ProfileLocalRepository,
    private val apiPhoneCacheLocalRepository: ApiPhoneCacheLocalRepository,
    private val getNotSpamFeedbackUseCase: GetNotSpamFeedbackUseCase,
) : ViewModel() {
    
    private val _state = MutableStateFlow(ReportPhoneState())
    val state: StateFlow<ReportPhoneState> = _state.asStateFlow()
    
    private val viewProfileManager = ViewProfileManager(
        context = context,
        viewProfileUseCase = viewProfileUseCase,
//        getGivenNameUseCase = getGivenNameUseCase,
        getMyPhoneReportUseCase = getMyPhoneReportUseCase,
        profileLocalRepository = profileLocalRepository,
        apiPhoneCacheLocalRepository=apiPhoneCacheLocalRepository,
        getNotSpamFeedbackUseCase= getNotSpamFeedbackUseCase
    )
    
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
                // Map emotion index to annoyance code
                val annoyanceCode = when (state.value.selectedEmotion) {
                    0 -> AnnoyanceCode.NOT_DESIRED.value
                    1 -> AnnoyanceCode.TIRED.value
                    2 -> AnnoyanceCode.ANNOYING.value
                    3 -> AnnoyanceCode.EXTREMELY_UPSET.value
                    else -> AnnoyanceCode.NOT_DESIRED.value
                }
                
                // Map disturbance type index to report type
                val reportType = when (state.value.selectedDisturbanceType) {
                    0 -> ReportType.ADVERTISING.value
                    1 -> ReportType.SCAM.value
                    2 -> ReportType.SPAM.value
                    else -> ReportType.SPAM.value
                }
                
                val request = CreatePhoneReportRequest(
                    annoyanceCode = annoyanceCode,
                    description = state.value.comment,
                    reportType = reportType,
                    suggestName = state.value.suggestedName
                )
                
                val result = createPhoneReportUseCase.execute(
                    phone = state.value.phoneNumber,
                    request = request
                )
                
                result
                    .onSuccess {
                        // Cập nhật userHaveReported status sau khi báo cáo thành công
                        viewProfileManager.createUserHaveReported(
                            phone = state.value.phoneNumber,
                            coroutineScope = viewModelScope
                        ) { userHaveReported ->
                            // Log để debug
                            android.util.Log.d("ReportPhoneViewModel", "Updated userHaveReported status: $userHaveReported for phone: ${state.value.phoneNumber}")
                        }
                        
                        _state.update {
                            it.copy(
                                isLoading = false,
                                isSuccess = true,
                                success = "Báo cáo thành công"
                            )
                        }
                    }
                    .onError{ exception ->
                        _state.update { 
                            it.copy(
                                isLoading = false,
                                error = exception.message ?: "Có lỗi xảy ra"
                            )
                        }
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

    fun clearMessage() {
        _state.update { it.copy(error = null, success = null) }
    }
} 