package com.f19.remote.user.impl

import com.f19.model.request.RegisterRequest
import com.f19.model.response.RegisterResponse
import com.f19.network.api.UserApi
import com.f19.remote.user.UserRepository
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val userApi: UserApi
) : UserRepository {
    override suspend fun register(request: RegisterRequest): RegisterResponse =
        userApi.registerUser(request)
}