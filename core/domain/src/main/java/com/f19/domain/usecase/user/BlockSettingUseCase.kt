package com.f19.domain.usecase.user

import com.f19.model.request.CreateNameRequest
import com.f19.model.response.CreateNameResponse
import com.f19.model.response.SettingBlockResponse

interface BlockSettingUseCase {
    suspend fun execute(): Result<SettingBlockResponse>
}