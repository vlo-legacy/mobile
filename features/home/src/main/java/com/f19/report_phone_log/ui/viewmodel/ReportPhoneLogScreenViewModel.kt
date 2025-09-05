package com.f19.report_phone_log.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.contact.impl.GetMyPhoneReportUseCase
import com.f19.domain.usecase.contact.impl.GetPhoneReportsUseCase
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.report_phone_log.ui.state.ReportPhoneLogScreenState
import com.f19.report_phone_log.ui.state.Seg
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ReportPhoneLogScreenViewModel @Inject constructor(
    private val getMyPhoneReportUseCase: GetMyPhoneReportUseCase,
    private val getPhoneReportsUseCase: GetPhoneReportsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportPhoneLogScreenState())
    val state: StateFlow<ReportPhoneLogScreenState> = _uiState.asStateFlow()

    fun setPhone(phone: String) {
        _uiState.update { it.copy(phone = phone) }
        loadMyReport()
        loadPhoneReports()
    }

    fun loadMyReport(phone: String = state.value.phone) {
        if (phone.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, success = null) }
            getMyPhoneReportUseCase.execute(phone)
                .onSuccess { res ->
                    _uiState.update { it.copy(myReport = res.data.content, isLoading = false) }
                }
                .onError { ex ->
                    _uiState.update { it.copy(error = ex.message, isLoading = false) }
                }
        }
    }

    fun loadPhoneReports(phone: String = state.value.phone, page: Int = 0, pageSize: Int = state.value.size) {
        if (phone.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, success = null) }
            getPhoneReportsUseCase.execute(phone, page, pageSize)
                .onSuccess { res ->
                    val data = res.data
                    _uiState.update {
                        it.copy(
                            reports = data?.content ?: emptyList(),
                            total = data?.total ?: 0,
                            page = data?.page ?: page,
                            size = data?.size ?: pageSize,
                            totalPages = data?.totalPages ?: 0,
                            isLoading = false
                        )
                    }
                }
                .onError { ex ->
                    _uiState.update { it.copy(error = ex.message, isLoading = false) }
                }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(error = null, success = null) }
    }

    fun onSegmentChange(seg: Seg) {
        _uiState.update { it.copy(segFilter = seg) }


    }
}