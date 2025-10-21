package com.f19.remote.di

import com.f19.remote.bankReport.BankReportRepository
import com.f19.remote.bankReport.BankReportRepositoryImpl
import com.f19.remote.call.CallRepository
import com.f19.remote.call.impl.CallRepositoryImpl
import com.f19.remote.repository.ContactVloRepository
import com.f19.remote.repository.impl.ContactVloRepositoryImpl
import com.f19.remote.search.SearchRepository
import com.f19.remote.search.impl.SearchRepositoryImpl
import com.f19.remote.user.UserRepository
import com.f19.remote.user.impl.UserRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository

    @Binds
    @Singleton
    abstract fun bindSearchRepository(impl: SearchRepositoryImpl): SearchRepository

    @Binds
    @Singleton
    abstract fun bindContactVloRepository(impl: ContactVloRepositoryImpl): ContactVloRepository

    @Binds
    @Singleton
    abstract fun bindCallRepository(impl: CallRepositoryImpl): CallRepository

    @Binds
    @Singleton
    abstract fun bindBankReportRepository(impl: BankReportRepositoryImpl): BankReportRepository
}