package com.f19.block_phone_vlo.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.block_phone_vlo.ui.event.BlockPhoneVloEvent
import com.f19.block_phone_vlo.ui.state.BlockPhoneVloState
import com.f19.block_phone_vlo.ui.state.CountryData
import com.f19.call.extensions.formatPhoneNumber
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.call.model.Events
import com.f19.common.utils.HashUtils
import com.f19.domain.usecase.contact.GetBlockedContactsUseCase
import com.f19.domain.usecase.user.GetCountryUseCase
import com.f19.local.security.KeyStoreCrypto
import com.f19.model.request.CreateBlockContactRequest
import com.f19.model.request.CreateContactRequest
import com.f19.model.response.BlockedContact
import com.f19.model.response.BlockedContactToDB
import com.f19.model.response.GetBlockedContactsResponse
import com.f19.model.response.GetCountryResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject
import kotlin.collections.emptyList

@HiltViewModel
class BlockPhoneVloViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getCountryUseCase: GetCountryUseCase,
    private val getBlockedContactsUseCase: GetBlockedContactsUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(BlockPhoneVloState())
    val state = _uiState.asStateFlow()

    init {
        fetchCountries()
        setupBlockedContactsObserver()
        getBlockedPhone()
    }

    /**
     * Thiết lập observer để lắng nghe thay đổi từ database
     * UI sẽ tự động cập nhật khi database thay đổi
     */
    private fun setupBlockedContactsObserver() {
        viewModelScope.launch {
            try {
                // Lấy Flow từ database để lắng nghe thay đổi
                getBlockedContactsUseCase.getBlockedContactsFlow().collectLatest { contacts ->
                    Log.d("setupBlockedContactsObserver", "Database changed: ${contacts?.size ?: 0} contacts")
                    _uiState.update { 
                        it.copy(
                            blockContactsVlo = contacts ?: emptyList(),
                            isLoading = false
                        ) 
                    }
                }
            } catch (e: Exception) {
                Log.e("setupBlockedContactsObserver", "Error observing blocked contacts", e)
            }
        }
    }

    fun getBlockedPhone(){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                // Kiểm tra xem có dữ liệu trong local DB không
                val localContacts = getBlockedContactsUseCase.getBlockedContacts().getOrNull() ?: emptyList()
                
                if (localContacts.isEmpty()) {
                    // Lần đầu: Gọi API và lưu vào DB
                    Log.d("fetchBlockedContactsVlo", "First time - calling API and saving to DB")
                    loadBlockedContactsFromAPIAndSaveToDB()
                } else {
                    // Những lần sau: Dữ liệu sẽ được cập nhật tự động qua Flow observer
                    Log.d("fetchBlockedContactsVlo", "Subsequent time - data will be updated via Flow observer")
                    _uiState.update { it.copy(isLoading = false) }
                }
            } catch (e: Exception) {
                Log.e("fetchBlockedContactsVlo", "Error in getBlockedPhone", e)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private suspend fun loadBlockedContactsFromAPIAndSaveToDB() {
        try {
            getBlockedContactsUseCase.execute().onSuccess { response: GetBlockedContactsResponse ->
                Log.d("fetchBlockedContactsVlo", "API call successful: ${response.data.content.size} contacts")
                // Dữ liệu sẽ được cập nhật tự động qua Flow observer sau khi lưu vào DB
                _uiState.update { it.copy(isLoading = false) }
            }.onFailure { ex ->
                Log.e("fetchBlockedContactsVlo", "Failed to fetch blocked contacts from API", ex)
                _uiState.update { it.copy(isLoading = false) }
            }
        } catch (e: Exception) {
            Log.e("fetchBlockedContactsVlo", "Exception in loadBlockedContactsFromAPIAndSaveToDB", e)
            _uiState.update { it.copy(isLoading = false) }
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

    fun onEvent(event: BlockPhoneVloEvent) {
        when (event) {
            is BlockPhoneVloEvent.PhoneNumberChanged -> {
                _uiState.update { it.copy(phoneNumber = event.number) }
            }
            
            is BlockPhoneVloEvent.ContactNameChanged -> {
                _uiState.update { it.copy(contactName = event.name) }
            }
            
            is BlockPhoneVloEvent.CountrySelected -> {
                _uiState.update { it.copy(selectedCountryData = event.country) }
            }
            
            is BlockPhoneVloEvent.CountrySearchQueryChanged -> {
                val query = event.query.trim()
                val filtered = if (query.isEmpty()) {
                    state.value.allCountries
                } else {
                    state.value.allCountries.filter {
                        it.name.contains(query, ignoreCase = true) || 
                        it.code.contains(query, ignoreCase = true)
                    }
                }
                
                val suggested = filtered.take(3)
                
                _uiState.update { 
                    it.copy(
                        countrySearchQuery = event.query,
                        filteredCountries = filtered,
                        suggestedCountries = suggested
                    ) 
                }
            }
            
            is BlockPhoneVloEvent.UpdateBlockContactsVlo -> {
                _uiState.update { it.copy(blockContactsVlo = event.contacts) }
            }
            
            is BlockPhoneVloEvent.UnblockContact -> {
                // Gọi API để xóa số khỏi danh sách chặn
                removeBlockedContact(event.phone)
            }
            
            is BlockPhoneVloEvent.BlockPhoneClicked -> {
                // Gọi API để thêm số vào danh sách chặn
                addBlockedContact()
            }
            
            is BlockPhoneVloEvent.FetchCountries -> {
                fetchCountries()
            }
        }
    }

    private fun fetchCountries() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            getCountryUseCase.execute()
                .onSuccess { response: GetCountryResponse ->
                    val countries = response.data?.content?.map { country ->
                        CountryData(
                            imageUrl = country.imageUrl,
                            name = country.name,
                            code = country.phoneCode
                        )
                    } ?: emptyList()
                    
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            allCountries = countries,
                            filteredCountries = countries,
                            suggestedCountries = countries.take(3),
                            selectedCountryData = countries.firstOrNull { it.code == "+84" } 
                                ?: CountryData(
                                    imageUrl = "https://flagcdn.com/vn.svg",
                                    name = "Việt Nam",
                                    code = "+84"
                                )
                        )
                    }
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Lỗi không xác định"
                        )
                    }
                }
        }
    }

    private fun addBlockedContact() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            // Sử dụng tiện ích format số điện thoại
            val phoneNumber = _uiState.value.phoneNumber.formatPhoneNumber(_uiState.value.selectedCountryData.code)
            
            // Kiểm tra xem số điện thoại đã tồn tại chưa (so sánh với phone gốc)
            val isAlreadyBlocked = getBlockedContactsUseCase.getBlockedContacts().getOrNull()?.any { 
                it.primaryPhone == phoneNumber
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
            
            val request = CreateBlockContactRequest(
                primaryPhone = phoneNumber.toStandardPhoneNumber(),
                fileAs = if(_uiState.value.contactName.isEmpty()) phoneNumber else _uiState.value.contactName,
            )
            
            // Gọi API để thêm số vào danh sách chặn
            getBlockedContactsUseCase.createBlockedContact(request)
                .onSuccess { response ->
                    // UI sẽ tự động cập nhật qua Flow observer
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            success = "Đã thêm số điện thoại vào danh sách chặn thành công",
                            error = null
                        ) 
                    }
                    // Gửi event để thông báo cho PhoneScreen refresh danh sách
                    EventBus.getDefault().post(Events.RefreshBlockedContacts)
                    Log.d("BlockPhoneVloViewModel", "Posted RefreshBlockedContacts event after adding blocked contact")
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
    }

    private fun removeBlockedContact(phone: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            // Gọi API để xóa số khỏi danh sách chặn
            getBlockedContactsUseCase.removeBlockedContact(phone)
                .onSuccess { response ->
                    // UI sẽ tự động cập nhật qua Flow observer
                    _uiState.update { it.copy(isLoading = false, success = response.message) }
                    // Gửi event để thông báo cho PhoneScreen refresh danh sách
                    EventBus.getDefault().post(Events.RefreshBlockedContacts)
                    Log.d("BlockPhoneVloViewModel", "Posted RefreshBlockedContacts event after removing blocked contact")
                }
                .onFailure { exception ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Lỗi khi xóa số khỏi danh sách chặn"
                        ) 
                    }
                }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(error = null, success = null) }
    }
}