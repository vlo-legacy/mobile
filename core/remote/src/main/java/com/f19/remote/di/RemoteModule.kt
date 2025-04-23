package com.f19.remote.di

import com.f19.network.api.QuoteApi
import com.f19.remote.quote.QuoteRepository
import com.f19.remote.quote.impl.QuoteRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RemoteModule {

    @Provides
    @Singleton
    fun provideQuoteRepository(quoteApi: QuoteApi): QuoteRepository {
        return QuoteRepositoryImpl(quoteApi)
    }
}
