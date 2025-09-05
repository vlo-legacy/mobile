package com.f19.domain.usecase.user.impl

import com.f19.model.common.Resource
import com.f19.remote.user.UserRepository
import javax.inject.Inject

class DeleteItemBlackListUseCase @Inject constructor(
    private val repo: UserRepository
)  {
    suspend fun execute(id: String) = repo.deleteItemBlackList(id)
}