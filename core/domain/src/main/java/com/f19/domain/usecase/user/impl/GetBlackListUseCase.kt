package com.f19.domain.usecase.user.impl

import com.f19.model.common.Resource
import com.f19.model.response.BlackListDomainEntity
import com.f19.remote.user.UserRepository
import javax.inject.Inject

class GetBlackListUseCase @Inject constructor(
    private val repo: UserRepository
)  {
    suspend fun execute(page: Int, size: Int): Resource<BlackListDomainEntity> = repo.getBlackList(page,size)
}