package com.f19.local.repository

import com.f19.model.Quote
import kotlinx.coroutines.flow.Flow

interface QuoteLocalRepository {
    suspend fun getAllQuotes(): Flow<List<Quote>?>

    suspend fun saveQuotes(quotes: List<Quote>)

    suspend fun clearQuotes()

    suspend fun clearCache()
}