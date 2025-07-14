package com.f19.general_setting.viewed_me.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.di.ErrorMessages
import com.f19.domain.usecase.user.GetSearchedUsersUseCase
import com.f19.domain.usecase.user.GetViewedUsersUseCase
import com.f19.general_setting.viewed_me.ui.event.ViewedMeEvent
import com.f19.general_setting.viewed_me.ui.state.ViewedMeState
import com.f19.general_setting.viewed_me.ui.state.ViewedMeTab
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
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
        refreshData() // Load initial data for both tabs
    }

    fun onEvent(event: ViewedMeEvent) {
        when (event) {
            is ViewedMeEvent.Refresh -> {
                refreshData()
            }
            is ViewedMeEvent.ChangeTab -> {
                _state.update { it.copy(selectedTab = event.tab) }
                Log.d("ViewedMeViewModel", "Tab changed to: ${event.tab}")
            }
            is ViewedMeEvent.LoadMore -> {
                loadMore(event.tab)
            }
        }
    }

    private fun refreshData() {
        // Reset pagination and fetch initial data for both tabs
        _state.update {
            it.copy(
                isLoading = true,
                viewerPage = 0,
                searchPage = 0,
                hasMoreViewers = true,
                hasMoreSearched = true,
                viewer = null,
                search = null
            )
        }
        viewModelScope.launch {
            fetchViewedUsers(page = 0)
            fetchSearchedUsers(page = 0)
        }
    }

    private fun loadMore(tab: ViewedMeTab) {
        if (tab == ViewedMeTab.VIEWED && !_state.value.hasMoreViewers) return
        if (tab == ViewedMeTab.SEARCHED && !_state.value.hasMoreSearched) return

        _state.update { it.copy(isLoadingMore = true) }
        viewModelScope.launch {
            when (tab) {
                ViewedMeTab.VIEWED -> fetchViewedUsers(_state.value.viewerPage + 1)
                ViewedMeTab.SEARCHED -> fetchSearchedUsers(_state.value.searchPage + 1)
            }
        }
    }

    private fun fetchViewedUsers(page: Int) {
        viewModelScope.launch {
            try {
                val viewedUsersResult = getViewedUsersUseCase.execute(page, 20)
                val viewedUsersResponse = viewedUsersResult.getOrNull()
                _state.update { currentState ->
                    val newContent = if (page == 0) {
                        viewedUsersResponse?.data?.content ?: emptyList()
                    } else {
                        (currentState.viewer?.data?.content ?: emptyList()) +
                                (viewedUsersResponse?.data?.content ?: emptyList())
                    }
                    val hasMore = (viewedUsersResponse?.data?.content?.size ?: 0) >= 20
                    currentState.copy(
                        viewer = viewedUsersResponse?.copy(
                            data = viewedUsersResponse.data?.copy(content = newContent)
                        ),
                        isLoading = false,
                        isLoadingMore = false,
                        viewerPage = page,
                        hasMoreViewers = hasMore,
                        error = null
                    )
                }
                Log.d("ViewedMeViewModel", "Fetched viewed users for page $page: $viewedUsersResponse")
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = e.message ?: ErrorMessages.UNKNOWN_ERROR,
                        isLoading = false,
                        isLoadingMore = false
                    )
                }
                Log.e("ViewedMeViewModel", "Error fetching viewed users for page $page: $e")
            }
        }
    }

    private fun fetchSearchedUsers(page: Int) {
        viewModelScope.launch {
            try {
                val searchedUsersResult = getSearchedUsersUseCase.execute(page, 20)
                val searchedUsersResponse = searchedUsersResult.getOrNull()
                _state.update { currentState ->
                    val newContent = if (page == 0) {
                        searchedUsersResponse?.data?.content ?: emptyList()
                    } else {
                        (currentState.search?.data?.content ?: emptyList()) +
                                (searchedUsersResponse?.data?.content ?: emptyList())
                    }
                    val hasMore = (searchedUsersResponse?.data?.content?.size ?: 0) >= 20
                    currentState.copy(
                        search = searchedUsersResponse?.copy(
                            data = searchedUsersResponse.data?.copy(content = newContent)
                        ),
                        isLoading = false,
                        isLoadingMore = false,
                        searchPage = page,
                        hasMoreSearched = hasMore,
                        error = null
                    )
                }
                Log.d("ViewedMeViewModel", "Fetched searched users for page $page: $searchedUsersResponse")
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = e.message ?: ErrorMessages.UNKNOWN_ERROR,
                        isLoading = false,
                        isLoadingMore = false
                    )
                }
                Log.e("ViewedMeViewModel", "Error fetching searched users for page $page: $e")
            }
        }
    }
}