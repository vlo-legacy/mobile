package com.f19.domain.usecase.user.impl

import com.f19.model.common.Resource
import com.f19.model.request.CheckPhoneRequest
import com.f19.model.response.CheckPhoneDomainEntity
import com.f19.remote.user.UserRepository
import javax.inject.Inject

class CheckPhoneUseCase @Inject constructor(
    private val repo: UserRepository
) {
    suspend fun execute(request: CheckPhoneRequest): Resource<CheckPhoneDomainEntity> {
        return repo.checkPhone(request)
    }
}