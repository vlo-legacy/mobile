package com.f19.general_setting.block_manage.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.foregroundStartService
import com.f19.common.constants.Destination
import com.f19.domain.di.ErrorMessages
import com.f19.domain.usecase.user.BlockSettingUseCase
import com.f19.domain.usecase.user.UpdateBlockSettingUseCase
import com.f19.general_setting.advanced_blocking.ui.state.Page
import com.f19.general_setting.block_manage.ui.event.BlockManageEvent
import com.f19.general_setting.block_manage.ui.state.BlockManageState
import com.f19.model.request.UpdateBlockSettingRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BlockManageViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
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
            is BlockManageEvent.UpdateSpamList -> {
                _state.update { it.copy(isLoading = true) }
                context.foregroundStartService("Start")
                _state.update { it.copy(isLoading = false, successMessage = "Bắt đầu cập nhật danh sách spam") }
            }
            is BlockManageEvent.BlockByGroupClicked -> {
                _state.update { it.copy(successMessage = "Chuyển đến chặn theo nhóm số") }
            }

            is BlockManageEvent.BlockByKeywordClicked -> {
                navController?.navigate(
                    Destination.AdvancedBlocking.withArgs(
                        Page.BLOCK_BY_KEY_WORD.value
                    )
                )
            }

            is BlockManageEvent.BlockByCountryClicked -> {
                navController?.navigate(
                    Destination.AdvancedBlocking.withArgs(
                        Page.BLOCK_BY_COUNTRY.value
                    )
                )
            }

            is BlockManageEvent.BlockBySerialClicked -> {
                navController?.navigate(
                    Destination.AdvancedBlocking.withArgs(
                        Page.BLOCK_BY_SERIAL.value
                    )
                )
            }

            is BlockManageEvent.ManageBlockListClicked -> {
                navController?.navigate(Destination.ListBlock.path)
            }

            is BlockManageEvent.BlockNonContactsClicked -> {
                updateBlockSettingWithSwitchChange(blockNonContacts = event.enabled)
            }

            is BlockManageEvent.BlockForeignNumbersClicked -> {
                updateBlockSettingWithSwitchChange(blockForeignNumbers = event.enabled)
            }

            is BlockManageEvent.BlockUnknownNumbersClicked -> {
                updateBlockSettingWithSwitchChange(blockUnknownNumbers = event.enabled)
            }

            is BlockManageEvent.ProtectionLevelChanged -> {
                updateBlockSettingWithProtectionLevel(event.protectionLevel)
            }
        }
    }

    fun clearMessage() {
        _state.update { it.copy(error = null, successMessage = null) }
    }

    fun getBlockSetting() {
        viewModelScope.launch {
            blockSettingUseCase.execute().onSuccess { response ->
                Log.d("BlockManageViewModel", "API Response: $response")
                if (response.success) {
                    context.baseConfig.blockStatusVlo = response.data?.protectionLevel
                    context.baseConfig.isBlockUnknownNumbersVlo =
                        response.data?.blockUnknownNumbers == true ||response.data?.blockNonContacts == true
                    context.baseConfig.isBlockForeignNumbersVlo =
                        response.data?.blockForeignNumbers == true
                    _state.update {
                        it.copy(
                            isLoading = false,
                            settingBlockResponse = response
                        )
                    }
                    Log.d(
                        "BlockManageViewModel",
                        "Updated state: ${state.value.settingBlockResponse?.data}"
                    )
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
        blockUnknownNumbers: Boolean? = null,
        protectionLevel: String? = null
    ) {
        val currentState = state.value.settingBlockResponse?.data
        val update = UpdateBlockSettingRequest(
            protectionLevel = protectionLevel ?: currentState?.protectionLevel,
            blockNonContacts = blockNonContacts ?: currentState?.blockNonContacts ?: false,
            blockForeignNumbers = blockForeignNumbers ?: currentState?.blockForeignNumbers ?: false,
            blockUnknownNumbers = blockUnknownNumbers ?: currentState?.blockUnknownNumbers ?: false
        )
        Log.d("BlockManageViewModel", "Updating block settings: $update")
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            updateBlockSettingUseCase.execute(update).onSuccess { response ->
                if (response.success) {
                    context.baseConfig.blockStatusVlo = response.data?.protectionLevel
                    context.baseConfig
                    context.baseConfig.isBlockUnknownNumbersVlo =
                        response.data?.blockUnknownNumbers == true ||response.data?.blockNonContacts == true
                    context.baseConfig.isBlockForeignNumbersVlo =
                        response.data?.blockForeignNumbers == true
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

    private fun updateBlockSettingWithProtectionLevel(protectionLevel: String) {
//        val (blockNonContacts, blockUnknownNumbers, blockForeignNumbers) = when (protectionLevel) {
//            "OFF" -> Triple(false, false, false)
//            "BASIC" -> Triple(true, false, false)
//            "MAXIMUM" -> Triple(true, true, true)
//            else -> Triple(false, false, false)
//        }

        updateBlockSetting(
            protectionLevel = protectionLevel,
        )
    }

    private fun updateBlockSettingWithSwitchChange(
        blockNonContacts: Boolean? = null,
        blockForeignNumbers: Boolean? = null,
        blockUnknownNumbers: Boolean? = null
    ) {
        val currentState = state.value.settingBlockResponse?.data
        val newBlockNonContacts = blockNonContacts ?: currentState?.blockNonContacts ?: false
        val newBlockUnknownNumbers =
            blockUnknownNumbers ?: currentState?.blockUnknownNumbers ?: false
        val newBlockForeignNumbers =
            blockForeignNumbers ?: currentState?.blockForeignNumbers ?: false


        updateBlockSetting(
            protectionLevel = currentState?.protectionLevel,
            blockNonContacts = newBlockNonContacts,
            blockUnknownNumbers = newBlockUnknownNumbers,
            blockForeignNumbers = newBlockForeignNumbers
        )
    }
}