package com.f19.domain.usecase.user.impl

import com.f19.model.common.Resource
import com.f19.model.common.map
import com.f19.model.response.BankListDataDomainEntity
import com.f19.model.response.GetListBankDomainEntity
import com.f19.remote.user.UserRepository
import javax.inject.Inject

class GetListBankUseCase @Inject constructor(
    private val repo: UserRepository
)  {
    suspend fun execute(page: Int, size: Int): Resource<GetListBankDomainEntity> = repo.getListBank(page,size)

    suspend fun getAllAvailableBank(): Resource<BankListDataDomainEntity> = repo.getListBank(0, 100).map { it.data ?: BankListDataDomainEntity() }
}