package com.f19.auth.check_phone.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.f19.auth.check_phone.ui.event.CheckPhoneScreenEvent
import com.f19.auth.check_phone.ui.state.CheckPhoneScreenState
import com.f19.auth.check_phone.ui.view.CountryData
import com.f19.common.logging.AppLogger
import com.f19.domain.di.ErrorMessages
import com.f19.domain.usecase.user.CheckPhoneUseCase
import com.f19.domain.usecase.user.CreateLoginFlowUseCase
import com.f19.domain.usecase.user.CreateRegistrationFlowUseCase
import com.f19.domain.usecase.user.GetCountryUseCase
import com.f19.domain.usecase.user.SubmitLoginFlowUseCase
import com.f19.domain.usecase.user.UpdateRegistrationFlowUseCase
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.model.request.CheckPhoneRequest
import com.f19.model.request.SubmitLoginRequest
import com.f19.model.request.UpdateRegistrationFlowRequest
import com.f19.model.response.GetCountryResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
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
    private val userSettingRepository: UserSettingLocalRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(CheckPhoneScreenState(countries = emptyList()))
    val state = _uiState.asStateFlow()
    private val phoneNumberUtil = PhoneNumberUtil.getInstance()

    init {
        fetchCountries()
    }
    
    private fun formatPhoneToE164(phoneNumber: String, countryData: CountryData): String? {
        return try {
            val parsedNumber = phoneNumberUtil.parse(phoneNumber, countryData.regionCode)
            if (phoneNumberUtil.isValidNumber(parsedNumber)) {
                phoneNumberUtil.format(parsedNumber, PhoneNumberUtil.PhoneNumberFormat.E164)
            } else {
                // Fallback to manual concatenation if parsing fails
                "${countryData.code}$phoneNumber"
            }
        } catch (e: NumberParseException) {
            AppLogger.d("CheckPhoneVM", "Failed to parse phone number: $phoneNumber with region: ${countryData.regionCode} with error $e")
            // Fallback to manual concatenation
            "${countryData.code}$phoneNumber"
        }
    }

    private fun initializeFromUserSetting() {
        viewModelScope.launch {
            try {
                val userSetting = userSettingRepository.getUserSetting().firstOrNull()
                userSetting?.phoneNumber?.let { phoneNumber ->
                    // Tách mã quốc gia và số điện thoại
                    val (countryCode, phoneWithoutCode) = extractCountryCodeAndPhone(phoneNumber)
                    
                    // Cập nhật state với số điện thoại từ UserSetting
                    _uiState.update { currentState ->
                        currentState.copy(
                            phoneNumber = phoneWithoutCode,
                            isContinueEnabled = phoneWithoutCode.isNotBlank()
                        )
                    }
                    
                    // Cập nhật selectedCountryData nếu có mã quốc gia
                    if (countryCode.isNotEmpty()) {
                        // Tìm country data tương ứng với country code
                        val matchingCountry = state.value.countries.find { it.code == countryCode }
                        if (matchingCountry != null) {
                            _uiState.update { currentState ->
                                currentState.copy(selectedCountryData = matchingCountry)
                            }
                        }
                    }
                }
                Log.e("CheckPhoneVM",userSetting?.phoneNumber.toString() )
            } catch (e: Exception) {
                Log.e("CheckPhoneVM", "Error loading user setting", e)
            }
        }
    }

    private fun extractCountryCodeAndPhone(fullPhoneNumber: String): Pair<String, String> {
        // Ưu tiên dò theo danh sách mã quốc gia đã tải để tránh regex ăn tham lam
        val normalized = fullPhoneNumber.trim()
        val codes = state.value.countries.map { it.code }.sortedByDescending { it.length }
        for (code in codes) {
            if (normalized.startsWith(code)) {
                val local = normalized.removePrefix(code).trimStart()
                return Pair(code, local)
            }
            // Trường hợp có khoảng trắng sau mã
            if (normalized.startsWith("$code ")) {
                val local = normalized.removePrefix("$code ").trimStart()
                return Pair(code, local)
            }
        }

        // Fallback: tách đơn giản theo dấu '+' và tối đa 4 chữ số, sau đó TRIM LEFT cho khoảng trắng
        val countryCodePattern = Regex("^\\+([0-9]{1,4})")
        val match = countryCodePattern.find(normalized)
        return if (match != null) {
            val countryCode = "+${match.groupValues[1]}"
            val phoneWithoutCode = normalized.substring(match.value.length).trimStart()
            Pair(countryCode, phoneWithoutCode)
        } else {
            Pair("+84", normalized)
        }
    }

    private fun fetchCountries() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getCountryUseCase.execute().onSuccess { response: GetCountryResponse ->
                    val countries = response.data?.content?.map { country ->
                        CountryData(
                            imageUrl = country.imageUrl,// Thay bằng tài nguyên cờ thực tế nếu có
                            name = country.name,
                            code = country.phoneCode,
                            regionCode = country.code
                            )
                    } ?: emptyList()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            countries = countries,
                            selectedCountryData = countries.firstOrNull() ?: CountryData(
                                imageUrl = "https://flagcdn.com/vn.svg", // Mặc định
                                name = "Việt Nam",
                                code = "+84",
                                regionCode = "VN"
                            )
                        )
                    }
                    // Sau khi load countries xong, khởi tạo từ UserSetting
                    initializeFromUserSetting()
                }.onFailure { ex ->
                    Log.e("CheckPhoneVM", "Failed to fetch countries", ex)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            countries = emptyList(),
                            selectedCountryData = CountryData(
                                imageUrl = "https://flagcdn.com/vn.svg", // Mặc định
                                name = "Việt Nam",
                                code = "+84",
                                regionCode = "VN"
                            )
                        )
                    }
                    // Vẫn khởi tạo từ UserSetting ngay cả khi load countries thất bại
                    initializeFromUserSetting()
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
                        phoneNumber = event.number, isContinueEnabled = event.number.isNotBlank()
                    )
                }
            }

            CheckPhoneScreenEvent.ContinueClicked -> {
                val phone = state.value.phoneNumber
                if (phone.isBlank()) return

                viewModelScope.launch {
                    _uiState.update { it.copy(isLoading = true) }

                    val identifier = formatPhoneToE164(phone, state.value.selectedCountryData) 
                        ?: "${state.value.selectedCountryData.code}$phone"
                    val checkPhoneRequest = CheckPhoneRequest(identifier)
                    checkPhoneUseCase.execute(checkPhoneRequest).onSuccess { resp ->
                            val existsValue = resp.data?.exists
                            Log.d("CheckPhoneVM", "exists value: $existsValue")
                            _uiState.update { it.copy(isLoading = false) }
                            if (existsValue == true) {
                                onEvent(CheckPhoneScreenEvent.CreateFlowLogin)
                            } else if (existsValue == false) { // Đảm bảo gọi khi exists là false
                                onEvent(CheckPhoneScreenEvent.CreateFlowRegistration)
                            } else {
                                onEvent(CheckPhoneScreenEvent.CreateFlowRegistration)
                            }
                        }.onFailure { err ->
                        Log.e("CheckPhoneVM", "API error", err)
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = "Lỗi không xác định"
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
                        it.name.contains(q, ignoreCase = true) || it.code.contains(q)
                    }
                }
                _uiState.update {
                    it.copy(
                        countrySearchQuery = event.query, countriesSearch = filtered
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
                    createLoginFlowUseCase.execute().onSuccess { response ->
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    isCreateFlowLogin = true,
                                    createLoginFlowResponse = response
                                )
                            }
                            onEvent(CheckPhoneScreenEvent.SubmitLogin)

                        }.onFailure { err ->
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
                    createRegistrationFlowUseCase.execute().onSuccess { response ->
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    isCreateFlowRegistration = true,
                                    createRegistrationFlowResponse = response
                                )
                            }
                            onEvent(CheckPhoneScreenEvent.UpdateRegistration)
                        }.onFailure { err ->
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

                    val identifier = formatPhoneToE164(phone, state.value.selectedCountryData) 
                        ?: "${state.value.selectedCountryData.code}$phone"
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
                            val messageToShow =
                                if (response.id == 1040005.0) response.message else ErrorMessages.UNKNOWN_ERROR
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    sendOtpRegister = response,
                                    error = messageToShow,
                                    updateRegistrationFlowRequest = updateRegistrationFlowRequest
                                )
                            }
                        }.onFailure { err ->
                            Log.e("CheckPhoneVM", "Submit login failed", err)
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    error = err.localizedMessage ?: "Lỗi không xác định",
                                )
                            }
                        }
                }
            }

            CheckPhoneScreenEvent.SubmitLogin -> {
                val flowId = state.value.createLoginFlowResponse?.id
                val phone = state.value.phoneNumber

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

                    val identifier = formatPhoneToE164(phone, state.value.selectedCountryData) 
                        ?: "${state.value.selectedCountryData.code}$phone"
                    val submitLoginRequest = SubmitLoginRequest(
                        csrf_token = "", // Có thể lấy từ context hoặc config nếu cần
                        method = "code",
                        identifier = identifier,
                        transient_payload = emptyMap(),
                        flow = flowId,
                        code = ""
                    )

                    submitLoginFlowUseCase.execute(submitLoginRequest).onSuccess { response ->
                            val messageToShow =
                                if (response.id == 1010014.0) response.message else null
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    sendOtpLogin = response,
                                    error = messageToShow,
                                    updateLoginFlowRequest = submitLoginRequest
                                )
                            }
                        }.onFailure { err ->
                            Log.e("CheckPhoneVM", "Submit login failed", err)
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    error = err.localizedMessage ?: "Lỗi không xác định",
                                    sendOtpLogin = null
                                )
                            }
                        }
                }
            }
        }
    }
    fun clearOtpData() {
        _uiState.update {
            it.copy(
                sendOtpRegister = null,
                sendOtpLogin = null,
                updateRegistrationFlowRequest = null,
                updateLoginFlowRequest = null,
                isCreateFlowLogin = false,
                isCreateFlowRegistration = false
            )
        }
    }
    fun getFilteredCountries(): List<CountryData> {
        val q = state.value.countrySearchQuery
        return if (q.isBlank()) state.value.countries
        else state.value.countries.filter {
            it.code.contains(q, true)
        }
    }

    fun getSuggestedCountries(): List<CountryData> = getFilteredCountries().take(3)
}