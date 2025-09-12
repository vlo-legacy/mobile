package com.f19.auth.check_phone.ui.state

import com.f19.auth.check_phone.ui.view.CountryData
import com.f19.model.request.SubmitLoginRequest
import com.f19.model.request.UpdateRegistrationFlowRequest
import com.f19.model.response.CheckPhoneData
import com.f19.model.response.CreateFlowDomainEntity
import com.f19.model.response.CreateFlowResponse
import com.f19.model.response.SendOtpDomainEntity
import com.f19.model.response.SendOtpResponse
import com.f19.model.response.SubmitLoginDomainEntity
import com.f19.model.response.SubmitLoginResponse

data class CheckPhoneScreenState(
    val phoneNumber: String = "",
    val identifier: String = "",
    val selectedCountryData: CountryData = CountryData(
        imageUrl = "https://flagcdn.com/vn.svg",
        name = "Việt Nam",
        code = "+84",
        regionCode = "VN",
    ),
    val isContinueEnabled: Boolean = false,
    val showCountrySheet: Boolean = false,
    val countrySearchQuery: String = "",
    val countries: List<CountryData> = emptyList(),
    val countriesSearch: List<CountryData> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val checkPhoneData: CheckPhoneData? = null,
    val isCreateFlowLogin: Boolean = false,
    val createLoginFlowResponse: CreateFlowDomainEntity? = null,
    val isCreateFlowRegistration: Boolean = false,
    val createRegistrationFlowResponse: CreateFlowDomainEntity? = null,
    val sendOtpRegister: SendOtpDomainEntity? = null,
    val sendOtpLogin: SubmitLoginDomainEntity? = null,
    val updateRegistrationFlowRequest: UpdateRegistrationFlowRequest? = null,
    val updateLoginFlowRequest: SubmitLoginRequest? = null,
    // Root detection
    val isDeviceRooted: Boolean = false,
)