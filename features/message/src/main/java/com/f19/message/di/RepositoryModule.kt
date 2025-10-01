package com.f19.message.di

import com.f19.message.data.repository.BlockPhoneNumberRepositoryImpl
import com.f19.message.data.repository.MessageRepositoryImpl
import com.f19.message.data.repository.PINLockRepositoryImpl
import com.f19.message.domain.repository.BlockPhoneNumberRepository
import com.f19.message.domain.repository.MessageRepository
import com.f19.message.domain.repository.PINLockRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Singleton
    @Binds
    abstract fun bindMessageRepository(impl: MessageRepositoryImpl): MessageRepository

    @Singleton
    @Binds
    abstract fun bindBlockPhoneNumberRepository(impl: BlockPhoneNumberRepositoryImpl): BlockPhoneNumberRepository
}