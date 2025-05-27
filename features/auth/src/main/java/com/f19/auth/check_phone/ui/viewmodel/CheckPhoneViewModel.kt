package com.f19.auth.check_phone.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.f19.auth.check_phone.ui.CheckPhoneScreenEvent
import com.f19.auth.check_phone.ui.CheckPhoneScreenState
import com.f19.auth.check_phone.ui.CountryData
import com.f19.resource.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CheckPhoneViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CheckPhoneScreenState())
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
                // xữ lý khi nhấn tiếp tục (ví dụ gọi API hoặc điều hướng)
            }
            CheckPhoneScreenEvent.ToggleCountrySheet -> {
                _uiState.update { it.copy(showCountrySheet = !it.showCountrySheet) }
            }
            CheckPhoneScreenEvent.DismissCountrySheet -> {
                _uiState.update { it.copy(showCountrySheet = false, countrySearchQuery = "") }
            }
            is CheckPhoneScreenEvent.CountrySearchChanged -> {
                _uiState.update { it.copy(countrySearchQuery = event.query) }
            }
            is CheckPhoneScreenEvent.CountrySelected -> {
                _uiState.update {
                    it.copy(
                        countryCode = event.code,
                        countryFlagRes = event.flagRes,
                        showCountrySheet = false,
                        countrySearchQuery = ""
                    )
                }
            }
        }
    }

    fun getFilteredCountries(): List<CountryData> {
        val q = state.value.countrySearchQuery
        return if (q.isBlank()) allCountries
        else allCountries.filter {
            it.code.contains(q, true) // hoặc filter theo tên nếu có
        }
    }

    fun getSuggestedCountries(): List<CountryData> =
        getFilteredCountries().take(3)

    fun getAllCountries(): List<CountryData> = allCountries
}