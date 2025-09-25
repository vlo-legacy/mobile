package com.f19.general_setting.list_block.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.helpers.BlockedContactManager
import com.f19.call.model.Events
import com.f19.domain.usecase.call.impl.DeleteBlockBySerialPhoneNumberUseCase
import com.f19.domain.usecase.call.impl.DeleteBlockCountriesUseCase
import com.f19.domain.usecase.call.impl.GetBlockedCountriesUseCase
import com.f19.domain.usecase.call.impl.GetBlockedSerialPhoneNumbersUseCase
import com.f19.domain.usecase.contact.impl.GetBlockedContactsUseCase
import com.f19.general_setting.list_block.ui.event.ListBlockEvent
import com.f19.general_setting.list_block.ui.state.ListBlockState
import com.f19.local.model.BlockByCountryEntity
import com.f19.local.model.BlockBySerialEntity
import com.f19.local.repository.BlockByCountryLocalRepository
import com.f19.local.repository.BlockBySerialLocalRepository
import com.f19.local.repository.ContactVloBlockRepository
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.response.BlockedContactToDB
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

@HiltViewModel
class ListBlockViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val contactVloBlockRepository: ContactVloBlockRepository,
    private val blockBySerialRepository: BlockBySerialLocalRepository,
    private val blockByCountryRepository: BlockByCountryLocalRepository,
    private val getBlockedContactsUseCase: GetBlockedContactsUseCase,
    private val deleteBlockCountriesUseCase: DeleteBlockCountriesUseCase,
    private val deleteBlockBySerialPhoneNumberUseCase: DeleteBlockBySerialPhoneNumberUseCase,
    private val getBlockedCountriesUseCase: GetBlockedCountriesUseCase,
    private val getBlockedSerialPhoneNumbersUseCase: GetBlockedSerialPhoneNumbersUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(ListBlockState())
    val state = _state.asStateFlow()

    private val blockedContactManager = BlockedContactManager(
        context,
        getBlockedContactsUseCase,
        getBlockedCountriesUseCase,
        getBlockedSerialPhoneNumbersUseCase
    )

    init {
        loadAllData()
    }

    fun onEvent(event: ListBlockEvent) {
        when (event) {
            is ListBlockEvent.BlockByGroupClicked -> {
                _state.update { it.copy(successMessage = "Chuyển đến chặn theo nhóm số") }
            }

//            is ListBlockEvent.LoadAllData -> {
//                loadAllData()
//            }

//            is ListBlockEvent.LoadBlockedContacts -> {
//                loadBlockedContacts()
//            }
//
//            is ListBlockEvent.LoadBlockedSerials -> {
//                loadBlockedSerials()
//            }
//
//            is ListBlockEvent.LoadBlockedCountries -> {
//                loadBlockedCountries()
//            }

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
        fetchBlockedContactsVlo()
        setupBlockedContactsObserver()
        setupBlockedCountriesObserver()
        setupBlockedSerialPhoneNumbersObserver()
    }


    private fun setupBlockedContactsObserver() {
        blockedContactManager.setupBlockedContactsObserver(
            coroutineScope = viewModelScope,
            onContactsChanged = { contacts ->
                _state.update {
                    it.copy(
                        blockedContacts = contacts,
                    )
                }
            },
            onError = { e ->
                Log.e("setupBlockedContactsObserver", "Error observing blocked contacts", e)
            }
        )
    }

    private fun setupBlockedCountriesObserver(){
        blockedContactManager.setupBlockedCountriesObserver(
            coroutineScope = viewModelScope,
            onCountriesChanged = {countries ->
                _state.update { it.copy(blockedCountries = countries) }
            },
            onError = { e ->
                Log.e("setupBlockedContactsObserver", "Error observing blocked contacts", e)
            }
        )
    }

    private fun setupBlockedSerialPhoneNumbersObserver(){
        blockedContactManager.setupBlockedSerialPhoneNumbersObserver(
            coroutineScope = viewModelScope,
            onSerialPhoneNumbersChanged = {serials ->
                _state.update { it.copy(blockedSerials = serials) }
            },
            onError = { e ->
                Log.e("setupBlockedContactsObserver", "Error observing blocked contacts", e)
            }
        )
    }

    fun fetchBlockedContactsVlo() {

        blockedContactManager.fetchBlockedContacts(
            coroutineScope = viewModelScope,
            onLoading = {
                _state.update { it.copy(isLoading = true) }
            },
            onSuccess = {
                _state.update { it.copy(isLoading = false) }
            },
            onError = { e ->
                Log.e("fetchBlockedContactsVlo", "Error in fetchBlockedContactsVlo", e)
                _state.update { it.copy(isLoading = false) }
            })
    }


    private fun deleteBlockedContact(contact: BlockedContactToDB) {
//        viewModelScope.launch {
//            _state.update { it.copy(isLoading = true) }
//
//            // Gọi API để xóa số khỏi danh sách chặn
//            getBlockedContactsUseCase.removeBlockedContact(contact.primaryPhone.toString())
//                .onSuccess {
//                    _state.update { it.copy(isLoading = false) }
//                    EventBus.getDefault().post(Events.RefreshBlockedContacts)
//                    clearSelectedStates()
//                }
//                .onError { exception ->
//                    _state.update {
//                        it.copy(
//                            isLoading = false,
//                            error = exception.message ?: "Lỗi khi xóa số khỏi danh sách chặn"
//                        )
//                    }
//                }
//        }

        blockedContactManager.removeBlockedContact(
            phone = contact.primaryPhone,
            coroutineScope = viewModelScope,
            onLoading = {
                _state.update { it.copy(isLoading = true) }
            },
            onSuccess = {
                _state.update { it.copy(isLoading = false,) }
            },
            onError = { e ->
                Log.e("fetchBlockedContactsVlo", "Error in fetchBlockedContactsVlo")
                _state.update { it.copy(isLoading = false) }
            }
        )
    }

    private fun deleteBlockedSerial(serial: BlockBySerialEntity) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                // Gọi API để xóa trên server trước
                deleteBlockBySerialPhoneNumberUseCase(serial.idToDelete)
                    .onSuccess { response ->
                        // Nếu API thành công, xóa khỏi local database
                        blockBySerialRepository.deleteByIdToDelete(serial.idToDelete)
                        _state.update {
                            it.copy(
                                isLoading = false,
                                successMessage = "Đã xóa seri ${serial.blockValue} khỏi danh sách chặn"
                            )
                        }
                        // Clear selected states sau khi xóa thành công
                        clearSelectedStates()
                    }
                    .onError { exception ->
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
                deleteBlockCountriesUseCase(country.countryCode)
                    .onSuccess { response ->
                        // Nếu API thành công, xóa khỏi local database
                        blockByCountryRepository.deleteCountryByPhoneCode(country.phoneCode.removePrefix("+"))
                        _state.update {
                            it.copy(
                                isLoading = false,
                                successMessage = "Đã xóa quốc gia ${country.countryName} khỏi danh sách chặn"
                            )
                        }
                        // Clear selected states sau khi xóa thành công
                        clearSelectedStates()
                    }
                    .onError { exception ->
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