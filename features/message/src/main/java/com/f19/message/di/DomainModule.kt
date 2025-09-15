package com.f19.message.di

import com.f19.domain.usecase.search.SearchSmsUseCase
import com.f19.message.domain.usecase.SearchSmsUseCaseIml
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DomainModule {

    @Binds
    @Singleton
    abstract fun bindSearchSmsUseCase(impl: SearchSmsUseCaseIml): SearchSmsUseCase
}