package com.f19.domain.usecase.search

import com.f19.model.response.GetContactRequestResponse

interface GetContactRequestUseCase {
    suspend fun execute(page: Int, size: Int): Result<GetContactRequestResponse>
}
