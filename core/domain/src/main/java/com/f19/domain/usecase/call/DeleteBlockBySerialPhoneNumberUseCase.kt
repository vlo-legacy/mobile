package com.f19.domain.usecase.call

import com.f19.model.response.DeleteBlockBySerialPhoneNumberResponse

interface DeleteBlockBySerialPhoneNumberUseCase {
    suspend fun execute(serialId: String): Result<DeleteBlockBySerialPhoneNumberResponse>
}
