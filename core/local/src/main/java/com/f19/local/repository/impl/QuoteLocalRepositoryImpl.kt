package com.f19.local.repository.impl

import com.f19.local.dao.QuoteDAO
import com.f19.local.mapper.toEntity
import com.f19.local.mapper.toModel
import com.f19.local.repository.QuoteLocalRepository
import com.f19.model.Quote
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class QuoteLocalRepositoryImpl @Inject constructor(
    private val quote: QuoteDAO

) : QuoteLocalRepository {
    override suspend fun getAllQuotes(): Flow<List<Quote>?> {
        return quote.getQuotes().map { quoteList -> quoteList?.map { it.toModel() } }
    }

    override suspend fun saveQuotes(quotes: List<Quote>) {
        clearQuotes()
        quotes.forEach {
            quote.insertQuote(it.toEntity())
        }
    }

    override suspend fun clearCache() {
        clearQuotes()
    }

    override suspend fun clearQuotes() {
        quote.deleteAllQuotes()
    }
}