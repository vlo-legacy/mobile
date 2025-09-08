package com.f19.domain.usecase.contact.impl

import com.f19.remote.repository.ContactVloRepository
import javax.inject.Inject

class RemoveFavoriteContactUseCase @Inject constructor(
    private val repo: ContactVloRepository
) {
    suspend fun execute(phone: String)= repo.removeFavoriteContact(phone)
} 