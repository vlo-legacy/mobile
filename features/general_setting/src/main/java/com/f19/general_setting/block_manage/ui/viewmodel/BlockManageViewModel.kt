package com.f19.general_setting.block_manage.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.common.constants.Destination
import com.f19.domain.di.ErrorMessages
import com.f19.domain.usecase.user.BlockSettingUseCase
import com.f19.domain.usecase.user.UpdateBlockSettingUseCase
import com.f19.general_setting.block_manage.ui.event.BlockManageEvent
import com.f19.general_setting.block_manage.ui.state.BlockManageState
import com.f19.model.request.UpdateBlockSettingRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BlockManageViewModel @Inject constructor(
    private val blockSettingUseCase: BlockSettingUseCase,
    private val updateBlockSettingUseCase: UpdateBlockSettingUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(BlockManageState())
    val state = _state.asStateFlow()

    init {
        getBlockSetting()
    }

    fun onEvent(event: BlockManageEvent, navController: androidx.navigation.NavController? = null) {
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
            is BlockManageEvent.BlockNonContactsClicked -> {
                updateBlockSetting(blockNonContacts = event.enabled)
            }
            is BlockManageEvent.BlockForeignNumbersClicked -> {
                updateBlockSetting(blockForeignNumbers = event.enabled)
            }
            is BlockManageEvent.BlockUnknownNumbersClicked -> {
                updateBlockSetting(blockUnknownNumbers = event.enabled)
            }
        }
    }

    fun getBlockSetting() {
        viewModelScope.launch {
            blockSettingUseCase.execute().onSuccess { response ->
                Log.d("BlockManageViewModel", "API Response: $response")
                if (response.success) {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            settingBlockResponse = response
                        )
                    }
                    Log.d("BlockManageViewModel", "Updated state: ${state.value.settingBlockResponse?.data}")
                } else {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = ErrorMessages.UNKNOWN_ERROR
                        )
                    }
                }
            }.onFailure { err ->
                Log.e("BlockManageViewModel", "API Error: $err")
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = ErrorMessages.UNKNOWN_ERROR
                    )
                }
            }
        }
    }

    private fun updateBlockSetting(
        blockNonContacts: Boolean? = null,
        blockForeignNumbers: Boolean? = null,
        blockUnknownNumbers: Boolean? = null
    ) {
        val currentState = state.value.settingBlockResponse?.data
        val update = UpdateBlockSettingRequest(
            blockNonContacts = blockNonContacts ?: currentState?.blockNonContacts ?: false,
            blockForeignNumbers = blockForeignNumbers ?: currentState?.blockForeignNumbers ?: false,
            blockUnknownNumbers = blockUnknownNumbers ?: currentState?.blockUnknownNumbers ?: false
        )
        Log.d("BlockManageViewModel", "Updating block settings: $update")
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            updateBlockSettingUseCase.execute(update).onSuccess { response ->
                if (response.code == 200) {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            settingBlockResponse = response,
                            successMessage = "Cập nhật cài đặt chặn thành công"
                        )
                    }
                    Log.d("BlockManageViewModel", "Update success: ${response.data}")
                } else {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = ErrorMessages.UNKNOWN_ERROR
                        )
                    }
                }
            }.onFailure { err ->
                Log.e("BlockManageViewModel", "Update error: $err")
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = ErrorMessages.UNKNOWN_ERROR
                    )
                }
            }
        }
    }
}