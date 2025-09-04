package com.f19.domain.usecase.search.impl

import com.f19.remote.search.SearchRepository
import javax.inject.Inject

class GetContactHistoryRequestUseCase @Inject constructor(
    private val repo: SearchRepository,
) {
    suspend operator fun invoke(page: Int, size: Int) = repo.getContactHistoryRequest(page, size)
}
