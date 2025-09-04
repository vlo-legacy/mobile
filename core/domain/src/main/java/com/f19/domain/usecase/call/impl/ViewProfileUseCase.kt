package com.f19.domain.usecase.call.impl


import com.f19.remote.call.CallRepository
import javax.inject.Inject

class ViewProfileUseCase @Inject constructor(
    private val repo: CallRepository,
) {
    suspend operator fun invoke(phoneNumber: String, view: Boolean) = repo.viewProfile(phoneNumber, view)
}