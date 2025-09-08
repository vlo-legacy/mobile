package com.f19.domain.usecase.search.impl

import com.f19.remote.search.SearchRepository
import javax.inject.Inject

class DeleteSearchHistoryUseCase @Inject constructor(private val repository: SearchRepository) {
    suspend operator fun invoke() = repository.deleteAllSearchHistories()
}
