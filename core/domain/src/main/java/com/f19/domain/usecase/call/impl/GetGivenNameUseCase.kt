package com.f19.domain.usecase.call.impl

import com.f19.remote.call.CallRepository
import javax.inject.Inject

class GetGivenNameUseCase @Inject constructor(
    private val repo: CallRepository,
) {
    suspend operator fun invoke(phoneNumber: String) = repo.getGivenName(phoneNumber)
}
