package com.f19.domain.di

import android.content.Context
import com.f19.domain.repository.ContactRepository
import com.f19.domain.usecase.call.GetProfileFromLocalUseCase
import com.f19.domain.usecase.call.GetSpamListUseCase
import com.f19.domain.usecase.call.UpdateCallLogFromProfileUseCase
import com.f19.domain.usecase.call.impl.GetProfileFromLocalUseCaseImpl
import com.f19.domain.usecase.call.impl.GetSpamListImpl
import com.f19.domain.usecase.call.impl.GetNotSpamFeedbackUseCase
import com.f19.domain.usecase.call.impl.UpdateCallLogFromProfileUseCaseImpl
import com.f19.domain.usecase.settings.GetConfigUseCase
import com.f19.domain.usecase.settings.SetConfigUseCase
import com.f19.domain.usecase.settings.impl.GetConfigUseCaseImpl
import com.f19.domain.usecase.settings.impl.SetConfigUseCaseImpl
import com.f19.local.dao.UserSettingDAO
import com.f19.local.repository.BlockContactOffRepository
import com.f19.local.repository.CallLogLocalRepository
import com.f19.local.repository.ProfileLocalRepository
import com.f19.local.repository.SettingLocalRepository
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.local.repository.impl.UserSettingLocalRepositoryImpl
import com.f19.remote.call.CallRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DomainModule {

    @Provides
    @Singleton
    fun provideGetConfigUseCase(
        settingLocalRepository: SettingLocalRepository,
    ): GetConfigUseCase {
        return GetConfigUseCaseImpl(settingLocalRepository)
    }

    @Provides
    @Singleton
    fun provideSettingConfigUseCase(
        settingLocalRepository: SettingLocalRepository,
    ): SetConfigUseCase {
        return SetConfigUseCaseImpl(settingLocalRepository)
    }

    @Singleton
    @Provides
    fun provideUserSettingRepository(
        userSettingDao: UserSettingDAO,
    ): UserSettingLocalRepository =
        UserSettingLocalRepositoryImpl(userSettingDao)

    @Singleton
    @Provides
    fun provideGetSpamListUseCase(
        callRepository: CallRepository,
    ): GetSpamListUseCase =
        GetSpamListImpl(callRepository)

    @Provides
    @Singleton
    fun provideContactRepository(
        @ApplicationContext context: Context,
    ): ContactRepository {
        return ContactRepository(context)
    }

    @Singleton
    @Provides
    fun provideGetProfileFromLocalUseCase(
        profileLocalRepository: ProfileLocalRepository,
    ): GetProfileFromLocalUseCase =
        GetProfileFromLocalUseCaseImpl(profileLocalRepository)

    @Singleton
    @Provides
    fun provideUpdateCallLogFromProfileUseCase(
        callLogLocalRepository: CallLogLocalRepository,
    ): UpdateCallLogFromProfileUseCase =
        UpdateCallLogFromProfileUseCaseImpl(callLogLocalRepository)

    @Singleton
    @Provides
    fun provideGetNotSpamFeedbackUseCase(
        callRepository: CallRepository,
    ): GetNotSpamFeedbackUseCase =
        GetNotSpamFeedbackUseCase(callRepository)

}