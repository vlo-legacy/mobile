package com.f19.network.di

import com.f19.network.api.BankReportApi
import com.f19.network.api.CallApi
import com.f19.network.api.ContactVloApi
import com.f19.network.api.QuoteApi
import com.f19.network.api.SearchApi
import com.f19.network.api.UserApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ApiModule {

    @Singleton
    @Provides
    fun provideQuoteApi(retrofit: Retrofit): QuoteApi {
        return retrofit.create(QuoteApi::class.java)
    }

    @Singleton
    @Provides
    fun provideUserApi(retrofit: Retrofit): UserApi {
        return retrofit.create(UserApi::class.java);
    }

    @Singleton
    @Provides
    fun provideCallApi(retrofit: Retrofit): CallApi {
        return retrofit.create(CallApi::class.java);
    }

    @Singleton
    @Provides
    fun provideSearchApi(retrofit: Retrofit): SearchApi {
        return retrofit.create(SearchApi::class.java);
    }

    @Singleton
    @Provides
    fun provideContactVloApi(retrofit: Retrofit): ContactVloApi {
        return retrofit.create(ContactVloApi::class.java);
    }

    @Singleton
    @Provides
    fun provideBankReportApi(retrofit: Retrofit): BankReportApi {
        return retrofit.create(BankReportApi::class.java)
    }
}