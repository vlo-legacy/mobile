package com.f19.domain.usecase.call

import com.f19.model.response.GetProfileByUserIdResponse

interface GetProfileByUserIdUseCase {
    suspend fun execute(userId: String): Result<GetProfileByUserIdResponse>
}
