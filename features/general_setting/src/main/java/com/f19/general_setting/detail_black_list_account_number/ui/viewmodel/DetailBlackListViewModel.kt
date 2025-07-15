package com.f19.general_setting.detail_black_list_account_number.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.f19.common.constants.Destination
import com.f19.designsystem.components.encode.encodeUrl
import com.f19.domain.usecase.user.DeleteItemBlackListUseCase
import com.f19.general_setting.black_list_account_number.ui.event.EventBlacklist
import com.f19.general_setting.detail_black_list_account_number.ui.event.DetailBlackListEvent
import com.f19.general_setting.detail_black_list_account_number.ui.state.DetailBlackListState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailBlackListViewModel @Inject constructor(
    private val deleteItemBlackListUseCase: DeleteItemBlackListUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(DetailBlackListState())
    val state: StateFlow<DetailBlackListState> = _state.asStateFlow()

    fun onEvent(event: DetailBlackListEvent) {
        when (event) {
            is DetailBlackListEvent.OnEditClick -> {
                event.navController.navigate(
                    Destination.EditBlackList.withArgs(
                        event.id,
                        event.bankCode,
                        event.accountName,
                        event.accountNumber,
                    )
                )
            }

            is DetailBlackListEvent.OnReportClick -> {
                _state.update {
                    it.copy(successMessage = "Chức năng đang xây dựng")
                }
            }

            is DetailBlackListEvent.OnDeleteClick -> {
                deleteAccount(event.id)
            }

            is DetailBlackListEvent.OnWebSearchClick -> {
            }

            is DetailBlackListEvent.OnShareClick -> {
            }

            is DetailBlackListEvent.OnBackClick -> {
                // Optional: handle back action
            }
        }
    }

    private fun deleteAccount(id: String) {
        viewModelScope.launch {
            try {
                _state.update {
                    it.copy(isLoading = true, error = null, successMessage = null)
                }
                val result = deleteItemBlackListUseCase.execute(id)
                result.onSuccess {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isDeleted = true,
                            successMessage = "Đã xóa tài khoản khỏi danh sách đen",
                            error = null
                        )
                    }
                    EventBlacklist.sendEvent(EventBlacklist.BlacklistEvent.RefreshBlackList)
                    Log.d("DetailBlackListViewModel", "Xóa tài khoản thành công: ID=$id")
                }.onFailure { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = e.message ?: "Lỗi không xác định khi xóa tài khoản",
                            successMessage = null
                        )
                    }
                    Log.e("DetailBlackListViewModel", "Lỗi khi xóa tài khoản ID=$id: ${e.message}")
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Lỗi không xác định khi xóa tài khoản",
                        successMessage = null
                    )
                }
                Log.e("DetailBlackListViewModel", "Lỗi khi gọi API xóa tài khoản: ${e.message}")
            }
        }
    }
}