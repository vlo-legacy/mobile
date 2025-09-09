package com.f19.call_log_all.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.getContactInfo
import com.f19.call_log_all.ui.event.CallLogAllScreenEvent
import com.f19.call_log_all.ui.state.CallFilter
import com.f19.call_log_all.ui.state.CallLogAllScreenState
import com.f19.call_log_all.ui.state.CallLogGroup
import com.f19.call_log_all.utils.DateFormatter
import com.f19.local.model.CallLogEntry
import com.f19.local.repository.CallLogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject
import kotlin.text.ifEmpty

@HiltViewModel
class CallLogAllScreenViewModel @Inject constructor(
    private val callLogRepository: CallLogRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CallLogAllScreenState())
    val state = _uiState.asStateFlow()

    fun setPhone(phoneNumber: String) {
        val dataPhoneInContact = context.getContactInfo(phoneNumber)

        _uiState.update { 
            if (dataPhoneInContact != null) {
                // Cập nhật state theo data từ contact
                it.copy(
                    contactName = dataPhoneInContact.name.ifEmpty { phoneNumber },
                    contactInitial = dataPhoneInContact.name.firstOrNull()?.uppercase() ?: phoneNumber.firstOrNull()?.uppercase() ?: "UK",
                    contactPhotoUri = dataPhoneInContact.photoUri
                )
            } else {
                // Sử dụng logic cũ nếu không có contact info
                it.copy(
                    contactName = phoneNumber.ifEmpty { "Unknown" },
                    contactInitial = phoneNumber.firstOrNull()?.uppercase() ?: "UK"
                )
            }
        }
    }

    fun onEvent(event: CallLogAllScreenEvent) {
        when (event) {
            is CallLogAllScreenEvent.LoadCallLogs -> {
                loadCallLogs(event.phoneNumber)
            }
            is CallLogAllScreenEvent.FilterChanged -> {
                _uiState.update { currentState ->
                    val displayCallLogs = when (event.filter) {
                        CallFilter.ALL -> {
                            // Gộp tất cả calls từ cả 2 SIM và group lại theo ngày
                            val allCalls = currentState.sim1CallLogs.flatMap { it.calls } + 
                                         currentState.sim2CallLogs.flatMap { it.calls }
                            groupCallLogsByDate(allCalls)
                        }
                        CallFilter.SIM1 -> currentState.sim1CallLogs
                        CallFilter.SIM2 -> currentState.sim2CallLogs
                    }
                    currentState.copy(
                        selectedFilter = event.filter,
                        callLogs = displayCallLogs
                    )
                }
            }
            is CallLogAllScreenEvent.NavigateBack -> {
                // Handle navigation back
            }
            is CallLogAllScreenEvent.OpenMenu -> {
                // Handle menu opening
            }
        }
    }

    private fun loadCallLogs(phoneNumber: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            try {
                // Lấy tất cả call logs cho số điện thoại này
                val allCallLogs = callLogRepository.getCallLogsByPhoneNumber(phoneNumber, Int.MAX_VALUE)
                
                // Tách riêng call logs theo SIM
                val sim1CallLogs = allCallLogs.filter { it.simSlot == 0 }
                val sim2CallLogs = allCallLogs.filter { it.simSlot == 1 }
                
                // Group theo ngày cho từng SIM
                val sim1GroupedCallLogs = groupCallLogsByDate(sim1CallLogs)
                val sim2GroupedCallLogs = groupCallLogsByDate(sim2CallLogs)
                val allGroupedCallLogs = groupCallLogsByDate(allCallLogs)
                
                // Chọn data hiển thị dựa trên filter hiện tại
                val displayCallLogs = when (_uiState.value.selectedFilter) {
                    CallFilter.ALL -> allGroupedCallLogs
                    CallFilter.SIM1 -> sim1GroupedCallLogs
                    CallFilter.SIM2 -> sim2GroupedCallLogs
                }
                
                _uiState.update { 
                    it.copy(
                        callLogs = displayCallLogs,
                        sim1CallLogs = sim1GroupedCallLogs,
                        sim2CallLogs = sim2GroupedCallLogs,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Unknown error occurred"
                    )
                }
            }
        }
    }

    private fun groupCallLogsByDate(callLogs: List<CallLogEntry>): List<CallLogGroup> {
        val locale = Locale.getDefault()
        val grouped = callLogs.groupBy { callLog ->
            val calendar = Calendar.getInstance(locale)
            calendar.timeInMillis = callLog.timestamp
            
            // Nhóm theo ngày tháng cụ thể thay vì "today", "yesterday"
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)
            
            "$year-$month-$day"
        }

        return grouped.map { (dateKey, calls) ->
            val dateLabel = DateFormatter.formatCallLogDate(calls.first().timestamp, locale)
            
            CallLogGroup(
                date = dateKey,
                dateLabel = dateLabel,
                calls = calls.sortedByDescending { it.timestamp } // Sắp xếp theo timestamp giảm dần
            )
        }.sortedByDescending { group ->
            // Sắp xếp theo ngày giảm dần
            val parts = group.date.split("-")
            if (parts.size == 3) {
                val year = parts[0].toIntOrNull() ?: 0
                val month = parts[1].toIntOrNull() ?: 0
                val day = parts[2].toIntOrNull() ?: 0
                year * 10000 + month * 100 + day
            } else {
                0
            }
        }
    }


}