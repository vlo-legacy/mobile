package com.f19.general_setting.list_block.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.f19.general_setting.block_manage.ui.event.BlockManageEvent
import com.f19.general_setting.list_block.ui.event.ListBlockEvent
import com.f19.general_setting.list_block.ui.state.ListBlockState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class ListBlockViewModel @Inject constructor() : ViewModel() {
    private val _state = MutableStateFlow(ListBlockState())
    val state = _state.asStateFlow()

    fun onEvent(event: ListBlockEvent) {
        when (event) {
            is ListBlockEvent.BlockByGroupClicked -> {
                _state.update { it.copy(successMessage = "Chuyển đến chặn theo nhóm số") }
            }
        }
    }
}