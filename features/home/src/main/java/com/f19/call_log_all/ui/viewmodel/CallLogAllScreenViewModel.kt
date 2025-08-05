package com.f19.call_log_all.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call_log_all.ui.event.CallLogAllScreenEvent
import com.f19.call_log_all.ui.state.CallFilter
import com.f19.call_log_all.ui.state.CallLogAllScreenState
import com.f19.call_log_all.ui.state.CallLogGroup
import com.f19.call_log_all.utils.DateFormatter
import com.f19.local.model.CallLogEntry
import com.f19.local.repository.CallLogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class CallLogAllScreenViewModel @Inject constructor(
    private val callLogRepository: CallLogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CallLogAllScreenState())
    val state = _uiState.asStateFlow()

    fun onEvent(event: CallLogAllScreenEvent) {
        when (event) {
            is CallLogAllScreenEvent.LoadCallLogs -> {
                loadCallLogs(event.phoneNumber)
            }
            is CallLogAllScreenEvent.FilterChanged -> {
                _uiState.update { it.copy(selectedFilter = event.filter) }
                // Reload call logs with new filter
                val currentPhoneNumber = _uiState.value.contactName
                if (currentPhoneNumber.isNotEmpty()) {
                    loadCallLogs(currentPhoneNumber)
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
                
                // Filter theo SIM nếu cần
                val filteredCallLogs = when (_uiState.value.selectedFilter) {
                    CallFilter.ALL -> allCallLogs
                    CallFilter.SIM1 -> allCallLogs.filter { it.simSlot == 0 }
                    CallFilter.SIM2 -> allCallLogs.filter { it.simSlot == 1 }
                }
                
                val groupedCallLogs = groupCallLogsByDate(filteredCallLogs)
                
                _uiState.update { 
                    it.copy(
                        callLogs = groupedCallLogs,
                        isLoading = false,
                        contactName = phoneNumber.ifEmpty { "Unknown" },
                        contactInitial = phoneNumber.firstOrNull()?.uppercase() ?: "U"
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