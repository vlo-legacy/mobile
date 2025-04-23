package com.f19.remote.quote

import com.f19.model.Quote

interface QuoteRepository {
    suspend fun getQuotes(): List<Quote>

}