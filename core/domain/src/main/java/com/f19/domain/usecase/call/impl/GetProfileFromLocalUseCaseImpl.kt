package com.f19.domain.usecase.call.impl

import com.f19.domain.usecase.call.GetProfileFromLocalUseCase
import com.f19.local.model.ProfileEntity
import com.f19.local.repository.ProfileLocalRepository
import javax.inject.Inject

class GetProfileFromLocalUseCaseImpl @Inject constructor(
    private val profileLocalRepository: ProfileLocalRepository
) : GetProfileFromLocalUseCase {
    
    override suspend fun execute(phoneNumber: String): ProfileEntity? {
        return profileLocalRepository.getProfileByPhoneNumber(phoneNumber)
    }
}
