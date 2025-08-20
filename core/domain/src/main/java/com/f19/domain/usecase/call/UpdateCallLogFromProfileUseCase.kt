package com.f19.domain.usecase.call

import com.f19.local.model.ProfileEntity

interface UpdateCallLogFromProfileUseCase {
    suspend fun execute(phoneNumber: String, profileEntity: ProfileEntity)
}
