package com.f19.domain.usecase.quote

import com.f19.model.Quote

interface GetQuotesUseCase {
    suspend fun getQuotes(isForceRefresh: Boolean): Result<List<Quote>?>
}