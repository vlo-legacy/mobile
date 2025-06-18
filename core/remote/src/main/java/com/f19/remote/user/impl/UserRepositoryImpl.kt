package com.f19.remote.user.impl

import com.f19.model.request.CheckPhoneRequest
import com.f19.model.request.CreateNameRequest
import com.f19.model.request.LoginRequest
import com.f19.model.request.SubmitLoginRequest
import com.f19.model.request.UpdateRegistrationFlowRequest
import com.f19.model.request.toBody
import com.f19.model.response.CheckPhoneResponse
import com.f19.model.response.CreateFlowResponse
import com.f19.model.response.CreateNameResponse
import com.f19.model.response.GetCountryResponse
import com.f19.model.response.SendOtpResponse
import com.f19.model.response.SubmitLoginResponse
import com.f19.model.response.VerifyOtpResponse
import com.f19.network.api.UserApi
import com.f19.remote.user.UserRepository
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val userApi: UserApi
) : UserRepository {
//    override suspend fun register(request: RegisterRequest): RegisterResponse =
//        userApi.registerUser(request)

    override suspend fun login(request: LoginRequest): VerifyOtpResponse =
        userApi.login(request)

    override suspend fun register(request: LoginRequest): VerifyOtpResponse =
        userApi.register(request)

    override suspend fun resendOtp(request: LoginRequest): VerifyOtpResponse  =
    userApi.resendOtp(request)


    override suspend fun checkPhone(request: CheckPhoneRequest): CheckPhoneResponse =
        userApi.checkPhone(request.identifier)

    override suspend fun createName(request: CreateNameRequest): CreateNameResponse {
        return userApi.createName(
            idCreate = request.idCreate,
            body = request
        )
    }

    override suspend fun getCountry(): GetCountryResponse =
        userApi.getCountry()

    override suspend fun createLoginFlow(): CreateFlowResponse =
        userApi.createLoginFlow()

    override suspend fun createRegistrationFlow(): CreateFlowResponse =
        userApi.createRegistration()

    override suspend fun submitLoginFlow(request: SubmitLoginRequest): SubmitLoginResponse {
        val body = request.toBody()
//        val json = gson.toJson(body)
//        val requestBody = RequestBody.create("application/json".toMediaType(), json)
//        Log.d("UserRepository", "Request body: $json")
        return userApi.submitLogin(
            body = body,
            identifier = request.flow
        )
    }

    override suspend fun updateRegistrationFlow(request: UpdateRegistrationFlowRequest): SendOtpResponse {
        val body = request.toBody()
//        val json = gson.toJson(body)
//        val requestBody = RequestBody.create("application/json".toMediaType(), json)
//        Log.d("UserRepository", "Request body: $json")
        return userApi.updateRegistrationFlow(
            body = body,
            identifier = request.flow
        )
    }
}