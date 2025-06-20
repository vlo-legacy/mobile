package com.f19.general_setting.block_manage.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.common.constants.Destination
import com.f19.general_setting.block_manage.ui.event.BlockManageEvent
import com.f19.general_setting.block_manage.ui.state.BlockManageState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BlockManageViewModel @Inject constructor() : ViewModel() {
    private val _state = MutableStateFlow(BlockManageState())
    val state = _state.asStateFlow()

    fun onEvent(event: BlockManageEvent,navController: androidx.navigation.NavController? = null) {
        when (event) {
            is BlockManageEvent.BlockByGroupClicked -> {
                _state.update { it.copy(successMessage = "Chuyển đến chặn theo nhóm số") }
            }
            is BlockManageEvent.BlockByKeywordClicked -> {
                _state.update { it.copy(successMessage = "Chuyển đến chặn theo từ khóa") }
            }
            is BlockManageEvent.BlockByCountryClicked -> {
                _state.update { it.copy(successMessage = "Chuyển đến chặn theo mã quốc gia") }
            }
            is BlockManageEvent.BlockBySerialClicked -> {
                _state.update { it.copy(successMessage = "Chuyển đến chặn theo seri số") }
            }
            is BlockManageEvent.ManageBlockListClicked -> {
                navController?.navigate(Destination.ListBlock.path)
            }
        }
    }
}