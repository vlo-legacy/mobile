package com.f19.general_setting.detail_black_list_account_number.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.di.ErrorMessages
import com.f19.domain.usecase.user.AddItemListBankUseCase
import com.f19.domain.usecase.user.GetListBankUseCase
import com.f19.general_setting.add_black_list_account_number.ui.event.AddBlackListEvent
import com.f19.general_setting.add_black_list_account_number.ui.state.AddBlackListState
import com.f19.general_setting.black_list_account_number.ui.event.EventBlacklist
import com.f19.model.response.AddItemListBankParam
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailBlackListViewModel @Inject constructor(
    private val getListBankUseCase: GetListBankUseCase,
    private val addItemListBankUseCase: AddItemListBankUseCase,
) : ViewModel() {

}