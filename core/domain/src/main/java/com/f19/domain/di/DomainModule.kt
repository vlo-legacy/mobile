package com.f19.domain.di

import com.f19.domain.usecase.quote.GetQuotesUseCase
import com.f19.domain.usecase.quote.impl.GetQuotesUseCaseImpl
import com.f19.domain.usecase.settings.GetConfigUseCase
import com.f19.domain.usecase.settings.SetConfigUseCase
import com.f19.domain.usecase.settings.impl.GetConfigUseCaseImpl
import com.f19.domain.usecase.settings.impl.SetConfigUseCaseImpl
import com.f19.domain.usecase.user.CheckPhoneUseCase
import com.f19.domain.usecase.user.CreateRegistrationFlowUseCase
import com.f19.domain.usecase.user.CreateLoginFlowUseCase
import com.f19.domain.usecase.user.CreateNameUseCase
import com.f19.domain.usecase.user.GetCountryUseCase
import com.f19.domain.usecase.user.RegisterUseCase
import com.f19.domain.usecase.user.ResendOtpUseCase
import com.f19.domain.usecase.user.SubmitLoginFlowUseCase
import com.f19.domain.usecase.user.UpdateRegistrationFlowUseCase
import com.f19.domain.usecase.user.VerifyOtpUseCase
import com.f19.domain.usecase.user.impl.CheckPhoneUseCaseImpl
import com.f19.domain.usecase.user.impl.CreateCreateRegistrationFlowUseCaseImpl
import com.f19.domain.usecase.user.impl.CreateLoginFlowUseCaseImpl
import com.f19.domain.usecase.user.impl.CreateNameUseCaseImpl
import com.f19.domain.usecase.user.impl.GetCountryUseCaseImpl
import com.f19.domain.usecase.user.impl.RegisterUseCaseImpl
import com.f19.domain.usecase.user.impl.ResendOtpUseCaseImpl
import com.f19.domain.usecase.user.impl.SubmitLoginFlowUseCaseImpl
import com.f19.domain.usecase.user.impl.UpdateRegistrationFlowUseCaseImpl
import com.f19.domain.usecase.user.impl.VerifyOtpUseCaseImpl
import com.f19.local.dao.UserSettingDAO
import com.f19.local.repository.QuoteLocalRepository
import com.f19.local.repository.SettingLocalRepository
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.local.repository.impl.UserSettingLocalRepositoryImpl
import com.f19.remote.quote.QuoteRepository
import com.f19.remote.user.UserRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DomainModule {
    @Provides
    @Singleton
    fun provideGetQuoteUseCase(
        quoteRepository: QuoteRepository,
        quoteLocalRepository: QuoteLocalRepository,
    ): GetQuotesUseCase {
        return GetQuotesUseCaseImpl(quoteRepository, quoteLocalRepository)
    }

    @Provides
    @Singleton
    fun provideGetConfigUseCase(
        settingLocalRepository: SettingLocalRepository
    ): GetConfigUseCase {
        return GetConfigUseCaseImpl(settingLocalRepository)
    }

    @Singleton
    @Provides
    fun provideVerifyOtpUseCase(
        userRepository: UserRepository,
        userSettingRepository: UserSettingLocalRepository
    ): VerifyOtpUseCase =
        VerifyOtpUseCaseImpl(userRepository, userSettingRepository)

    @Provides
    @Singleton
    fun provideSetConfigUseCase(
        settingLocalRepository: SettingLocalRepository,
        quoteLocalRepository: QuoteLocalRepository
    ): SetConfigUseCase {
        return SetConfigUseCaseImpl(settingLocalRepository, quoteLocalRepository)
    }

    @Singleton
    @Provides
    fun provideRegisterUseCase(
        userRepository: UserRepository
    ): RegisterUseCase =
        RegisterUseCaseImpl(userRepository)

    @Singleton
    @Provides
    fun provideCreateNameUseCase(
        userRepository: UserRepository,
    ): CreateNameUseCase =
        CreateNameUseCaseImpl(userRepository,)

    @Singleton
    @Provides
    fun provideResendOtpUseCase(
        userRepository: UserRepository
    ): ResendOtpUseCase =
        ResendOtpUseCaseImpl(userRepository)
    @Singleton
    @Provides
    fun provideCheckPhoneUseCase(
        userRepository: UserRepository,
    ): CheckPhoneUseCase =
        CheckPhoneUseCaseImpl(userRepository)
    @Singleton
    @Provides
    fun provideUserSettingRepository(
        userSettingDao: UserSettingDAO
    ): UserSettingLocalRepository =
        UserSettingLocalRepositoryImpl(userSettingDao)
    @Singleton
    @Provides
    fun provideGetCountryUseCase(
        userRepository: UserRepository,
    ): GetCountryUseCase =
        GetCountryUseCaseImpl(userRepository)
    @Singleton
    @Provides
    fun provideCreateLoginFlowUseCase(
        userRepository: UserRepository,
    ): CreateLoginFlowUseCase =
        CreateLoginFlowUseCaseImpl(userRepository)
    @Singleton
    @Provides
    fun provideCreateRegistrationFlowUseCase(
        userRepository: UserRepository,
    ): CreateRegistrationFlowUseCase =
        CreateCreateRegistrationFlowUseCaseImpl(userRepository)
    @Singleton
    @Provides
    fun provideSubmitLoginFlowUseCase(
        userRepository: UserRepository,
        userSettingRepository: UserSettingLocalRepository,
    ): SubmitLoginFlowUseCase =
        SubmitLoginFlowUseCaseImpl(userRepository,userSettingRepository)
    @Singleton
    @Provides
    fun provideUpdateRegistrationFlowUseCase(
        userSettingRepository: UserSettingLocalRepository,
        userRepository: UserRepository,
    ): UpdateRegistrationFlowUseCase =
        UpdateRegistrationFlowUseCaseImpl(userRepository,userSettingRepository)
}