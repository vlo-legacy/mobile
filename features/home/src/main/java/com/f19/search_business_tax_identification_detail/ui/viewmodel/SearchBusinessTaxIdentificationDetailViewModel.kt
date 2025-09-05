package com.f19.search_business_tax_identification_detail.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.model.Events
import com.f19.domain.usecase.search.impl.GetBusinessTaxByIdUseCase
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.search_business_tax_identification_detail.ui.state.SearchBusinessTaxIdentificationDetailState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

@HiltViewModel
class SearchBusinessTaxIdentificationDetailViewModel @Inject constructor(
    private val getBusinessTaxByIdUseCase: GetBusinessTaxByIdUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchBusinessTaxIdentificationDetailState())
    val state = _uiState.asStateFlow()

    fun init(taxBusinessInfoId: String?) {
        taxBusinessInfoId?.let { id ->
            getBusinessTaxById(id)
        }
    }

    private fun getBusinessTaxById(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            getBusinessTaxByIdUseCase(id)
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            taxInfo = response,
                            errorMessage = null
                        )
                    }
                    EventBus.getDefault().post(Events.RefreshSearchBusinessTaxHistory)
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