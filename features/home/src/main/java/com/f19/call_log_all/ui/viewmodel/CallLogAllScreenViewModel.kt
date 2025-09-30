package com.f19.call_log_all.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.getContactInfo
import com.f19.call.extensions.getSimInfo
import com.f19.call.extensions.profileDB
import com.f19.call_log_all.ui.event.CallLogAllScreenEvent
import com.f19.call_log_all.ui.state.CallFilter
import com.f19.call_log_all.ui.state.CallLogAllScreenState
import com.f19.call_log_all.ui.state.CallLogGroup
import com.f19.call_log_all.ui.state.CallTypeFilter
import com.f19.call_log_all.utils.DateFormatter
import com.f19.common.utils.PhoneUtil.formatPhoneToE164
import com.f19.local.model.CallLogEntry
import com.f19.local.model.CallType
import com.f19.local.repository.CallLogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class CallLogAllScreenViewModel @Inject constructor(
    private val callLogRepository: CallLogRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CallLogAllScreenState())
    val state = _uiState.asStateFlow()

    suspend fun setPhone(phoneNumber: String) {
        val dataPhoneInContact = context.getContactInfo(phoneNumber)
        val simAccounts = context.getSimInfo().sortedBy { it.id }
        
        // Lấy dữ liệu từ profile database
        val profileData = try {
            context.profileDB.getProfileByPhoneNumber(formatPhoneToE164(phoneNumber))
        } catch (e: Exception) {
            null
        }
        
        _uiState.update { 
            val newState = when {
                // Trường hợp 1: Có trong danh bạ (có tên và có ảnh)
                dataPhoneInContact != null && dataPhoneInContact.photoUri != null  -> {
                    it.copy(
                        phoneNumber = phoneNumber,
                        contactName = dataPhoneInContact.name.ifEmpty { phoneNumber },
                        contactInitial = dataPhoneInContact.name.firstOrNull()?.uppercase() ?: phoneNumber.firstOrNull()?.uppercase() ?: "UK",
                        contactPhotoUri = dataPhoneInContact.photoUri,
                        simAccounts = simAccounts
                    )
                }
                
                // Trường hợp 2: Có trong danh bạ (có tên, không có ảnh)
                dataPhoneInContact != null -> {
                    val photoUri = if (profileData?.avatarUrl != null && profileData.avatarUrl!!.isNotEmpty()) {
                        profileData.avatarUrl
                    } else {
                        null
                    }
                    
                    it.copy(
                        phoneNumber = phoneNumber,
                        contactName = dataPhoneInContact.name.ifEmpty { phoneNumber },
                        contactInitial = dataPhoneInContact.name.firstOrNull()?.uppercase() ?: phoneNumber.firstOrNull()?.uppercase() ?: "UK",
                        contactPhotoUri = photoUri,
                        simAccounts = simAccounts
                    )
                }
                
                // Trường hợp 3: Không có trong danh bạ nhưng có trong profile DB
                profileData != null && profileData.name?.isNotEmpty() == true -> {
                    val photoUri = if (profileData.avatarUrl != null && profileData.avatarUrl!!.isNotEmpty()) {
                        profileData.avatarUrl
                    } else {
                        null
                    }
                    
                    it.copy(
                        phoneNumber = phoneNumber,
                        contactName = profileData.name?:"Unknown",
                        contactInitial = profileData.name!!.firstOrNull()?.uppercase() ?: phoneNumber.firstOrNull()?.uppercase() ?: "UK",
                        contactPhotoUri = photoUri,
                        simAccounts = simAccounts
                    )
                }
                
                // Trường hợp 4: Không có dữ liệu nào, sử dụng số điện thoại
                else -> {
                    it.copy(
                        phoneNumber = phoneNumber,
                        contactName = phoneNumber.ifEmpty { "Unknown" },
                        contactInitial = phoneNumber.firstOrNull()?.uppercase() ?: "UK",
                        contactPhotoUri = null,
                        simAccounts = simAccounts
                    )
                }
            }
            
            // Nếu chỉ có 1 SIM, tự động set filter ALL
            if (simAccounts.size < 2) {
                newState.copy(selectedFilter = CallFilter.ALL)
            } else {
                newState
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
                    // Nếu chỉ có 1 SIM, luôn sử dụng filter ALL
                    val actualFilter = if (currentState.simAccounts.size < 2) {
                        CallFilter.ALL
                    } else {
                        event.filter
                    }
                    
                    // Khi chuyển tab SIM, reset call type filter về ALL để hiển thị tất cả cuộc gọi
                    val callTypeFilterToUse = if (currentState.simAccounts.size >= 2) {
                        CallTypeFilter.ALL
                    } else {
                        currentState.selectedCallTypeFilter
                    }
                    
                    // Áp dụng cả SIM filter và call type filter
                    val displayCallLogs = applyCallTypeFilter(
                        currentState = currentState.copy(selectedFilter = actualFilter),
                        callTypeFilter = callTypeFilterToUse
                    )
                    
                    currentState.copy(
                        selectedFilter = actualFilter,
                        selectedCallTypeFilter = callTypeFilterToUse,
                        callLogs = displayCallLogs
                    )
                }
            }
            is CallLogAllScreenEvent.NavigateBack -> {
                // Handle navigation back
            }
            is CallLogAllScreenEvent.OpenMenu -> {
                _uiState.update { it.copy(isMenuExpanded = true) }
            }
            is CallLogAllScreenEvent.CloseMenu -> {
                _uiState.update { it.copy(isMenuExpanded = false) }
            }
            
            // Dropdown menu events
            is CallLogAllScreenEvent.SetUpPageOutgoing -> {
                setUpPage("outgoing")
                _uiState.update { it.copy(isMenuExpanded = false) }
            }
            is CallLogAllScreenEvent.SetUpPageIncoming -> {
                setUpPage("incoming")
                _uiState.update { it.copy(isMenuExpanded = false) }
            }
            is CallLogAllScreenEvent.SetUpPageMissed -> {
                setUpPage("missed")
                _uiState.update { it.copy(isMenuExpanded = false) }
            }
            is CallLogAllScreenEvent.SetUpPageBlocked -> {
                setUpPage("blocked")
                _uiState.update { it.copy(isMenuExpanded = false) }
            }
            is CallLogAllScreenEvent.ResetCallTypeFilter -> {
                _uiState.update { currentState ->
                    val resetCallLogs = applyCallTypeFilter(
                        currentState = currentState,
                        callTypeFilter = CallTypeFilter.ALL
                    )
                    currentState.copy(
                        selectedCallTypeFilter = CallTypeFilter.ALL,
                        callLogs = resetCallLogs
                    )
                }
            }
            is CallLogAllScreenEvent.StartCall -> {
                callHandle(_uiState.value.phoneNumber)
            }
        }
    }

    fun callHandle(number: String) {
        _uiState.update {
            it.copy(
                showCallUiHandle = true,
                phoneNumber = number
            )
        }
        Log.d("aa",_uiState.value.showCallUiHandle.toString())
    }

    fun onCallUiHandleDismiss() {
        _uiState.update { it.copy(showCallUiHandle = false) }
    }

    private fun loadCallLogs(phoneNumber: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            try {
                // Lấy tất cả call logs cho số điện thoại này
                val allCallLogs = callLogRepository.getCallLogsByPhoneNumber(phoneNumber, Int.MAX_VALUE)
                
                // Tách riêng call logs theo SIM
                val sim1CallLogs = allCallLogs.filter { it.simSlot == 1 }
                val sim2CallLogs = allCallLogs.filter { it.simSlot == 2 }
                
                // Group theo ngày cho từng SIM
                val sim1GroupedCallLogs = groupCallLogsByDate(sim1CallLogs)
                val sim2GroupedCallLogs = groupCallLogsByDate(sim2CallLogs)
                val allGroupedCallLogs = groupCallLogsByDate(allCallLogs)
                
                // Áp dụng cả SIM filter và call type filter
                val displayCallLogs = applyCallTypeFilter(
                    currentState = _uiState.value.copy(
                        sim1CallLogs = sim1GroupedCallLogs,
                        sim2CallLogs = sim2GroupedCallLogs
                    ),
                    callTypeFilter = _uiState.value.selectedCallTypeFilter
                )
                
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

    // Dropdown menu methods
    private fun setUpPage(pageType: String) {
        val callTypeFilter = when (pageType) {
            "outgoing" -> CallTypeFilter.OUTGOING
            "incoming" -> CallTypeFilter.INCOMING
            "missed" -> CallTypeFilter.MISSED
            "blocked" -> CallTypeFilter.BLOCKED
            else -> CallTypeFilter.ALL
        }
        
        _uiState.update { currentState ->
            val filteredCallLogs = applyCallTypeFilter(
                currentState = currentState,
                callTypeFilter = callTypeFilter
            )
            
            currentState.copy(
                selectedCallTypeFilter = callTypeFilter,
                callLogs = filteredCallLogs
            )
        }
    }

    /**
     * Áp dụng bộ lọc call type cho danh sách cuộc gọi
     * Xử lý cho cả trường hợp máy có 1 SIM và nhiều SIM
     */
    private fun applyCallTypeFilter(
        currentState: CallLogAllScreenState,
        callTypeFilter: CallTypeFilter
    ): List<CallLogGroup> {
        // Lấy danh sách call logs dựa trên SIM filter hiện tại
        val baseCallLogs = when (currentState.selectedFilter) {
            CallFilter.ALL -> {
                // Gộp tất cả calls từ cả 2 SIM
                currentState.sim1CallLogs.flatMap { it.calls } + 
                currentState.sim2CallLogs.flatMap { it.calls }
            }
            CallFilter.SIM1 -> currentState.sim1CallLogs.flatMap { it.calls }
            CallFilter.SIM2 -> currentState.sim2CallLogs.flatMap { it.calls }
        }
        
        // Lọc theo call type
        val filteredCalls = when (callTypeFilter) {
            CallTypeFilter.ALL -> baseCallLogs
            CallTypeFilter.OUTGOING -> baseCallLogs.filter { it.type == CallType.OUTGOING }
            CallTypeFilter.INCOMING -> baseCallLogs.filter { it.type == CallType.INCOMING }
            CallTypeFilter.MISSED -> baseCallLogs.filter { it.type == CallType.MISSED }
            CallTypeFilter.BLOCKED -> baseCallLogs.filter { it.type == CallType.BLOCKED }
        }
        
        // Group lại theo ngày
        return groupCallLogsByDate(filteredCalls)
    }

    private fun deleteAllCalls() {
        // TODO: Implement logic to delete all calls
        viewModelScope.launch {
            try {
                // Delete all call logs for current phone number
                // callLogRepository.deleteAllCallLogs(phoneNumber)
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(error = e.message ?: "Failed to delete calls")
                }
            }
        }
    }

    /**
     * Lấy thông tin về filter hiện tại để hiển thị cho người dùng
     */
    fun getCurrentFilterInfo(): String {
        val state = _uiState.value
        val simInfo = when (state.selectedFilter) {
            CallFilter.ALL -> "Tất cả SIM"
            CallFilter.SIM1 -> "SIM 1"
            CallFilter.SIM2 -> "SIM 2"
        }
        
        val callTypeInfo = when (state.selectedCallTypeFilter) {
            CallTypeFilter.ALL -> "Tất cả cuộc gọi"
            CallTypeFilter.OUTGOING -> "Cuộc gọi đi"
            CallTypeFilter.INCOMING -> "Cuộc gọi đến"
            CallTypeFilter.MISSED -> "Cuộc gọi nhỡ"
            CallTypeFilter.BLOCKED -> "Cuộc gọi bị chặn"
        }
        
        return "$callTypeInfo - $simInfo"
    }

    private fun showDefaultSimSelection() {
        // TODO: Implement logic to show default SIM selection dialog
        // This should show a dialog to select default SIM when there are 2+ SIMs
    }

}