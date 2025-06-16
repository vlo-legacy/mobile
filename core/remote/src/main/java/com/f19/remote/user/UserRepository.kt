package com.f19.remote.user

import com.f19.model.request.CheckPhoneRequest
import com.f19.model.request.CreateNameRequest
import com.f19.model.request.LoginRequest
import com.f19.model.response.CheckPhoneResponse
import com.f19.model.response.CreateFlowResponse
import com.f19.model.response.CreateNameResponse
import com.f19.model.response.GetCountryResponse
import com.f19.model.response.VerifyOtpResponse

interface UserRepository {
//    suspend fun register(request: RegisterRequest): RegisterResponse
    suspend fun login(request: LoginRequest): VerifyOtpResponse
    suspend fun register(request: LoginRequest): VerifyOtpResponse
    suspend fun resendOtp(request: LoginRequest): VerifyOtpResponse
    suspend fun checkPhone(request: CheckPhoneRequest): CheckPhoneResponse

    suspend fun createName(request: CreateNameRequest): CreateNameResponse

    suspend fun getCountry(): GetCountryResponse
    suspend fun createLoginFlow(): CreateFlowResponse
    suspend fun createRegistrationFlow(): CreateFlowResponse

}