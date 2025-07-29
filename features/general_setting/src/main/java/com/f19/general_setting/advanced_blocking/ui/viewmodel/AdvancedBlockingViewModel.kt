package com.f19.general_setting.advanced_blocking.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.formatPhoneNumber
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
import com.f19.call.extensions.blockBySerialDB
import com.f19.call.extensions.blockByCountryDB
import com.f19.common.utils.HashUtils
import com.f19.local.security.KeyStoreCrypto
import com.f19.local.model.BlockBySerialEntity
import com.f19.local.model.BlockByCountryEntity
import com.f19.model.request.CreateBlockedContactRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID


@HiltViewModel
class AdvancedBlockingViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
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
                            
                            // Lưu vào database khi API call thành công
                            try {
                                val blockBySerialEntity = BlockBySerialEntity(
                                    id = UUID.randomUUID().toString(),
                                    blockValue = currentState.blockValue,
                                    serialType = serialType.name
                                )
                                context.blockBySerialDB.insert(blockBySerialEntity)
                                android.util.Log.d("AdvancedBlockingVM", "Saved blockBySerial to database: ${blockBySerialEntity.blockValue}")
                            } catch (e: Exception) {
                                android.util.Log.e("AdvancedBlockingVM", "Failed to save blockBySerial to database", e)
                            }
                            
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
                        
                        // Lưu vào database khi API call thành công
                        try {
                            // Bỏ dấu + ở đầu phoneCode nếu có
                            val phoneCode = currentState.selectedCountry!!.phoneCode.removePrefix("+")
                            
                            val blockByCountryEntity = BlockByCountryEntity(
                                id = UUID.randomUUID().toString(),
                                phoneCode = phoneCode,
                                countryName = currentState.selectedCountry!!.name,
                                countryCode = currentState.selectedCountry!!.code
                            )
                            context.blockByCountryDB.insert(blockByCountryEntity)
                            android.util.Log.d("AdvancedBlockingVM", "Saved blockByCountry to database: phoneCode=$phoneCode, country=${currentState.selectedCountry!!.name}")
                        } catch (e: Exception) {
                            android.util.Log.e("AdvancedBlockingVM", "Failed to save blockByCountry to database", e)
                        }
                        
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

                // Sử dụng tiện ích format số điện thoại
                val phoneNumber = _uiState.value.blockValue.formatPhoneNumber("+84")

                // Kiểm tra xem số điện thoại đã tồn tại chưa (so sánh với phone đã hash)
                val hashedPhoneNumber = hashPhoneNumber(phoneNumber)
                val isAlreadyBlocked = getBlockedContactsUseCase.getBlockedContacts().getOrNull()?.any {
                    it.phone == hashedPhoneNumber
                } ?: false

                if (isAlreadyBlocked) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = "Số điện thoại này đã có trong danh sách chặn"
                        )
                    }
                    return@launch
                }

                val request = CreateBlockedContactRequest(
                    name = "",
                    phone = phoneNumber,
                    address = "",
                    company = "",
                    birthday = "",
                    email = "",
                    note = ""
                )

                getBlockedContactsUseCase.createBlockedContact(request)
                    .onSuccess { response ->
                        // Refresh danh sách blocked contacts
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                success = "Đã thêm số điện thoại vào danh sách chặn thành công",
                                error = null
                            )
                        }
                    }
                    .onFailure { exception ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = exception.message ?: "Lỗi khi thêm số vào danh sách chặn",
                                success = null
                            )
                        }
                    }
            }
        } else {
            _uiState.update { it.copy(error = "Vui lòng nhập số điện thoại cần chặn") }
        }
    }

    private fun hashPhoneNumber(phoneNumber: String): String {
        return try {
            // Bỏ dấu + ở đầu nếu có
            val cleanPhone = if (phoneNumber.startsWith("+")) {
                phoneNumber.substring(1)
            } else {
                phoneNumber
            }

            // Hash với key từ keystore
            val hashKey = KeyStoreCrypto.unwrapHashKey(context)
            HashUtils.generateXXHash64(cleanPhone, hashKey) ?: cleanPhone
        } catch (e: Exception) {
            Log.e("PhoneScreenViewModel", "Failed to hash phone number: $phoneNumber", e)
            // Fallback về phone gốc nếu hash thất bại
            phoneNumber
        }
    }
}