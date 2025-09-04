package com.f19.domain.usecase.call.impl

import com.f19.model.SerialType
import com.f19.remote.call.CallRepository
import javax.inject.Inject

class BlockBySerialPhoneNumberUseCase @Inject constructor(
    private val repo: CallRepository,
) {
    suspend operator fun invoke(
        serialType: SerialType,
        phoneNumberValid: String,
    ) = repo.blockBySerialPhoneNumber(serialType, phoneNumberValid)
}