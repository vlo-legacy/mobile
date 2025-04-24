package com.f19.remote.user

import com.f19.model.request.RegisterRequest
import com.f19.model.response.RegisterResponse

interface UserRepository {
    suspend fun register(request: RegisterRequest): RegisterResponse
}