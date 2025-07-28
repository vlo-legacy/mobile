package com.f19.domain.usecase.call

import com.f19.model.SerialType
import com.f19.model.response.BlockBySerialPhoneNumberResponse

interface BlockBySerialPhoneNumberUseCase {
    suspend fun execute(
        serialType: SerialType,
        phoneNumberValid: String
    ): Result<BlockBySerialPhoneNumberResponse>
} 