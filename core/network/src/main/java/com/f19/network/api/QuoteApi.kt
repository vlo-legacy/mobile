package com.f19.network.api

import com.f19.model.response.QuoteResponse
import retrofit2.http.GET

interface QuoteApi {
    @GET("quotes")
    suspend fun getQuotes(): QuoteResponse?
}