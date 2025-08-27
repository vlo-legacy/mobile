package com.f19.filtered_call_list.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.content.Context
import android.util.Log
import com.f19.call.model.CallLogItem
import com.f19.call.model.RecentCall
import com.f19.call.extensions.toDayCode
import com.f19.call.helpers.CallLogManager
import com.f19.call.helpers.BlockedContactManager
import com.f19.domain.usecase.contact.CreatePhoneReportUseCase
import com.f19.domain.usecase.contact.GetBlockedContactsUseCase
import com.f19.local.repository.CallLogLocalRepository
import com.f19.filtered_call_list.ui.state.FilteredCallListState
import com.f19.phone.ui.state.ProfileLoadingState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import kotlin.text.ifEmpty

@HiltViewModel
class FilteredCallListViewModel @Inject constructor(
    private val callLogLocalRepository: CallLogLocalRepository,
    private val getBlockedContactsUseCase: GetBlockedContactsUseCase,
    private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(FilteredCallListState())
    val state: StateFlow<FilteredCallListState> = _state.asStateFlow()
    
    private val callLogManager = CallLogManager(context, callLogLocalRepository)
    private val blockedContactManager = BlockedContactManager(context, getBlockedContactsUseCase)

    fun setUpPage(page: String) {
        _state.update { it.copy(page = page) }
        // Khởi tạo CallLogManager và lấy dữ liệu
        initCallLogAndLoadFilteredData(page)
    }
    
    private fun initCallLogAndLoadFilteredData(page: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            
            try {
                // Kiểm tra xem CallLogManager đã được sync chưa
                if (!callLogManager.getSyncStatus()) {
                    // Nếu chưa sync, khởi tạo CallLogManager
                    callLogManager.initCallLog(emptyList(), viewModelScope)
                    
                    // Đợi một chút để CallLogManager hoàn thành việc sync
                    delay(1000)
                }
                
                // Sau đó lấy dữ liệu đã được lọc
                loadFilteredCallLogs(page)
            } catch (e: Exception) {
                _state.update { 
                    it.copy(
                        error = e.message,
                        isLoading = false
                    ) 
                }
            }
        }
    }

    private fun loadFilteredCallLogs(page: String) {
        viewModelScope.launch {
            try {
                // Sử dụng CallLogManager để lấy dữ liệu đã được lọc
                val filteredRecentCalls = callLogManager.getFilteredCallLogsByPage(page)
                val filteredCalls = convertRecentCallsToCallLogItems(filteredRecentCalls)
                
                _state.update { 
                    it.copy(
                        allLogs = filteredCalls,
                        isLoading = false
                    ) 
                }
            } catch (e: Exception) {
                _state.update { 
                    it.copy(
                        error = e.message,
                        isLoading = false
                    ) 
                }
            }
        }
    }
    
    private fun convertRecentCallsToCallLogItems(recentCalls: List<RecentCall>): List<CallLogItem> {
        if (recentCalls.isEmpty()) return emptyList()
        
        val result = mutableListOf<CallLogItem>()
        
        // Nhóm cuộc gọi theo ngày
        val groupedByDay = recentCalls.groupBy { it.startTS.toDayCode() }
        
        groupedByDay.forEach { (dayCode, calls) ->
            // Thêm date header
            result.add(CallLogItem.Date(calls.first().startTS, dayCode))
            
            // Thêm các cuộc gọi trong ngày
            calls.forEach { recentCall ->
                result.add(recentCall)
            }
        }
        
        return result
    }


    
    /**
     * Refresh dữ liệu cuộc gọi từ CallLogManager
     */
    fun refreshCallLogData() {
        viewModelScope.launch {
            try {
                // Sử dụng CallLogManager để refresh dữ liệu
                callLogManager.refreshCallLog(true, emptyList(), viewModelScope)
                
                // Đợi một chút để CallLogManager hoàn thành việc refresh
                delay(1000)
                
                // Sau đó load lại dữ liệu đã được lọc
                val currentPage = _state.value.page
                if (currentPage.isNotEmpty()) {
                    loadFilteredCallLogs(currentPage)
                }
            } catch (e: Exception) {
                _state.update { 
                    it.copy(
                        error = e.message,
                        isLoading = false
                    ) 
                }
            }
        }
    }
    
    // Selection mode methods
    fun toggleSelect(item: RecentCall) {
        val currentState = _state.value
        val currentSelected = currentState.selectedItems.toMutableSet()
        
        if (currentSelected.contains(item)) {
            currentSelected.remove(item)
        } else {
            currentSelected.add(item)
        }
        
        _state.update { 
            it.copy(
                selectedItems = currentSelected,
                selectionMode = currentSelected.isNotEmpty()
            ) 
        }
    }
    
    fun clearSelection() {
        _state.update { 
            it.copy(
                selectedItems = emptySet(),
                selectionMode = false
            ) 
        }
    }
    
    fun selectAllOrClear() {
        val currentState = _state.value
        val currentLogs = currentState.allLogs.filterIsInstance<RecentCall>()
        val currentSelected = currentState.selectedItems
        
        if (currentSelected.size == currentLogs.size && currentLogs.isNotEmpty()) {
            // Nếu đã chọn tất cả thì bỏ chọn tất cả
            clearSelection()
        } else {
            // Nếu chưa chọn tất cả thì chọn tất cả
            _state.update { 
                it.copy(
                    selectedItems = currentLogs.toSet(),
                    selectionMode = true
                ) 
            }
        }
    }

    fun callHandle(number: String) {
        _state.update {
            it.copy(
                showCallUiHandle = true,
                phoneNumber = number
            )
        }
    }

    fun onCallUiHandleDismiss() {
        _state.update { it.copy(showCallUiHandle = false) }
    }

    fun blockSelected() {
        Log.d("FilteredCallListViewModel", "Blocking ${_state.value.selectedItems.size} selected calls")
        
        val currentPage = _state.value.page
        var completedCount = 0
        val totalCount = _state.value.selectedItems.size
        
        _state.value.selectedItems.forEach { recentCall ->
            blockedContactManager.createBlockedContactFromPhone(
                phone = recentCall.phoneNumber,
                name = recentCall.name.ifEmpty { recentCall.phoneNumber },
                coroutineScope = viewModelScope,
                onLoading = {
                    _state.update { it.copy(isLoading = true) }
                },
                onSuccess = {
                    completedCount++
                    if (completedCount == totalCount) {
                        _state.update { it.copy(isLoading = false) }
                        clearSelection()
                        // Reload dữ liệu sau khi block thành công
                        loadFilteredCallLogs(currentPage)
                    }
                },
                onError = { e ->
                    Log.e("FilteredCallListViewModel", "Error blocking contact ${recentCall.phoneNumber}: ${e.toString()}")
                    completedCount++
                    if (completedCount == totalCount) {
                        _state.update { it.copy(isLoading = false) }
                        clearSelection()
                        // Reload dữ liệu sau khi block thành công
                        loadFilteredCallLogs(currentPage)
                    }
                }
            )
        }
    }
    
    fun deleteSelected() {
        viewModelScope.launch {
            try {
                Log.d("FilteredCallListViewModel", "Deleting ${_state.value.selectedItems.size} selected calls")
                
                _state.update { it.copy(isLoading = true) }
                
                val currentPage = _state.value.page
                
                // Xóa các cuộc gọi đã chọn
                callLogManager.deleteRecentCalls(_state.value.selectedItems.toList()) {
                    Log.d("FilteredCallListViewModel", "Successfully deleted selected calls")
                    _state.update { it.copy(isLoading = false) }
                    clearSelection()
                    
                    // Reload dữ liệu sau khi xóa thành công
                    loadFilteredCallLogs(currentPage)
                }
                
            } catch (e: Exception) {
                Log.e("FilteredCallListViewModel", "Error deleting selected calls", e)
                _state.update { it.copy(isLoading = false) }
            }
        }
    }
    
    fun deleteAllCalls() {
        viewModelScope.launch {
            try {
                Log.d("FilteredCallListViewModel", "Deleting all calls for page: ${_state.value.page}")
                
                _state.update { it.copy(isLoading = true) }
                
                val currentPage = _state.value.page
                
                // Xóa tất cả cuộc gọi theo page hiện tại
                callLogManager.deleteAllCallsByPage(_state.value.page) {
                    Log.d("FilteredCallListViewModel", "Successfully deleted all calls for page: ${_state.value.page}")
                    _state.update { it.copy(isLoading = false) }
                    
                    // Reload dữ liệu sau khi xóa thành công
                    loadFilteredCallLogs(currentPage)
                }
                
            } catch (e: Exception) {
                Log.e("FilteredCallListViewModel", "Error deleting all calls", e)
                _state.update { it.copy(isLoading = false) }
            }
        }
    }
} 