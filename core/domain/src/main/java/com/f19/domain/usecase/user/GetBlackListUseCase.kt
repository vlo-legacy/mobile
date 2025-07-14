package com.f19.domain.usecase.user

import com.f19.model.response.BlackListResponse
import com.f19.model.response.ViewerResponse

interface GetBlackListUseCase {
    suspend fun execute(page: Int, size: Int): Result<BlackListResponse>
}