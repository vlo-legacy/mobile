package com.f19.auth.check_phone.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.auth.check_phone.ui.CheckPhoneScreenEvent
import com.f19.auth.check_phone.ui.CheckPhoneScreenState
import com.f19.auth.check_phone.ui.CountryData
import com.f19.domain.usecase.user.CheckPhoneUseCase
import com.f19.domain.usecase.user.VerifyOtpUseCase
import com.f19.model.request.CheckPhoneRequest
import com.f19.model.request.LoginRequest
import com.f19.resource.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.joinToString

@HiltViewModel
class CheckPhoneViewModel @Inject constructor(
    private val checkPhoneUseCase: CheckPhoneUseCase
) : ViewModel(){
    private val _uiState = MutableStateFlow(CheckPhoneScreenState(countries = emptyList()))
    val state = _uiState.asStateFlow()

    private val allCountries = listOf(
        CountryData(R.drawable.vn, "Việt Nam", "+84"),
        CountryData(R.drawable.cn, "Trung Quốc", "+86"),
        CountryData(R.drawable.jp, "Nhật Bản", "+81"),
        CountryData(R.drawable.af, "Afghanistan", "+93"),
        CountryData(R.drawable.al, "Albania", "+355"),
        CountryData(R.drawable.dz, "Algeria", "+213"),
        CountryData(R.drawable.ad, "Andorra", "+376"),
        CountryData(R.drawable.ao, "Angola", "+244"),
        CountryData(R.drawable.ar, "Argentina", "+54"),
        CountryData(R.drawable.am, "Armenia", "+374")
    )

    init {
        runCatching {
            _uiState.update { it.copy(countries = getFilteredCountries()) }
        }.onFailure { ex ->
            Log.e("CheckPhoneVM", "Failed to init countries", ex)
        }
    }
//    fun checkPhone(phoneNumber: String, onSuccess: () -> Unit) {
////        val state = _uiState.value
//
//
//    }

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
                    _uiState.update { it.copy(isLoading = true,) }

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
                            if (resp.code == 200) {
                                _uiState.update {
                                    it.copy(
                                        isLoading = false,
                                        checkPhoneData = resp.data
                                    )
                                }
                                // Thông báo UI điều hướng bằng callback, event khác, v.v.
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
//                                    errorMessage = err.localizedMessage ?: "Lỗi không xác định"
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
                    emptyList()  // hoặc allCountries nếu bạn muốn show full list
                } else {
                    allCountries.filter {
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
                _uiState.update {
                    it.copy(
                        countrySearchQuery = "",
                        countries = allCountries,
                    )
                }
            }
        }
    }

    fun getFilteredCountries(): List<CountryData> {
        val q = state.value.countrySearchQuery
        return if (q.isBlank()) allCountries
        else allCountries.filter {
            it.code.contains(q, true)
        }
    }

    fun getSuggestedCountries(): List<CountryData> =
        getFilteredCountries().take(3)

}