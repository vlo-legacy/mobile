package com.f19.domain.usecase.user.impl

import com.f19.model.common.Resource
import com.f19.model.response.SocialMediaDomainEntity
import com.f19.remote.user.UserRepository
import javax.inject.Inject

class GetSocialMediaUseCase @Inject constructor(
    private val repo: UserRepository
)  {
     suspend fun execute(): Resource<SocialMediaDomainEntity>  = repo.getSocialMedia()
}