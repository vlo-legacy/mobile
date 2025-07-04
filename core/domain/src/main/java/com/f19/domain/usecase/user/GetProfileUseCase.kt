package com.f19.domain.usecase.user

import com.f19.model.request.CheckPhoneRequest
import com.f19.model.request.CreateNameRequest
import com.f19.model.request.UpdateBlockSettingRequest
import com.f19.model.response.CreateNameResponse
import com.f19.model.response.SettingBlockResponse
import com.f19.model.response.UserProfileResponse

interface GetProfileUseCase {
    suspend fun execute(): Result<UserProfileResponse>
}