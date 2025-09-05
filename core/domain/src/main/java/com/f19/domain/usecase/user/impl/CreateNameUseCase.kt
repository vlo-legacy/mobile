package com.f19.domain.usecase.user.impl

import com.f19.model.common.Resource
import com.f19.model.request.CreateNameRequest
import com.f19.model.response.CreateNameDomainEntity
import com.f19.remote.user.UserRepository
import javax.inject.Inject


class CreateNameUseCase @Inject constructor(
    private val repo: UserRepository,
)  {
    suspend fun execute(request: CreateNameRequest): Resource<CreateNameDomainEntity> = repo.createName(request)
}