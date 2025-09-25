package com.f19.general_setting.advanced_blocking.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.blockByCountryDB
import com.f19.call.extensions.blockBySerialDB
import com.f19.call.extensions.formatPhoneNumber
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.call.helpers.BlockedContactManager
import com.f19.domain.usecase.call.impl.BlockBySerialPhoneNumberUseCase
import com.f19.domain.usecase.call.impl.BlockCountriesUseCase
import com.f19.domain.usecase.call.impl.DeleteBlockBySerialPhoneNumberUseCase
import com.f19.domain.usecase.call.impl.DeleteBlockCountriesUseCase
import com.f19.domain.usecase.call.impl.GetBlockedCountriesUseCase
import com.f19.domain.usecase.call.impl.GetBlockedSerialPhoneNumbersUseCase
import com.f19.domain.usecase.contact.impl.GetBlockedContactsUseCase
import com.f19.domain.usecase.user.impl.GetCountryUseCase
import com.f19.general_setting.advanced_blocking.ui.state.AdvancedBlockingState
import com.f19.general_setting.block_manage.ui.event.BlockManageEvent
import com.f19.local.model.BlockByCountryEntity
import com.f19.local.model.BlockBySerialEntity
import com.f19.local.repository.BlockByCountryLocalRepository
import com.f19.local.repository.BlockBySerialLocalRepository
import com.f19.model.SerialType
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.request.CreateBlockContactRequest
import com.f19.model.response.CountryDomainEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class AdvancedBlockingViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val blockBySerialPhoneNumberUseCase: BlockBySerialPhoneNumberUseCase,
    private val getCountryUseCase: GetCountryUseCase,
    private val blockCountriesUseCase: BlockCountriesUseCase,
    private val blockBySerialRepository: BlockBySerialLocalRepository,
    private val blockByCountryRepository: BlockByCountryLocalRepository,
    private val deleteBlockCountriesUseCase: DeleteBlockCountriesUseCase,
    private val deleteBlockBySerialPhoneNumberUseCase: DeleteBlockBySerialPhoneNumberUseCase,
    private val getBlockedContactsUseCase: GetBlockedContactsUseCase,
    private val getBlockedCountriesUseCase: GetBlockedCountriesUseCase,
    private val getBlockedSerialPhoneNumbersUseCase: GetBlockedSerialPhoneNumbersUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AdvancedBlockingState())
    val state = _uiState.asStateFlow()

    private val blockedContactManager = BlockedContactManager(
        context,
        getBlockedContactsUseCase,
        getBlockedCountriesUseCase,
        getBlockedSerialPhoneNumbersUseCase
    )

    init {
        loadAllData()
    }

    private fun loadAllData() {
//        viewModelScope.launch {
//            _uiState.update { it.copy(isLoading = true) }
//            try {
//                loadBlockedSerials()
//                loadBlockedCountries()
//                _uiState.update { it.copy(isLoading = false) }
//            } catch (e: Exception) {
//                _uiState.update {
//                    it.copy(
//                        isLoading = false,
//                        error = "Lỗi khi tải dữ liệu: ${e.message}"
//                    )
//                }
//            }
//        }
        loadBlockedSerials()
        loadBlockedCountries()
    }

    private fun loadBlockedSerials() {
//        viewModelScope.launch {
//            try {
//                blockBySerialRepository.getAllSerials().collect { serials ->
//                    val serialList = serials ?: emptyList()
//                    _uiState.update { it.copy(blockedSerials = serialList) }
//                }
//            } catch (e: Exception) {
//                _uiState.update {
//                    it.copy(error = "Lỗi khi tải danh sách seri bị chặn: ${e.message}")
//                }
//            }
//        }

        blockedContactManager.setupBlockedSerialPhoneNumbersObserver(
            coroutineScope = viewModelScope,
            onSerialPhoneNumbersChanged = {serials ->
                _uiState.update { it.copy(blockedSerials = serials) }
            },
            onError = { e ->
                _uiState.update {
                    it.copy(error = "Lỗi khi tải danh sách seri bị chặn")
                }
            }
        )
    }

    private fun loadBlockedCountries() {
//        viewModelScope.launch {
//            try {
//                blockByCountryRepository.getAllCountries().collect { countries ->
//                    val countryList = countries ?: emptyList()
//                    _uiState.update { it.copy(blockedCountries = countryList) }
//                }
//            } catch (e: Exception) {
//                _uiState.update {
//                    it.copy(error = "Lỗi khi tải danh sách quốc gia bị chặn: ${e.message}")
//                }
//            }
//        }

        blockedContactManager.setupBlockedCountriesObserver(
            coroutineScope = viewModelScope,
            onCountriesChanged = {countries ->
                _uiState.update { it.copy(blockedCountries = countries) }
            },
            onError = { e ->
                _uiState.update {
                    it.copy(error = "Lỗi khi tải danh sách quốc gia bị chặn")
                }
            }
        )
    }

    fun deleteBlockedSerial(serial: BlockBySerialEntity) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                deleteBlockBySerialPhoneNumberUseCase(serial.idToDelete)
                    .onSuccess { response ->
                        blockBySerialRepository.deleteByIdToDelete(serial.idToDelete)
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                success = "Đã xóa seri ${serial.blockValue} khỏi danh sách chặn"
                            )
                        }
                        // Reload data
