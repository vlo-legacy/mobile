package com.f19.domain.usecase.contact.impl

import com.f19.model.request.CreateNotSpamFeedbackRequest
import com.f19.model.response.CreateNotSpamFeedbackResponse
import com.f19.remote.repository.ContactVloRepository
import javax.inject.Inject


class CreateNotSpamFeedbackUseCase @Inject constructor(
    private val contactVloRepository: ContactVloRepository
)  {
    suspend fun execute(
        phone: String,
        request: CreateNotSpamFeedbackRequest
    )  = contactVloRepository.createNotSpamFeedback(phone, request)
}
