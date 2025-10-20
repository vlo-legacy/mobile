package com.f19.remote.di

import com.f19.network.api.BankReportApi
import com.f19.network.api.CallApi
import com.f19.network.api.ContactVloApi
import com.f19.remote.bankReport.BankReportRepository
import com.f19.remote.bankReport.BankReportRepositoryImpl
import com.f19.remote.call.CallRepository
import com.f19.remote.call.impl.CallRepositoryImpl
import com.f19.remote.repository.ContactVloRepository
import com.f19.remote.repository.impl.ContactVloRepositoryImpl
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
    fun provideCallRepository(callApi: CallApi): CallRepository {
        return CallRepositoryImpl(callApi)
    }

    @Provides
    @Singleton
    fun provideContactVloRepository(contactVloApi: ContactVloApi): ContactVloRepository {
        return ContactVloRepositoryImpl(contactVloApi)
    }

    @Provides
    @Singleton
    fun provideBankReportRepository(bankReportApi: BankReportApi): BankReportRepository {
        return BankReportRepositoryImpl(bankReportApi)
    }
}
