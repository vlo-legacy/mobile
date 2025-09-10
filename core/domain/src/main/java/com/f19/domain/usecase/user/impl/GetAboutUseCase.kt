package com.f19.domain.usecase.user.impl

import com.f19.model.common.Resource
import com.f19.model.response.InputAbout
import com.f19.remote.user.UserRepository
import javax.inject.Inject

class GetAboutUseCase @Inject constructor(
    private val repo: UserRepository
)  {
    suspend fun execute(inputAbout: InputAbout,languageCode: String) = repo.getAbout(inputAbout,languageCode)
}