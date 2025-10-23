package com.f19.general_setting.viewed_me.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.f19.domain.usecase.user.impl.GetSearchedUsersUseCase
import com.f19.domain.usecase.user.impl.GetViewedUsersUseCase
import com.f19.general_setting.viewed_me.ui.ViewedMeTab
import com.f19.model.response.Viewer
import com.f19.model.response.ViewerItemDomainEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class ViewedMeViewModel @Inject constructor(
    getViewedUsersUseCase: GetViewedUsersUseCase,
    getSearchedUsersUseCase: GetSearchedUsersUseCase,
) : ViewModel() {
    private val _selectedTab = MutableStateFlow(ViewedMeTab.VIEWED)
    val selectedTab = _selectedTab.asStateFlow()

    val paginatedViewedMe: Flow<PagingData<ViewerItemDomainEntity>> =
        getViewedUsersUseCase()
            .cachedIn(viewModelScope)

    val paginatedSearchedMe: Flow<PagingData<ViewerItemDomainEntity>> =
        getSearchedUsersUseCase()
            .cachedIn(viewModelScope)

    fun onSelectTab(tab: ViewedMeTab) {
        _selectedTab.update { tab }
    }

    fun setupTab(searchMe: Boolean) {
        _selectedTab.value = if (searchMe) ViewedMeTab.SEARCHED else ViewedMeTab.VIEWED
    }
}