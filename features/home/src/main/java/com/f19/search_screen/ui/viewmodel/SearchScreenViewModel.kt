package com.f19.search_screen.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.f19.search_screen.ui.event.SearchScreenEvent
import com.f19.search_screen.ui.state.SearchScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class SearchScreenViewModel @Inject constructor(
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchScreenState())
    val state = _uiState.asStateFlow()

    fun onEvent(event: SearchScreenEvent) {
        when (event) {
            is SearchScreenEvent.NavigateToSearch -> {

            }
            is SearchScreenEvent.NavigateBack -> {

            }
        }
    }

}