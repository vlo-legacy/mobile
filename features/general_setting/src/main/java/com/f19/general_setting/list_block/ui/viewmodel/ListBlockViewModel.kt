package com.f19.general_setting.list_block.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.model.Events
import com.f19.domain.usecase.call.DeleteBlockBySerialPhoneNumberUseCase
import com.f19.domain.usecase.call.DeleteBlockCountriesUseCase
import com.f19.domain.usecase.contact.GetBlockedContactsUseCase
import com.f19.general_setting.list_block.ui.event.ListBlockEvent
import com.f19.general_setting.list_block.ui.state.ListBlockState
import com.f19.local.model.BlockByCountryEntity
import com.f19.local.model.BlockBySerialEntity
import com.f19.local.model.ContactVloBlockEntity
import com.f19.local.repository.BlockByCountryLocalRepository
import com.f19.local.repository.BlockBySerialLocalRepository
import com.f19.local.repository.ContactVloBlockRepository
import com.f19.model.response.BlockedContactToDB
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import org.greenrobot.eventbus.EventBus
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ListBlockViewModel @Inject constructor(
    private val contactVloBlockRepository: ContactVloBlockRepository,
    private val blockBySerialRepository: BlockBySerialLocalRepository,
    private val blockByCountryRepository: BlockByCountryLocalRepository,
    private val getBlockedContactsUseCase :GetBlockedContactsUseCase,
    private val deleteBlockCountriesUseCase: DeleteBlockCountriesUseCase,
    private val deleteBlockBySerialPhoneNumberUseCase: DeleteBlockBySerialPhoneNumberUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(ListBlockState())
    val state = _state.asStateFlow()

    init {
        loadAllData()
    }

    fun onEvent(event: ListBlockEvent) {
        when (event) {
            is ListBlockEvent.BlockByGroupClicked -> {
                _state.update { it.copy(successMessage = "Chuyển đến chặn theo nhóm số") }
            }
            
            is ListBlockEvent.LoadAllData -> {
                loadAllData()
            }
            
            is ListBlockEvent.LoadBlockedContacts -> {
                loadBlockedContacts()
            }
            
            is ListBlockEvent.LoadBlockedSerials -> {
                loadBlockedSerials()
            }
            
            is ListBlockEvent.LoadBlockedCountries -> {
                loadBlockedCountries()
            }
            
            is ListBlockEvent.TabChanged -> {
                _state.update { it.copy(selectedTab = event.tab) }
            }
            
            is ListBlockEvent.DeleteBlockedContact -> {
                deleteBlockedContact(event.contact)
            }
            
            is ListBlockEvent.DeleteBlockedSerial -> {
                deleteBlockedSerial(event.serial)
            }
            
            is ListBlockEvent.DeleteBlockedCountry -> {
                deleteBlockedCountry(event.country)
            }

            is ListBlockEvent.SelectBlockedContact -> {
                _state.update { it.copy(selectBlockedContact = event.contact) }
            }

            is ListBlockEvent.SelectBlockedCountry -> {
                _state.update { it.copy(selectBlockedCountry = event.country) }
            }

            is ListBlockEvent.SelectBlockedSerial -> {
                _state.update { it.copy(selectBlockedSerial = event.serial) }
            }
        }
    }

    fun clearMessage() {
        _state.update { it.copy(error = null, success = null) }
    }

    fun unblockPhone() {
        val currentState = _state.value
        
        when {
            currentState.selectBlockedContact != null -> {
                deleteBlockedContact(currentState.selectBlockedContact)
            }
            currentState.selectBlockedSerial != null -> {
                deleteBlockedSerial(currentState.selectBlockedSerial)
            }
            currentState.selectBlockedCountry != null -> {
                deleteBlockedCountry(currentState.selectBlockedCountry)
            }
        }
    }

    private fun clearSelectedStates() {
        _state.update { 
            it.copy(
                selectBlockedContact = null,
                selectBlockedSerial = null,
                selectBlockedCountry = null
            )
        }
    }

    private fun loadAllData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                loadBlockedContacts()
                loadBlockedSerials()
                loadBlockedCountries()
                _state.update { it.copy(isLoading = false) }
            } catch (e: Exception) {
                _state.update { 
                    it.copy(
                        isLoading = false,
                        error = "Lỗi khi tải dữ liệu: ${e.message}"
                    )
                }
            }
        }
    }

    private fun loadBlockedContacts() {
        viewModelScope.launch {
            try {
                contactVloBlockRepository.getAllContacts().collect { contacts ->
                    val contactList = contacts ?: emptyList()
                    _state.update { it.copy(blockedContacts = contactList) }
                }
            } catch (e: Exception) {
                _state.update { 
                    it.copy(error = "Lỗi khi tải danh sách số bị chặn: ${e.message}")
                }
            }
        }
    }

    private fun loadBlockedSerials() {
        viewModelScope.launch {
            try {
                blockBySerialRepository.getAllSerials().collect { serials ->
                    val serialList = serials ?: emptyList()
                    _state.update { it.copy(blockedSerials = serialList) }
                }
            } catch (e: Exception) {
                _state.update { 
                    it.copy(error = "Lỗi khi tải danh sách seri bị chặn: ${e.message}")
                }
            }
        }
    }

    private fun loadBlockedCountries() {
        viewModelScope.launch {
            try {
                blockByCountryRepository.getAllCountries().collect { countries ->
                    val countryList = countries ?: emptyList()
                    _state.update { it.copy(blockedCountries = countryList) }
                }
            } catch (e: Exception) {
                _state.update { 
                    it.copy(error = "Lỗi khi tải danh sách quốc gia bị chặn: ${e.message}")
                }
            }
        }
    }


    private fun deleteBlockedContact(contact: BlockedContactToDB) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            // Gọi API để xóa số khỏi danh sách chặn
            getBlockedContactsUseCase.removeBlockedContact(contact.primaryPhone.toString())
                .onSuccess { response ->
                    // UI sẽ tự động cập nhật qua Flow observer
                    _state.update { it.copy(isLoading = false, success = response.message) }
                    // Gửi event để thông báo cho PhoneScreen refresh danh sách
                    EventBus.getDefault().post(Events.RefreshBlockedContacts)
                    Log.d("BlockPhoneVloViewModel", "Posted RefreshBlockedContacts event after removing blocked contact")
                    // Clear selected states sau khi xóa thành công
                    clearSelectedStates()
                }
                .onFailure { exception ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Lỗi khi xóa số khỏi danh sách chặn"
                        )
                    }
                }
        }
    }

    private fun deleteBlockedSerial(serial: BlockBySerialEntity) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                // Gọi API để xóa trên server trước
                deleteBlockBySerialPhoneNumberUseCase.execute(serial.id)
                    .onSuccess { response ->
                        // Nếu API thành công, xóa khỏi local database
                        blockBySerialRepository.deleteSerial(serial)
                        _state.update { 
                            it.copy(
                                isLoading = false,
                                successMessage = "Đã xóa seri ${serial.blockValue} khỏi danh sách chặn"
                            )
                        }
                        // Reload data
                        loadBlockedSerials()
                        // Clear selected states sau khi xóa thành công
                        clearSelectedStates()
                    }
                    .onFailure { exception ->
                        _state.update { 
                            it.copy(
                                isLoading = false,
                                error = "Lỗi khi xóa seri: ${exception.message}"
                            )
                        }
                    }
            } catch (e: Exception) {
                _state.update { 
                    it.copy(
                        isLoading = false,
                        error = "Lỗi khi xóa seri: ${e.message}"
                    )
                }
            }
        }
    }

    private fun deleteBlockedCountry(country: BlockByCountryEntity) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                // Gọi API để xóa trên server trước
                deleteBlockCountriesUseCase.execute(country.countryCode)
                    .onSuccess { response ->
                        // Nếu API thành công, xóa khỏi local database
                        blockByCountryRepository.deleteCountry(country)
                        _state.update { 
                            it.copy(
                                isLoading = false,
                                successMessage = "Đã xóa quốc gia ${country.countryName} khỏi danh sách chặn"
                            )
                        }
                        // Reload data
                        loadBlockedCountries()
                        // Clear selected states sau khi xóa thành công
                        clearSelectedStates()
                    }
                    .onFailure { exception ->
                        _state.update { 
                            it.copy(
                                isLoading = false,
                                error = "Lỗi khi xóa quốc gia: ${exception.message}"
                            )
                        }
                    }
            } catch (e: Exception) {
                _state.update { 
                    it.copy(
                        isLoading = false,
                        error = "Lỗi khi xóa quốc gia: ${e.message}"
                    )
                }
            }
        }
    }
}