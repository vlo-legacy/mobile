package com.f19.general_setting.black_list_account_number.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.common.constants.Destination
import com.f19.domain.di.ErrorMessages
import com.f19.domain.usecase.user.GetBlackListUseCase
import com.f19.general_setting.black_list_account_number.ui.event.BlackListEvent
import com.f19.general_setting.black_list_account_number.ui.state.BlackListState
import com.f19.model.response.BlackListData
import com.f19.model.response.BlackListResponse
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.model.response.AccountBlocked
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
    private val userSettingLocalRepository: UserSettingLocalRepository
) : ViewModel() {

    private val _state = MutableStateFlow(BlackListState())
    val state: StateFlow<BlackListState> = _state.asStateFlow()

    init {
        refreshData() // Load initial data
    }

    fun onEvent(event: BlackListEvent) {
        when (event) {
            is BlackListEvent.Refresh -> {
                refreshData()
            }
            is BlackListEvent.LoadMore -> {
                loadMore()
            }
            is BlackListEvent.AddBlackList  -> {
                event.navController.navigate(Destination.AddBlackList.path)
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
                error = null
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
                val blackListResult = getBlackListUseCase.execute(page, 10) // Gọi API với page và size
                val blackListResponse = blackListResult.getOrNull()
                _state.update { currentState ->
                    val newContent = if (page == 0) {
                        blackListResponse?.data?.content ?: emptyList()
                    } else {
                        currentState.blockedAccounts + (blackListResponse?.data?.content ?: emptyList())
                    }
                    val hasMore = (blackListResponse?.data?.content?.size ?: 0) >= 10
                    currentState.copy(
                        blockedAccounts = newContent,
                        isLoading = false,
                        isLoadingMore = false,
                        page = page,
                        hasMore = hasMore,
                        error = null
                    )
                }
                Log.d("BlackListViewModel", "Fetched black list for page $page: $blackListResponse")
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = e.message ?: ErrorMessages.UNKNOWN_ERROR,
                        isLoading = false,
                        isLoadingMore = false
                    )
                }
                Log.e("BlackListViewModel", "Error fetching black list for page $page: $e")
            }
        }
    }

    // Các hàm tương tự để quản lý danh sách (nếu cần)
    fun addAccount(account: AccountBlocked) {
        _state.update { currentState ->
            currentState.copy(blockedAccounts = currentState.blockedAccounts + account)
        }
    }

    fun deleteAccount(account: AccountBlocked) {
        _state.update { currentState ->
            currentState.copy(blockedAccounts = currentState.blockedAccounts.filterNot { it.id == account.id })
        }
    }

    fun editAccountName(accountId: String, newName: String) {
        _state.update { currentState ->
            currentState.copy(
                blockedAccounts = currentState.blockedAccounts.map {
                    if (it.id == accountId) it.copy(accountName = newName) else it
                }
            )
        }
    }

    fun editAccount(account: AccountBlocked) {
        // Optional: Navigate or open edit screen
    }
}