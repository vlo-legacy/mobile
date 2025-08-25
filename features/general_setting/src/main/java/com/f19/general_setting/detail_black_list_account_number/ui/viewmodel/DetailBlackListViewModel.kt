package com.f19.general_setting.detail_black_list_account_number.ui.viewmodel

import android.content.Context
import android.util.Log
import android.widget.Toast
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
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailBlackListViewModel @Inject constructor(
    private val deleteItemBlackListUseCase: DeleteItemBlackListUseCase,
    @ApplicationContext private val context: Context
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

            }

            is DetailBlackListEvent.OnDeleteClick -> {
                deleteAccount(event.id,event.navController)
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

    private fun deleteAccount(id: String,navController: androidx.navigation.NavController? = null) {
        viewModelScope.launch {
            try {
                _state.update {
                    it.copy(isLoading = true, error = null)
                }
                val result = deleteItemBlackListUseCase.execute(id)
                result.onSuccess {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isDeleted = true,
                            error = null
                        )
                    }
                    EventBlacklist.sendEvent(EventBlacklist.BlacklistEvent.RefreshBlackList)
                    navController?.navigateUp()
                    Toast.makeText(context, context.getString(com.f19.l10n.R.string.dbl_message_success), Toast.LENGTH_SHORT).show()
                }.onFailure { e ->
                    Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
            }
        }
    }
}