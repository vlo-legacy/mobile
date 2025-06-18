package com.f19.auth.check_phone.ui.state

import com.f19.auth.check_phone.ui.view.CountryData
import com.f19.model.request.SubmitLoginRequest
import com.f19.model.request.UpdateRegistrationFlowRequest
import com.f19.model.response.CheckPhoneData
import com.f19.model.response.CreateFlowResponse
import com.f19.model.response.SendOtpResponse
import com.f19.model.response.SubmitLoginResponse
import com.f19.resource.R

data class CheckPhoneScreenState(
    val phoneNumber: String = "",
//    val countryCode: String = "+84",
//    val countryFlagRes: Int = R.drawable.vn,
    val selectedCountryData: CountryData = CountryData(
        imageUrl = "https://flagcdn.com/vn.svg", // Thay R.drawable.vn bằng URL mặc định
        name = "Việt Nam",
        code = "+84"
    ),
    val isContinueEnabled: Boolean = false,
    val showCountrySheet: Boolean = false,
    val countrySearchQuery: String = "",
    val countries: List<CountryData> = emptyList(),
    val countriesSearch: List<CountryData> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val checkPhoneData : CheckPhoneData?=null,
    val isCreateFlowLogin: Boolean = false,
    val createLoginFlowResponse: CreateFlowResponse? =null,
    val isCreateFlowRegistration: Boolean = false,
    val createRegistrationFlowResponse: CreateFlowResponse? =null,
    val sendOtpRegister: SendOtpResponse? =null,
    val sendOtpLogin: SubmitLoginResponse? = null,
    val updateRegistrationFlowRequest: UpdateRegistrationFlowRequest? = null,
    val updateLoginFlowRequest: SubmitLoginRequest? = null,
)