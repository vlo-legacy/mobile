package com.f19.domain.usecase.call.impl

import com.f19.remote.call.CallRepository
import javax.inject.Inject

class DeleteBlockBySerialPhoneNumberUseCase @Inject constructor(
    private val repo: CallRepository,
) {
    suspend operator fun invoke(serialId: String) = repo.deleteBlockBySerialPhoneNumber(serialId)
}