//                        loadBlockedSerials()
                    }
                    .onError { exception ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = "Lỗi khi xóa seri: ${exception.message}"
                            )
                        }
                    }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Lỗi khi xóa seri: ${e.message}"
                    )
                }
            }
        }
    }

    fun deleteBlockedCountry(country: BlockByCountryEntity) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                deleteBlockCountriesUseCase(country.countryCode)
                    .onSuccess { response ->
                        blockByCountryRepository.deleteCountryByPhoneCode(country.phoneCode.removePrefix("+"))
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                success = "Đã xóa quốc gia ${country.countryName} khỏi danh sách chặn"
                            )
                        }
//                        loadBlockedCountries()
                    }
                    .onError { exception ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = "Lỗi khi xóa quốc gia: ${exception.message}"
                            )
                        }
                    }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Lỗi khi xóa quốc gia: ${e.message}"
                    )
                }
            }
        }
    }

    fun updateBlockValue(value: String) {
        _uiState.update { it.copy(blockValue = value) }
    }

    fun updateSelectedMatchType(matchType: SerialType, option: String) {
        _uiState.update { it.copy(selectedMatchType = matchType, selectedOption = option) }
    }

    fun updateSelectedBlockedSerial(blockSerialItem: BlockBySerialEntity) {
        _uiState.update { it.copy(selectedBlockedSerial = blockSerialItem) }
    }

    fun updateSelectedBlockedCountry(blockedCountryItem: BlockByCountryEntity) {
        _uiState.update { it.copy(selectedBlockedCountry = blockedCountryItem) }
    }

    fun updateSelectedCountry(country: CountryDomainEntity) {
        _uiState.update { it.copy(selectedCountry = country) }
    }

    fun loadCountries() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            getCountryUseCase.execute()
                .onSuccess { response ->
                    val countries = response.data.content
                    _uiState.update {
                        it.copy(
                            countries = countries,
                            isLoading = false
                        )
                    }
                }
                .onError { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Có lỗi xảy ra khi tải danh sách quốc gia"
                        )
                    }
                }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(error = null, success = null) }
    }

    fun executeBlockBySerial() {
        val currentState = _uiState.value

        if (currentState.blockValue.isNotEmpty()) {

            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true, error = null, success = null) }

                blockBySerialPhoneNumberUseCase(currentState.selectedMatchType, currentState.blockValue)
                    .onSuccess { response ->
                        try {
                            val blockBySerialEntity = BlockBySerialEntity(
                                blockValue = currentState.blockValue,
                                serialType = currentState.selectedMatchType.name,
                                idToDelete = response.data,
                            )
                            context.blockBySerialDB.insert(blockBySerialEntity)
                        } catch (_: Exception) {
                        }

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                success = "Chặn thành công",
                                blockValue = ""
                            )
                        }
                    }
                    .onError { exception ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = exception.message ?: "Có lỗi xảy ra"
                            )
                        }
                    }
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

        if (currentState.selectedCountry != null) {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true, error = null, success = null) }

                blockCountriesUseCase(currentState.selectedCountry.code)
                    .onSuccess { response ->
                        try {
                            val phoneCode = currentState.selectedCountry.phoneCode.removePrefix("+")

                            val blockByCountryEntity = BlockByCountryEntity(
                                phoneCode = phoneCode,
                                countryName = currentState.selectedCountry.name,
                                countryCode = currentState.selectedCountry.code
                            )
                            context.blockByCountryDB.insert(blockByCountryEntity)
                        } catch (_: Exception) {
                        }

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                success = "Chặn thành công quốc gia ${currentState.selectedCountry.name}"
                            )
                        }
                    }
                    .onError { exception ->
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
}

