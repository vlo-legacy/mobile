package com.f19.domain.usecase.call.impl

import com.f19.remote.call.CallRepository
import javax.inject.Inject

class GetBlockedCountriesUseCase @Inject constructor(
    private val repo: CallRepository,
) {
    suspend operator fun invoke(page: Int, size: Int) = repo.getBlockedCountries(page, size)
}
