package com.f19.general_setting.viewed_me.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.di.ErrorMessages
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
    private val getViewedUsersUseCase: GetViewedUsersUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(ViewedMeState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            ProfileManager.userProfile.collectLatest { userProfile ->
//                _state.update { it.copy(userProfile = userProfile) }
            }
        }
    }

    fun onEvent(event: ViewedMeEvent) {
        when (event) {
            is ViewedMeEvent.RefreshViewedUsers -> {
                fetchViewedUsers()
            }
        }
    }

    private fun fetchViewedUsers() {
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                val viewedUsers = getViewedUsersUseCase.execute() // Gọi API qua use case
//                _state.update { it.copy(users = viewedUsers, isLoading = false) }
                Log.d("ViewedMeViewModel", "Fetched viewed users: $viewedUsers")
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: ErrorMessages.UNKNOWN_ERROR, isLoading = false) }
                Log.e("ViewedMeViewModel", "Error fetching viewed users: $e")
            }
        }
    }
}