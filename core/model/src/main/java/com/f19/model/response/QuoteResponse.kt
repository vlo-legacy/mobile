package com.f19.model.response

import com.f19.model.Quote

data class QuoteResponse(
    val quotes: List<Quote>?
)