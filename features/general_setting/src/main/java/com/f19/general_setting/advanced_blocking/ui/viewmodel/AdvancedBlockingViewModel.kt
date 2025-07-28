package com.f19.general_setting.advanced_blocking.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.call.BlockBySerialPhoneNumberUseCase
import com.f19.domain.usecase.call.BlockCountriesUseCase
import com.f19.domain.usecase.contact.GetBlockedContactsUseCase
import com.f19.domain.usecase.user.GetCountryUseCase
import com.f19.general_setting.advanced_blocking.ui.state.AdvancedBlockingState
import com.f19.model.SerialType
import com.f19.model.response.Country
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.f19.call.extensions.toStandardPhoneNumber


@HiltViewModel
class AdvancedBlockingViewModel @Inject constructor(
    private val blockBySerialPhoneNumberUseCase: BlockBySerialPhoneNumberUseCase,
    private val getBlockedContactsUseCase :GetBlockedContactsUseCase,
    private val getCountryUseCase: GetCountryUseCase,
    private val blockCountriesUseCase: BlockCountriesUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(AdvancedBlockingState())
    val state = _uiState.asStateFlow()
    
    // Mapping từ dropdown text sang SerialType
    private val matchTypeMapping = mapOf(
        "Bắt đầu với" to SerialType.STARTS_WITH,
        "Kết thúc với" to SerialType.ENDS_WITH,
        "Chứa kí tự" to SerialType.CONTAINS
    )
    
    fun updateBlockValue(value: String) {
        _uiState.update { it.copy(blockValue = value) }
    }
    
    fun updateSelectedMatchType(matchType: String) {
        _uiState.update { it.copy(selectedMatchType = matchType) }
    }
    
    fun updateSelectedCountry(country: Country) {
        _uiState.update { it.copy(selectedCountry = country) }
    }
    
    fun loadCountries() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            getCountryUseCase.execute()
                .onSuccess { response ->
                    val countries = response.data?.content ?: emptyList()
                    _uiState.update { 
                        it.copy(
                            countries = countries,
                            isLoading = false
                        ) 
                    }
                }
                .onFailure { exception ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Có lỗi xảy ra khi tải danh sách quốc gia"
                        ) 
                    }
                }
        }
    }
    
    fun executeBlockBySerial() {
        val currentState = _uiState.value
        
        // Kiểm tra điều kiện: blockValue không null và đã chọn matchType
        if (currentState.blockValue.isNotEmpty() && currentState.selectedMatchType.isNotEmpty()) {
            val serialType = matchTypeMapping[currentState.selectedMatchType]
            
            if (serialType != null) {
                viewModelScope.launch {
                    _uiState.update { it.copy(isLoading = true, error = null, success = null) }
                    
                    // Log để debug
                    android.util.Log.d("AdvancedBlockingVM", "Calling API with: serialType=$serialType, keyword=${currentState.blockValue}")
                    
                    blockBySerialPhoneNumberUseCase.execute(serialType, currentState.blockValue)
                        .onSuccess { response ->
                            android.util.Log.d("AdvancedBlockingVM", "API call successful: $response")
                            _uiState.update { 
                                it.copy(
                                    isLoading = false,
                                    success = "Chặn thành công ${response.data} số điện thoại"
                                ) 
                            }
                        }
                        .onFailure { exception ->
                            android.util.Log.e("AdvancedBlockingVM", "API call failed", exception)
                            _uiState.update { 
                                it.copy(
                                    isLoading = false,
                                    error = exception.message ?: "Có lỗi xảy ra"
                                ) 
                            }
                        }
                }
            } else {
                _uiState.update { it.copy(error = "Loại khớp không hợp lệ") }
            }
        } else {
            _uiState.update { it.copy(error = "Vui lòng nhập từ khóa và chọn loại khớp") }
        }
    }
    
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
    
    fun clearSuccess() {
        _uiState.update { it.copy(success = null) }
    }
    
    fun executeBlockByCountry() {
        val currentState = _uiState.value
        
        // Kiểm tra điều kiện: đã chọn country
        if (currentState.selectedCountry != null) {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true, error = null, success = null) }
                
                // Log để debug
                android.util.Log.d("AdvancedBlockingVM", "Calling blockCountries API with: countryCode=${currentState.selectedCountry!!.code}")
                
                blockCountriesUseCase.execute(currentState.selectedCountry!!.code)
                    .onSuccess { response ->
                        android.util.Log.d("AdvancedBlockingVM", "BlockCountries API call successful: $response")
                        _uiState.update { 
                            it.copy(
                                isLoading = false,
                                success = "Chặn thành công quốc gia ${currentState.selectedCountry!!.name}"
                            ) 
                        }
                    }
                    .onFailure { exception ->
                        android.util.Log.e("AdvancedBlockingVM", "BlockCountries API call failed", exception)
                        _uiState.update { 
                            it.copy(
                                isLoading = false,
                                error = exception.message ?: "Có lỗi xảy ra"
                            ) 
                        }
                    }
            }
        } else {
            _uiState.update { it.copy(error = "Vui lòng chọn một quốc gia") }
        }
    }
    
    fun executeBlockByKeyword() {
        val currentState = _uiState.value
        
        // Kiểm tra điều kiện: blockValue không null
        if (currentState.blockValue.isNotEmpty()) {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true, error = null, success = null) }
                
                // Log để debug
                android.util.Log.d("AdvancedBlockingVM", "Calling createBlockedContact API with: phone=${currentState.blockValue}")
                
                val request = com.f19.model.request.CreateBlockedContactRequest(
                    name = null,
                    phone = "+${currentState.blockValue.toStandardPhoneNumber()}",
                    address = null,
                    company = null,
                    birthday = null,
                    email = null,
                    note = "Blocked by keyword"
                )
                
                getBlockedContactsUseCase.createBlockedContact(request)
                    .onSuccess { response ->
                        android.util.Log.d("AdvancedBlockingVM", "CreateBlockedContact API call successful: $response")
                        _uiState.update { 
                            it.copy(
                                isLoading = false,
                                success = "Chặn thành công số điện thoại ${currentState.blockValue}",
                                blockValue = "" // Clear input after success
                            ) 
                        }
                    }
                    .onFailure { exception ->
                        android.util.Log.e("AdvancedBlockingVM", "CreateBlockedContact API call failed", exception)
                        _uiState.update { 
                            it.copy(
                                isLoading = false,
                                error = exception.message ?: "Có lỗi xảy ra"
                            ) 
                        }
                    }
            }
        } else {
            _uiState.update { it.copy(error = "Vui lòng nhập số điện thoại cần chặn") }
        }
    }
}