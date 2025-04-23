package com.f19.remote.quote.impl

import com.f19.model.Quote
import com.f19.network.api.QuoteApi
import com.f19.remote.quote.QuoteRepository
import javax.inject.Inject

class QuoteRepositoryImpl @Inject constructor(
    private val quoteApi: QuoteApi
) : QuoteRepository {
    override suspend fun getQuotes(): List<Quote> {
        return quoteApi.getQuotes()?.quotes ?: emptyList()
    }
}