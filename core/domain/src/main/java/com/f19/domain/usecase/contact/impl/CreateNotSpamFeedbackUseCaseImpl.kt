package com.f19.domain.usecase.contact.impl

import com.f19.model.request.CreateNotSpamFeedbackRequest
import com.f19.model.response.CreateNotSpamFeedbackResponse
import com.f19.domain.usecase.contact.CreateNotSpamFeedbackUseCase
import com.f19.remote.repository.ContactVloRepository

class CreateNotSpamFeedbackUseCaseImpl(
    private val contactVloRepository: ContactVloRepository
) : CreateNotSpamFeedbackUseCase {
    
    override suspend fun execute(
        phone: String,
        request: CreateNotSpamFeedbackRequest
    ): Result<CreateNotSpamFeedbackResponse> {
        return try {
            val response = contactVloRepository.createNotSpamFeedback(phone, request)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
