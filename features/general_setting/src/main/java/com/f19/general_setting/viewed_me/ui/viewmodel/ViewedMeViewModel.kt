package com.f19.general_setting.viewed_me.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.di.ErrorMessages
import com.f19.domain.usecase.user.GetSearchedUsersUseCase
import com.f19.domain.usecase.user.GetViewedUsersUseCase
import com.f19.general_setting.viewed_me.ui.event.ViewedMeEvent
import com.f19.general_setting.viewed_me.ui.state.ViewedMeState
import com.f19.network.api.ProfileManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ViewedMeViewModel @Inject constructor(
    private val getViewedUsersUseCase: GetViewedUsersUseCase,
    private val getSearchedUsersUseCase: GetSearchedUsersUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(ViewedMeState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            fetchViewedUsers() // Gọi fetchViewedUsers ngay từ đầu
            fetchSearchedUsers() // Gọi fetchSearchedUsers ngay từ đầu
        }
    }

    fun onEvent(event: ViewedMeEvent) {
        when (event) {
            is ViewedMeEvent.RefreshViewedUsers -> {
                fetchViewedUsers()
            }
            is ViewedMeEvent.ChangeTab -> {
                _state.update { it.copy(selectedTab = event.tab) }
                Log.d("ViewedMeViewModel", "Tab changed to: ${event.tab}")
            }
        }
    }

    private fun fetchViewedUsers() {
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                val viewedUsersResult = getViewedUsersUseCase.execute() // Trả về Result<ViewerResponse>
                val viewedUsersResponse = viewedUsersResult.getOrNull() // Lấy ViewerResponse hoặc null nếu thất bại
                _state.update { it.copy(viewer = viewedUsersResponse, isLoading = false) }
                Log.d("ViewedMeViewModel", "Fetched viewed users: $viewedUsersResponse")
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: ErrorMessages.UNKNOWN_ERROR, isLoading = false) }
                Log.e("ViewedMeViewModel", "Error fetching viewed users: $e")
            }
        }
    }

    private fun fetchSearchedUsers() {
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                val searchedUsersResult = getSearchedUsersUseCase.execute() // Trả về Result<ViewerResponse>
                val searchedUsersResponse = searchedUsersResult.getOrNull() // Lấy ViewerResponse hoặc null nếu thất bại
                _state.update { it.copy(search = searchedUsersResponse, isLoading = false) }
                Log.d("ViewedMeViewModel", "Fetched searched users: $searchedUsersResponse")
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: ErrorMessages.UNKNOWN_ERROR, isLoading = false) }
                Log.e("ViewedMeViewModel", "Error fetching searched users: $e")
            }
        }
    }
}