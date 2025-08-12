package com.f19.domain.usecase.contact

import com.f19.model.response.GetContactsStatusResponse

interface GetContactsStatusUseCase {
    suspend fun execute(): Result<GetContactsStatusResponse>
}
