package com.f19.domain.usecase.search.impl

import com.f19.remote.search.SearchRepository
import javax.inject.Inject

class RejectContactRequestUseCase @Inject constructor(
    private val repo: SearchRepository,
) {
    suspend operator fun invoke(requestId: String) = repo.rejectContactRequest(requestId)
}
