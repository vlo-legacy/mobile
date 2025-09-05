package com.f19.domain.usecase.user.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.model.common.Resource
import com.f19.model.request.UpdateProfileRequest
import com.f19.model.response.UserProfileDomainEntity
import com.f19.model.response.UserProfileResponse
import com.f19.remote.user.UserRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import javax.inject.Inject

class UpdateProfileUseCase @Inject constructor(
    private val repo: UserRepository
)  {
     suspend fun execute(request: UpdateProfileRequest): Resource<UserProfileDomainEntity> = repo.updateProfile(request)
}