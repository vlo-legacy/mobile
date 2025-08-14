package com.f19.domain.usecase.contact

import com.f19.model.request.CreateNotSpamFeedbackRequest
import com.f19.model.response.CreateNotSpamFeedbackResponse

interface CreateNotSpamFeedbackUseCase {
    suspend fun execute(
        phone: String,
        request: CreateNotSpamFeedbackRequest
    ): Result<CreateNotSpamFeedbackResponse>
}
