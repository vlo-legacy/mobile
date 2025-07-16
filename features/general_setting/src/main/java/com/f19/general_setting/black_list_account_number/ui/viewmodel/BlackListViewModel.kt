package com.f19.general_setting.black_list_account_number.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.common.BlockedNumbersManager
import com.f19.common.constants.Destination
import com.f19.domain.di.ErrorMessages
import com.f19.domain.usecase.user.DeleteItemBlackListUseCase
import com.f19.domain.usecase.user.GetBlackListUseCase
import com.f19.general_setting.black_list_account_number.ui.event.BlackListEvent
import com.f19.general_setting.black_list_account_number.ui.event.EventBlacklist
import com.f19.general_setting.black_list_account_number.ui.state.BlackListState
import com.f19.model.response.AccountBlocked
import com.f19.model.response.BlackListResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BlackListViewModel @Inject constructor(
    private val getBlackListUseCase: GetBlackListUseCase,
    private val deleteItemBlackListUseCase: DeleteItemBlackListUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(BlackListState())
    val state: StateFlow<BlackListState> = _state.asStateFlow()

    init {
        refreshData()
        observeEvents()
    }

    private fun observeEvents() {
        viewModelScope.launch {
            EventBlacklist.eventFlow.collect { event ->
                when (event) {
                    is EventBlacklist.BlacklistEvent.RefreshBlackList -> {
                        refreshData() // Refresh danh sách khi nhận sự kiện
                    }
                    is EventBlacklist.BlacklistEvent.DeleteBlackListAccount -> {
                        deleteAccount(event.id)
                    }
                    else -> Unit
                }
            }
        }
    }

    fun onEvent(event: BlackListEvent) {
        when (event) {
            is BlackListEvent.Refresh -> {
                refreshData()
            }
            is BlackListEvent.LoadMore -> {
                loadMore()
            }
            is BlackListEvent.AddBlackList -> {
                event.navController.navigate(Destination.AddBlackList.path)
            }
            is BlackListEvent.DeleteAccount -> {
                deleteAccount(event.id)
            }
            is BlackListEvent.DetailAccount -> {
                event.navController.navigate(Destination.DetailBlackList.path)
            }
            is BlackListEvent.OnEditClick -> {
                event.navController.navigate(
                    Destination.EditBlackList.withArgs(
                        event.id,
                        event.bankCode,
                        event.accountName,
                        event.accountNumber,
                    )
                )
            }
        }
    }

    private fun refreshData() {
        _state.update {
            it.copy(
                isLoading = true,
                page = 0,
                hasMore = true,
                blockedAccounts = emptyList(),
                error = null,
                successMessage = null
            )
        }
        viewModelScope.launch {
            fetchBlackList(page = 0)
        }
    }

    private fun loadMore() {
        if (!_state.value.hasMore) return

        _state.update { it.copy(isLoadingMore = true) }
        viewModelScope.launch {
            fetchBlackList(_state.value.page + 1)
        }
    }

    private fun fetchBlackList(page: Int) {
        viewModelScope.launch {
            try {
                val blackListResult = getBlackListUseCase.execute(page, 10)
                val blackListResponse = blackListResult.getOrNull()
                _state.update { currentState ->
                    val newContent = if (page == 0) {
                        blackListResponse?.data?.content ?: emptyList()
                    } else {
                        val existingIds = currentState.blockedAccounts.map { it.id }.toSet()
                        val newItems = (blackListResponse?.data?.content ?: emptyList())
                            .filter { !existingIds.contains(it.id) }
                        currentState.blockedAccounts + newItems
                    }
                    val hasMore = (blackListResponse?.data?.content?.size ?: 0) >= 10
                    Log.d("BlackListViewModel", "Fetched black list for page $page, new items: ${newContent.size}, total: ${newContent.map { it.id }}")
                    currentState.copy(
                        blockedAccounts = newContent.distinctBy { it.id },
                        isLoading = false,
                        isLoadingMore = false,
                        page = page,
                        hasMore = hasMore,
                        error = null,
                        successMessage = null
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = e.message ?: ErrorMessages.UNKNOWN_ERROR,
                        isLoading = false,
                        isLoadingMore = false,
                        successMessage = null
                    )
                }
                Log.e("BlackListViewModel", "Error fetching black list for page $page: $e")
            }
        }
    }

    private fun deleteAccount(id: String) {
        viewModelScope.launch {
            try {
                val account = _state.value.blockedAccounts.find { it.id == id }
                if (account == null) {
                    _state.update {
                        it.copy(
                            error = "Không tìm thấy tài khoản chặn với ID: $id",
                            successMessage = null
                        )
                    }
                    Log.e("BlackListViewModel", "Không tìm thấy tài khoản chặn với ID: $id")
                    return@launch
                }

                val result = deleteItemBlackListUseCase.execute(id)
                result.onSuccess {
                    _state.update { currentState ->
                        currentState.copy(
                            blockedAccounts = currentState.blockedAccounts.filterNot { it.id == id },
                            error = null,
                            successMessage = "Xóa số chặn thành công: ${account.accountNumber}"
                        )
                    }
                    // Gửi sự kiện xóa tài khoản
                    EventBlacklist.sendEvent(EventBlacklist.BlacklistEvent.DeleteBlackListAccount(id))
                }.onFailure { e ->
                    _state.update {
                        it.copy(
                            error = e.message ?: ErrorMessages.UNKNOWN_ERROR,
                            successMessage = null
                        )
                    }
                    Log.e("BlackListViewModel", "Lỗi khi xóa số chặn ID=$id: ${e.message}")
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = e.message ?: ErrorMessages.UNKNOWN_ERROR,
                        successMessage = null
                    )
                }
                Log.e("BlackListViewModel", "Lỗi khi gọi API xóa số chặn: ${e.message}")
            }
        }
    }

    fun addAccount(account: AccountBlocked) {
        _state.update { currentState ->
            currentState.copy(
                blockedAccounts = currentState.blockedAccounts + account,
                successMessage = "Thêm số chặn thành công: ${account.accountNumber}"
            )
        }
        // Refresh danh sách để đảm bảo đồng bộ
        refreshData()
    }

    fun editAccountName(accountId: String, newName: String) {
        _state.update { currentState ->
            currentState.copy(
                blockedAccounts = currentState.blockedAccounts.map {
                    if (it.id == accountId) it.copy(accountName = newName) else it
                },
                successMessage = "Cập nhật tên thành công"
            )
        }
    }

    fun editAccount(account: AccountBlocked) {
        // Optional: Navigate or open edit screen
    }
}