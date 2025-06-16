package com.f19.auth.check_phone.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.auth.check_phone.ui.event.CheckPhoneScreenEvent
import com.f19.auth.check_phone.ui.state.CheckPhoneScreenState
import com.f19.auth.check_phone.ui.view.CountryData
import com.f19.domain.usecase.user.CheckPhoneUseCase
import com.f19.domain.usecase.user.GetCountryUseCase
import com.f19.model.request.CheckPhoneRequest
import com.f19.model.response.GetCountryResponse
import com.f19.resource.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CheckPhoneViewModel @Inject constructor(
    private val checkPhoneUseCase: CheckPhoneUseCase,
    private val getCountryUseCase: GetCountryUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(CheckPhoneScreenState(countries = emptyList()))
    val state = _uiState.asStateFlow()

    // Loại bỏ danh sách tĩnh allCountries vì dữ liệu từ API
    // private val allCountries = listOf(...) // Đã xóa

    init {
        fetchCountries()
    }

    private fun fetchCountries() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getCountryUseCase.execute()
                .onSuccess { response: GetCountryResponse ->
                    val countries = response.data?.content?.map { country ->
                        CountryData(
                            imageUrl = country.imageUrl,// Thay bằng tài nguyên cờ thực tế nếu có
                            name = country.name,
                            code = country.phoneCode,

                        )
                    } ?: emptyList()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            countries = countries,
                            selectedCountryData = countries.firstOrNull() ?: CountryData(
                                imageUrl = "https://flagcdn.com/vn.svg", // Mặc định
                                name = "Việt Nam",
                                code = "+84"
                            )
                        )
                    }
                }
                .onFailure { ex ->
                    Log.e("CheckPhoneVM", "Failed to fetch countries", ex)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            countries = emptyList(),
                            selectedCountryData = CountryData(
                                imageUrl = "https://flagcdn.com/vn.svg", // Mặc định
                                name = "Việt Nam",
                                code = "+84"
                            )
                        )
                    }
                }
        }
    }

    fun clearCheckPhoneData() {
        _uiState.update { it.copy(checkPhoneData = null) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(error = null) }
    }

    fun onEvent(event: CheckPhoneScreenEvent) {
        when (event) {
            is CheckPhoneScreenEvent.PhoneNumberChanged -> {
                _uiState.update {
                    it.copy(
                        phoneNumber = event.number,
                        isContinueEnabled = event.number.isNotBlank()
                    )
                }
            }
            CheckPhoneScreenEvent.ContinueClicked -> {
                val phone = state.value.phoneNumber
                if (phone.isBlank()) return

                viewModelScope.launch {
                    _uiState.update { it.copy(isLoading = true) }

                    val request = CheckPhoneRequest(
                        phone = phone,
                        fullName = "String",
                        transactionId = "String",
                        fcmToken = "String",
                        platform = "ANDROID",
                        deviceModel = "haha123",
                        manufacturer = "String",
                        retryCount = 1221,
                    )

                    checkPhoneUseCase.execute(request)
                        .onSuccess { resp ->
                            if (resp.success) {
                                _uiState.update {
                                    it.copy(
                                        isLoading = false,
                                        checkPhoneData = resp.data
                                    )
                                }
                            } else {
                                _uiState.update {
                                    it.copy(
                                        isLoading = false,
                                    )
                                }
                            }
                        }
                        .onFailure { err ->
                            Log.e("CheckPhoneVM", "API error", err)
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    error = err.localizedMessage ?: "Lỗi không xác định"
                                )
                            }
                        }
                }
            }
            CheckPhoneScreenEvent.ToggleCountrySheet -> {
                _uiState.update { it.copy(showCountrySheet = !it.showCountrySheet) }
            }
            CheckPhoneScreenEvent.DismissCountrySheet -> {
                _uiState.update { it.copy(showCountrySheet = false, countrySearchQuery = "") }
            }
            is CheckPhoneScreenEvent.CountrySearchChanged -> {
                val q = event.query.trim()
                val filtered = if (q.isEmpty()) {
                    state.value.countries // Sử dụng danh sách từ API
                } else {
                    state.value.countries.filter {
                        it.name.contains(q, ignoreCase = true) ||
                                it.code.contains(q)
                    }
                }
                _uiState.update {
                    it.copy(
                        countrySearchQuery = event.query,
                        countriesSearch = filtered
                    )
                }
            }
            is CheckPhoneScreenEvent.CountrySelected -> {
                _uiState.update {
                    it.copy(
                        selectedCountryData = event.selectedCountry,
                        showCountrySheet = false,
                        countrySearchQuery = "",
                        countriesSearch = emptyList()
                    )
                }
            }
            is CheckPhoneScreenEvent.GetAllCountry -> {
                // Không cần xử lý ở đây vì đã gọi API trong init
            }
        }
    }

    fun getFilteredCountries(): List<CountryData> {
        val q = state.value.countrySearchQuery
        return if (q.isBlank()) state.value.countries
        else state.value.countries.filter {
            it.code.contains(q, true)
        }
    }

    fun getSuggestedCountries(): List<CountryData> =
        getFilteredCountries().take(3)
}