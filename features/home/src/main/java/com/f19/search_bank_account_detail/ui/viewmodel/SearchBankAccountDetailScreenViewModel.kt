package com.f19.search_bank_account_detail.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.contact.GetMyPhoneReportUseCase
import com.f19.domain.usecase.contact.GetPhoneReportsUseCase
import com.f19.report_phone_log.ui.state.ReportPhoneLogScreenState
import com.f19.report_phone_log.ui.state.Seg
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SearchBankAccountDetailScreenViewModel @Inject constructor(

) : ViewModel() {

}