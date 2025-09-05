package com.f19.domain.usecase.user.impl

import com.f19.model.common.Resource
import com.f19.model.response.GetCountryDomainEntity
import com.f19.remote.user.UserRepository
import javax.inject.Inject

class GetCountryUseCase @Inject constructor(
    private val repo: UserRepository
) {
    suspend fun execute(): Resource<GetCountryDomainEntity> {
        return repo.getCountry()
    }
}