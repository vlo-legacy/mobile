package com.f19.domain.usecase.call.impl

import com.f19.model.common.Resource
import com.f19.model.response.NotSpamFeedbackDomainEntity
import com.f19.remote.call.CallRepository
import javax.inject.Inject

class GetNotSpamFeedbackUseCase @Inject constructor(
    private val repo: CallRepository,
) {
    suspend operator fun invoke(phoneNumber: String): Resource<NotSpamFeedbackDomainEntity> =
        repo.getNotSpamFeedback(phoneNumber)
}
