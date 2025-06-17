package com.f19.auth.check_phone.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.auth.check_phone.ui.event.CheckPhoneScreenEvent
import com.f19.auth.check_phone.ui.state.CheckPhoneScreenState
import com.f19.auth.check_phone.ui.view.CountryData
import com.f19.domain.usecase.user.CheckPhoneUseCase
import com.f19.domain.usecase.user.CreateLoginFlowUseCase
import com.f19.domain.usecase.user.CreateRegistrationFlowUseCase
import com.f19.domain.usecase.user.GetCountryUseCase
import com.f19.domain.usecase.user.SubmitLoginFlowUseCase
import com.f19.domain.usecase.user.UpdateRegistrationFlowUseCase
import com.f19.model.request.CheckPhoneRequest
import com.f19.model.request.SubmitLoginRequest
import com.f19.model.request.UpdateRegistrationFlowRequest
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
    private val getCountryUseCase: GetCountryUseCase,
    private val createLoginFlowUseCase: CreateLoginFlowUseCase,
    private val createRegistrationFlowUseCase: CreateRegistrationFlowUseCase,
    private val submitLoginFlowUseCase: SubmitLoginFlowUseCase,
    private val updateRegistrationFlowUseCase: UpdateRegistrationFlowUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(CheckPhoneScreenState(countries = emptyList()))
    val state = _uiState.asStateFlow()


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

                    // Tạo identifier bằng cách ghép mã quốc gia với 9 số nhập vào
                    val identifier = "${state.value.selectedCountryData.code}$phone"
                    val checkPhoneRequest =CheckPhoneRequest(identifier)
                    checkPhoneUseCase.execute(checkPhoneRequest)
                        .onSuccess { resp ->
                            val existsValue = resp.data?.exists
                            Log.d("CheckPhoneVM", "exists value: $existsValue")
                            _uiState.update { it.copy(isLoading = false) }
                            if (existsValue == true) {
                                onEvent(CheckPhoneScreenEvent.CreateFlowLogin)
                            } else if (existsValue == false) { // Đảm bảo gọi khi exists là false
                                onEvent(CheckPhoneScreenEvent.CreateFlowRegistration)
                            } else {
                                _uiState.update {
                                    it.copy(
                                        isLoading = false,
                                        error = "Dữ liệu exists không hợp lệ"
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
            }
            CheckPhoneScreenEvent.CreateFlowLogin -> {
                viewModelScope.launch {
                    _uiState.update { it.copy(isLoading = true) }
                    createLoginFlowUseCase.execute()
                        .onSuccess { response ->
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    isCreateFlowLogin = true,
                                    createLoginFlowResponse = response
                                )
                            }
                            onEvent(CheckPhoneScreenEvent.SubmitLogin)

                        }
                        .onFailure { err ->
                            Log.e("CheckPhoneVM", "Create login flow failed", err)
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    error = err.localizedMessage ?: "Lỗi không xác định"
                                )
                            }
                        }
                }
            }
            CheckPhoneScreenEvent.CreateFlowRegistration -> {
                viewModelScope.launch {
                    _uiState.update { it.copy(isLoading = true) }
                    createRegistrationFlowUseCase.execute()
                        .onSuccess { response ->
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    isCreateFlowRegistration = true,
                                    createRegistrationFlowResponse = response
                                )
                            }
                            onEvent(CheckPhoneScreenEvent.UpdateRegistration)
                        }
                        .onFailure { err ->
                            Log.e("CheckPhoneVM", "Create login flow failed", err)
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    error = err.localizedMessage ?: "Lỗi không xác định"
                                )
                            }
                        }
                }
            }
            CheckPhoneScreenEvent.UpdateRegistration -> {
                val flowId = state.value.createRegistrationFlowResponse?.id
                val phone = state.value.phoneNumber
                val countryCode = state.value.selectedCountryData.code

                if (flowId.isNullOrBlank() || phone.isBlank()) {
                    _uiState.update {
                        it.copy(
                            error = "Thiếu flow ID hoặc số điện thoại"
                        )
                    }
                    return@onEvent
                }

                viewModelScope.launch {
                    _uiState.update { it.copy(isLoading = true) }

                    val identifier = "$countryCode$phone"
                    val updateRegistrationFlowRequest = UpdateRegistrationFlowRequest(
                        csrf_token = "",
                        method = "code",
                        phoneNumber = identifier,
                        code = "",
                        transient_payload = emptyMap(),
                        flow = flowId
                    )

                    updateRegistrationFlowUseCase.execute(updateRegistrationFlowRequest)
                        /// id 1040005.0 là pass
                        .onSuccess { response ->
                            val messageToShow = if (response.id == 1040005.0) response.message else null
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    sendOtpRegister = response,
                                    error = messageToShow,
                                    updateRegistrationFlowRequest = updateRegistrationFlowRequest
                                )
                            }
                        }
                        .onFailure { err ->
                            Log.e("CheckPhoneVM", "Submit login failed", err)
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    error = err.localizedMessage ?: "Lỗi không xác định",
                                    submitLoginResponse = null
                                )
                            }
                        }
                }
            }
            CheckPhoneScreenEvent.SubmitLogin -> {
                val flowId = state.value.createLoginFlowResponse?.id
                val phone = state.value.phoneNumber
                val countryCode = state.value.selectedCountryData.code

                if (flowId.isNullOrBlank() || phone.isBlank()) {
                    _uiState.update {
                        it.copy(
                            error = "Thiếu flow ID hoặc số điện thoại"
                        )
                    }
                    return@onEvent
                }

                viewModelScope.launch {
                    _uiState.update { it.copy(isLoading = true) }

                    val identifier = "$countryCode$phone"
                    val submitLoginRequest = SubmitLoginRequest(
                        csrf_token = "", // Có thể lấy từ context hoặc config nếu cần
                        method = "code",
                        identifier = identifier,
                        transient_payload = emptyMap(),
                        flow = flowId
                    )

                    submitLoginFlowUseCase.execute(submitLoginRequest)
                        .onSuccess { response ->
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    submitLoginResponse = response,
                                    error = null
                                )
                            }
                        }
                        .onFailure { err ->
                            Log.e("CheckPhoneVM", "Submit login failed", err)
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    error = err.localizedMessage ?: "Lỗi không xác định",
                                    submitLoginResponse = null
                                )
                            }
                        }
                }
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