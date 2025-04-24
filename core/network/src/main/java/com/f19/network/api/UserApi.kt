package com.f19.network.api

import com.f19.model.request.RegisterRequest
import com.f19.model.response.RegisterResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface UserApi {
    @POST("v1/users/register")
    suspend fun registerUser(
        @Body body: RegisterRequest
    ): RegisterResponse
}