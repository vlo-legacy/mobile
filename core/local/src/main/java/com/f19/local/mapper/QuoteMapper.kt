package com.f19.local.mapper

import com.f19.local.model.QuoteEntity
import com.f19.model.Quote

fun QuoteEntity.toModel() = Quote(
    id = id,
    author = author,
//    quote = quote
)

fun Quote.toEntity() = QuoteEntity(
    id = id,
    author = author,
//    quote = quote
)