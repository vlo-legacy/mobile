package com.f19.general_setting.viewed_me.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import com.f19.domain.usecase.user.GetSearchedUsersUseCase
import com.f19.domain.usecase.user.GetViewedUsersUseCase
import com.f19.general_setting.viewed_me.ui.ViewedMeTab
import com.f19.model.response.Viewer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class ViewedMeViewModel @Inject constructor(
    getViewedUsersUseCase: GetViewedUsersUseCase,
    getSearchedUsersUseCase: GetSearchedUsersUseCase,
) : ViewModel() {
    private val _selectedTab = MutableStateFlow(ViewedMeTab.VIEWED)
    val selectedTab = _selectedTab.asStateFlow()

    val paginatedViewedMe: Flow<PagingData<Viewer>> =
        getViewedUsersUseCase()
            .cachedIn(viewModelScope)

    val paginatedSearchedMe: Flow<PagingData<Viewer>> =
        getSearchedUsersUseCase()
            .cachedIn(viewModelScope)

    fun onSelectTab(tab: ViewedMeTab) {
        _selectedTab.update { tab }
    }
}