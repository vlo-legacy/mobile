package com.f19.domain.usecase.contact

import com.f19.model.request.SyncContactsRequest
import com.f19.model.response.SyncContactsResponse

interface SyncContactsUseCase {
    suspend fun execute(request: SyncContactsRequest): Result<SyncContactsResponse>
}
