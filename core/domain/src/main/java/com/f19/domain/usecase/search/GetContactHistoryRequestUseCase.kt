package com.f19.domain.usecase.search

import com.f19.model.response.GetContactHistoryRequestResponse

interface GetContactHistoryRequestUseCase {
    suspend fun execute(page: Int, size: Int): Result<GetContactHistoryRequestResponse>
}
