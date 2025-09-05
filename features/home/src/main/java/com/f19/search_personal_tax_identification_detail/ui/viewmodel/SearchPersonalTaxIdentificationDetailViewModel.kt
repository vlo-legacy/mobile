package com.f19.search_personal_tax_identification_detail.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.model.Events
import com.f19.domain.usecase.search.impl.GetPersonalTaxByIdUseCase
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.search_personal_tax_identification_detail.ui.state.SearchPersonalTaxIdentificationDetailState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

@HiltViewModel
class SearchPersonalTaxIdentificationDetailViewModel @Inject constructor(
    private val getPersonalTaxByIdUseCase: GetPersonalTaxByIdUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchPersonalTaxIdentificationDetailState())
    val state = _uiState.asStateFlow()

    fun init(taxPersonalInfoId: String?) {
        taxPersonalInfoId?.let { id ->
            getPersonalTaxById(id)
        }
    }

    private fun getPersonalTaxById(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            getPersonalTaxByIdUseCase(id)
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            taxInfo = response,
                            errorMessage = null
                        )
                    }
                    EventBus.getDefault().post(Events.RefreshSearchPersonalTaxHistory)
                }
                .onError { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            taxInfo = null,
                            errorMessage = error.message ?: "Đã xảy ra lỗi"
                        )
                    }
                }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}