package com.f19.domain.di

import com.f19.domain.usecase.contact.CreateFavoriteContactUseCase
import com.f19.domain.usecase.contact.CreateMultipleFavoriteContactsUseCase
import com.f19.domain.usecase.contact.CreatePhoneReportUseCase
import com.f19.domain.usecase.contact.GetFavoriteContactsUseCase
import com.f19.domain.usecase.contact.RemoveFavoriteContactUseCase
import com.f19.domain.usecase.contact.SyncContactsUseCase
import com.f19.domain.usecase.call.BlockBySerialPhoneNumberUseCase
import com.f19.domain.usecase.call.BlockCountriesUseCase
import com.f19.domain.usecase.call.DeleteBlockBySerialPhoneNumberUseCase
import com.f19.domain.usecase.call.DeleteBlockCountriesUseCase
//import com.f19.domain.usecase.call.GetAllProfilesFromLocalUseCase
import com.f19.domain.usecase.call.GetProfileByUserIdUseCase
import com.f19.domain.usecase.call.GetProfileFromLocalUseCase
import com.f19.domain.usecase.call.GetServerPublicKeyUseCase
import com.f19.domain.usecase.call.GetSpamListUseCase
import com.f19.domain.usecase.call.UpdateCallLogFromProfileUseCase
import com.f19.domain.usecase.call.ViewProfileUseCase
import com.f19.domain.usecase.contact.impl.CreateFavoriteContactImpl
import com.f19.domain.usecase.contact.impl.CreateMultipleFavoriteContactsImpl
import com.f19.domain.usecase.contact.impl.CreatePhoneReportUseCaseImpl
import com.f19.domain.usecase.contact.impl.GetFavoriteContactsImpl
import com.f19.domain.usecase.contact.impl.RemoveFavoriteContactImpl
import com.f19.domain.usecase.contact.impl.SyncContactsUseCaseImpl
import com.f19.domain.usecase.call.impl.BlockBySerialPhoneNumberImpl
import com.f19.domain.usecase.call.impl.BlockCountriesImpl
import com.f19.domain.usecase.call.impl.DeleteBlockBySerialPhoneNumberImpl
import com.f19.domain.usecase.call.impl.DeleteBlockCountriesImpl
//import com.f19.domain.usecase.call.impl.GetAllProfilesFromLocalUseCaseImpl
import com.f19.domain.usecase.call.impl.GetProfileByUserIdImpl
import com.f19.domain.usecase.call.impl.GetProfileFromLocalUseCaseImpl
import com.f19.domain.usecase.call.impl.GetServerPublicKeyImpl
import com.f19.domain.usecase.call.impl.GetSpamListImpl
import com.f19.domain.usecase.call.impl.UpdateCallLogFromProfileUseCaseImpl
import com.f19.domain.usecase.call.impl.ViewProfileImpl
import com.f19.domain.usecase.contact.GetBlockedContactsUseCase
import com.f19.domain.usecase.contact.impl.GetBlockedContactsImpl
import com.f19.domain.usecase.quote.GetQuotesUseCase
import com.f19.domain.usecase.quote.impl.GetQuotesUseCaseImpl
import com.f19.domain.usecase.search.GetSearchHistoriesUseCase
import com.f19.domain.usecase.search.GetProfileSearchHistoriesUseCase
import com.f19.domain.usecase.search.GetBankAccountSearchHistoriesUseCase
import com.f19.domain.usecase.search.GetPersonalTaxSearchHistoriesUseCase
import com.f19.domain.usecase.search.GetBusinessTaxSearchHistoriesUseCase
import com.f19.domain.usecase.search.GetHotlineSearchHistoriesUseCase
import com.f19.domain.usecase.search.SearchBankAccountUseCase
import com.f19.domain.usecase.search.SearchPhoneUseCase
import com.f19.domain.usecase.search.impl.GetSearchHistoriesUseCaseImpl
import com.f19.domain.usecase.search.impl.GetProfileSearchHistoriesUseCaseImpl
import com.f19.domain.usecase.search.impl.GetBankAccountSearchHistoriesUseCaseImpl
import com.f19.domain.usecase.search.impl.GetPersonalTaxSearchHistoriesUseCaseImpl
import com.f19.domain.usecase.search.impl.GetBusinessTaxSearchHistoriesUseCaseImpl
import com.f19.domain.usecase.search.impl.GetHotlineSearchHistoriesUseCaseImpl
import com.f19.domain.usecase.search.impl.SearchBankAccountUseCaseImpl
import com.f19.domain.usecase.search.impl.SearchPhoneUseCaseImpl
import com.f19.domain.usecase.search.SearchBusinessTaxUseCase
import com.f19.domain.usecase.search.SearchPersonalTaxUseCase
import com.f19.domain.usecase.search.GetPersonalTaxByIdUseCase
import com.f19.domain.usecase.search.GetBusinessTaxByIdUseCase
import com.f19.domain.usecase.search.impl.SearchBusinessTaxUseCaseImpl
import com.f19.domain.usecase.search.impl.SearchPersonalTaxUseCaseImpl
import com.f19.domain.usecase.search.impl.GetPersonalTaxByIdUseCaseImpl
import com.f19.domain.usecase.search.impl.GetBusinessTaxByIdUseCaseImpl
import com.f19.domain.usecase.settings.GetConfigUseCase
import com.f19.domain.usecase.settings.SetConfigUseCase
import com.f19.domain.usecase.settings.impl.GetConfigUseCaseImpl
import com.f19.domain.usecase.settings.impl.SetConfigUseCaseImpl
import com.f19.domain.usecase.user.AddItemListBankUseCase
import com.f19.domain.usecase.user.BlockSettingUseCase
import com.f19.domain.usecase.user.CheckPhoneUseCase
import com.f19.domain.usecase.user.CheckTokenUseCase
import com.f19.domain.usecase.user.CreateRegistrationFlowUseCase
import com.f19.domain.usecase.user.CreateLoginFlowUseCase
import com.f19.domain.usecase.user.CreateNameUseCase
import com.f19.domain.usecase.user.DeleteAccountUseCase
import com.f19.domain.usecase.user.DeleteItemBlackListUseCase
import com.f19.domain.usecase.user.EditItemListBankUseCase
import com.f19.domain.usecase.user.GetAboutUseCase
import com.f19.domain.usecase.user.GetBlackListUseCase
import com.f19.domain.usecase.user.GetCountryUseCase
import com.f19.domain.usecase.user.GetListBankUseCase
import com.f19.domain.usecase.user.GetProfileUseCase
import com.f19.domain.usecase.user.GetSearchedUsersUseCase
import com.f19.domain.usecase.user.impl.GetSearchedUsersUseCaseImpl
import com.f19.domain.usecase.user.GetSocialMediaUseCase
import com.f19.domain.usecase.user.GetViewedUsersUseCase
import com.f19.domain.usecase.user.NotificationUseCase
import com.f19.domain.usecase.user.SubmitLoginFlowUseCase
import com.f19.domain.usecase.user.UpdateAvatarUseCase
import com.f19.domain.usecase.user.UpdateBlockSettingUseCase
import com.f19.domain.usecase.user.UpdatePrivateModeUseCase
import com.f19.domain.usecase.user.UpdateProfileUseCase
import com.f19.domain.usecase.user.UpdateRegistrationFlowUseCase
import com.f19.domain.usecase.user.impl.AddItemListBankUseCaseImpl
import com.f19.domain.usecase.user.impl.BlockSettingUseCaseImpl
import com.f19.domain.usecase.user.impl.CheckPhoneUseCaseImpl
import com.f19.domain.usecase.user.impl.CheckTokenUseCaseImpl
import com.f19.domain.usecase.user.impl.CreateCreateRegistrationFlowUseCaseImpl
import com.f19.domain.usecase.user.impl.CreateLoginFlowUseCaseImpl
import com.f19.domain.usecase.user.impl.CreateNameUseCaseImpl
import com.f19.domain.usecase.user.impl.DeleteAccountUseCaseImpl
import com.f19.domain.usecase.user.impl.DeleteItemBlackListUseCaseImpl
import com.f19.domain.usecase.user.impl.EditItemListBankUseCaseImpl
import com.f19.domain.usecase.user.impl.GetAboutUseCaseImpl
import com.f19.domain.usecase.user.impl.GetBlackListUseCaseImpl
import com.f19.domain.usecase.user.impl.GetCountryUseCaseImpl
import com.f19.domain.usecase.user.impl.GetListBankUseCaseImpl
import com.f19.domain.usecase.user.impl.GetProfileUseCaseImpl
import com.f19.domain.usecase.user.impl.GetSocialMediaUseCaseImpl
import com.f19.domain.usecase.user.impl.GetViewedUsersUseCaseImpl
import com.f19.domain.usecase.user.impl.NotificationUseCaseImpl
import com.f19.domain.usecase.user.impl.SubmitLoginFlowUseCaseImpl
import com.f19.domain.usecase.user.impl.UpdateAvatarUseCaseImpl
import com.f19.domain.usecase.user.impl.UpdateBlockSettingUseCaseImpl
import com.f19.domain.usecase.user.impl.UpdatePrivateModeUseCaseImpl
import com.f19.domain.usecase.user.impl.UpdateProfileUseCaseImpl
import com.f19.domain.usecase.user.impl.UpdateRegistrationFlowUseCaseImpl
import com.f19.local.dao.UserSettingDAO
import com.f19.local.repository.BlockContactRepository
import com.f19.local.repository.ContactVloBlockRepository
import com.f19.local.repository.QuoteLocalRepository
import com.f19.local.repository.SettingLocalRepository
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.local.repository.impl.UserSettingLocalRepositoryImpl
import com.f19.remote.call.CallRepository
import com.f19.remote.quote.QuoteRepository
import com.f19.remote.search.SearchRepository
import com.f19.remote.user.UserRepository
import android.content.Context
import com.f19.remote.repository.ContactVloRepository
import com.f19.domain.usecase.contact.GetPhoneReportCountUseCase
import com.f19.domain.usecase.contact.impl.GetPhoneReportCountUseCaseImpl
import com.f19.domain.usecase.contact.GetPhoneReportsUseCase
import com.f19.domain.usecase.contact.impl.GetPhoneReportsUseCaseImpl
import com.f19.domain.usecase.contact.GetMyPhoneReportUseCase
import com.f19.domain.usecase.contact.SetGivenNameUseCase
import com.f19.domain.usecase.contact.impl.GetMyPhoneReportUseCaseImpl
import com.f19.domain.usecase.contact.impl.SetGivenNameUseCaseImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import com.f19.domain.repository.ContactRepository
import com.f19.local.repository.CallLogLocalRepository
import com.f19.local.repository.ProfileLocalRepository
import com.f19.domain.usecase.contact.CreateNotSpamFeedbackUseCase
import com.f19.domain.usecase.contact.GetContactsStatusUseCase
import com.f19.domain.usecase.contact.impl.CreateNotSpamFeedbackUseCaseImpl
import com.f19.domain.usecase.contact.impl.GetContactsStatusUseCaseImpl
import com.f19.domain.usecase.search.AcceptContactRequestUseCase
import com.f19.domain.usecase.search.CancelContactRequestUseCase
import com.f19.domain.usecase.search.CreateSearchHistoryUseCase
import com.f19.domain.usecase.search.GetContactHistoryRequestUseCase
import com.f19.domain.usecase.search.GetContactRequestUseCase
import com.f19.domain.usecase.search.GetProfilesBasicInfoUseCase
import com.f19.domain.usecase.search.RejectContactRequestUseCase
import com.f19.domain.usecase.search.SearchHotlineUseCase
import com.f19.domain.usecase.search.SendContactRequestUseCase
import com.f19.domain.usecase.search.impl.AcceptContactRequestUseCaseImpl
import com.f19.domain.usecase.search.impl.CancelContactRequestUseCaseImpl
import com.f19.domain.usecase.search.impl.CreateSearchHistoryUseCaseImpl
import com.f19.domain.usecase.search.impl.GetContactHistoryRequestUseCaseImpl
import com.f19.domain.usecase.search.impl.GetContactRequestUseCaseImpl
import com.f19.domain.usecase.search.impl.GetProfilesBasicInfoImpl
import com.f19.domain.usecase.search.impl.RejectContactRequestUseCaseImpl
import com.f19.domain.usecase.search.impl.SearchHotlineUseCaseImpl
import com.f19.domain.usecase.search.impl.SendContactRequestUseCaseImpl
import com.f19.domain.usecase.user.NotificationViewMeUseCase
import com.f19.domain.usecase.user.impl.NotificationViewMeUseCaseImpl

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
    fun provideCreateNameUseCase(
        userRepository: UserRepository,
    ): CreateNameUseCase =
        CreateNameUseCaseImpl(userRepository,)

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
    @Singleton
    @Provides
    fun provideBlockSettingUseCase(
        userRepository: UserRepository,
    ): BlockSettingUseCase =
        BlockSettingUseCaseImpl(userRepository)
    @Singleton
    @Provides
    fun provideUpdateBlockSettingUseCase(
        userRepository: UserRepository,
    ): UpdateBlockSettingUseCase =
        UpdateBlockSettingUseCaseImpl(userRepository)

    @Singleton
    @Provides
    fun provideGetFavoriteContactsUseCase(
        contactVloRepository: ContactVloRepository,
    ): GetFavoriteContactsUseCase =
        GetFavoriteContactsImpl(contactVloRepository)

    @Singleton
    @Provides
    fun provideCreateFavoriteContactUseCase(
        contactVloRepository: ContactVloRepository,
    ): CreateFavoriteContactUseCase =
        CreateFavoriteContactImpl(contactVloRepository)

    @Singleton
    @Provides
    fun provideCreateMultipleFavoriteContactsUseCase(
        contactVloRepository: ContactVloRepository,
    ): CreateMultipleFavoriteContactsUseCase =
        CreateMultipleFavoriteContactsImpl(contactVloRepository)

    @Singleton
    @Provides
    fun provideRemoveFavoriteContactUseCase(
        contactVloRepository: ContactVloRepository,
    ): RemoveFavoriteContactUseCase =
        RemoveFavoriteContactImpl(contactVloRepository)

    @Singleton
    @Provides
    fun provideGetServerPublicKeyUseCase(
        callRepository: CallRepository,
    ): GetServerPublicKeyUseCase =
        GetServerPublicKeyImpl(callRepository)

    @Singleton
    @Provides
    fun provideGetSpamListUseCase(
        callRepository: CallRepository,
        blockContactRepository: BlockContactRepository
    ): GetSpamListUseCase =
        GetSpamListImpl(callRepository,blockContactRepository)

    @Singleton
    @Provides
    fun provideGetProfileUseCase(
        userRepository: UserRepository,
    ): GetProfileUseCase =
        GetProfileUseCaseImpl(userRepository)
    @Singleton
    @Provides
    fun provideUpdateProfileUseCase(
        userRepository: UserRepository,
    ): UpdateProfileUseCase =
        UpdateProfileUseCaseImpl(userRepository)
    @Singleton
    @Provides
    fun provideGetSocialMediaUseCase(
        userRepository: UserRepository,
    ): GetSocialMediaUseCase =
        GetSocialMediaUseCaseImpl(userRepository)
    @Singleton
    @Provides
    fun provideUpdateAvatarUseCase(
        userRepository: UserRepository,
    ): UpdateAvatarUseCase =
        UpdateAvatarUseCaseImpl(userRepository)
    @Singleton
    @Provides
    fun provideUpdatePrivateModeUseCase(
        userRepository: UserRepository,
    ): UpdatePrivateModeUseCase =
        UpdatePrivateModeUseCaseImpl(userRepository)
    @Singleton
    @Provides
    fun provideGetViewedUsersUseCase(
        userRepository: UserRepository,
    ): GetViewedUsersUseCase =
        GetViewedUsersUseCaseImpl(userRepository)
    @Singleton
    @Provides
    fun provideGetSearchedUsersUseCase(
        userRepository: UserRepository,
    ): GetSearchedUsersUseCase =
        GetSearchedUsersUseCaseImpl(userRepository)
    @Singleton
    @Provides
    fun provideViewProfileUseCase(
        callRepository: CallRepository,
        profileLocalRepository: ProfileLocalRepository,
        updateCallLogFromProfileUseCase: UpdateCallLogFromProfileUseCase,
    ): ViewProfileUseCase =
        ViewProfileImpl(callRepository, profileLocalRepository, updateCallLogFromProfileUseCase)

    @Singleton
    @Provides
    fun provideBlockBySerialPhoneNumberUseCase(
        callRepository: CallRepository,
    ): BlockBySerialPhoneNumberUseCase =
        BlockBySerialPhoneNumberImpl(callRepository)

    @Singleton
    @Provides
    fun provideBlockCountriesUseCase(
        callRepository: CallRepository,
    ): BlockCountriesUseCase =
        BlockCountriesImpl(callRepository)

    @Singleton
    @Provides
    fun provideDeleteBlockCountriesUseCase(
        callRepository: CallRepository,
    ): DeleteBlockCountriesUseCase =
        DeleteBlockCountriesImpl(callRepository)

    @Singleton
    @Provides
    fun provideDeleteBlockBySerialPhoneNumberUseCase(
        callRepository: CallRepository,
    ): DeleteBlockBySerialPhoneNumberUseCase =
        DeleteBlockBySerialPhoneNumberImpl(callRepository)

    @Singleton
    @Provides
    fun provideGetProfileByUserIdUseCase(
        callRepository: CallRepository,
    ): GetProfileByUserIdUseCase =
        GetProfileByUserIdImpl(callRepository)
    @Singleton
    @Provides
    fun provideBlackListUseCase(
        userRepository: UserRepository,
    ): GetBlackListUseCase =
        GetBlackListUseCaseImpl(userRepository)
    @Singleton
    @Provides
    fun provideDeleteItemBlackListUseCase(
        userRepository: UserRepository,
    ): DeleteItemBlackListUseCase =
        DeleteItemBlackListUseCaseImpl(userRepository)
    @Singleton
    @Provides
    fun provideGetListBankUseCase(
        userRepository: UserRepository,
    ): GetListBankUseCase =
        GetListBankUseCaseImpl(userRepository)
    @Singleton
    @Provides
    fun provideEditItemListBankUseCase(
        userRepository: UserRepository,
    ): EditItemListBankUseCase =
        EditItemListBankUseCaseImpl(userRepository)
    @Singleton
    @Provides
    fun provideAddItemListBankUseCase(
        userRepository: UserRepository,
    ): AddItemListBankUseCase =
        AddItemListBankUseCaseImpl(userRepository)
    //search
    @Singleton
    @Provides
    fun provideSearchPhoneUseCase(
        searchRepository: SearchRepository,
    ): SearchPhoneUseCase =
        SearchPhoneUseCaseImpl(searchRepository)

    @Singleton
    @Provides
    fun provideSearchBankAccountUseCase(
        searchRepository: SearchRepository,
    ): SearchBankAccountUseCase =
        SearchBankAccountUseCaseImpl(searchRepository)

    @Singleton
    @Provides
    fun provideGetBlockedContactsUseCase(
        @ApplicationContext context: Context,
        contactVloRepository: ContactVloRepository,
        contactVloBlockRepository: ContactVloBlockRepository
    ): GetBlockedContactsUseCase =
        GetBlockedContactsImpl(context, contactVloRepository, contactVloBlockRepository)

    @Singleton
    @Provides
    fun provideCheckTokenUseCase(
        userRepository: UserRepository,
    ): CheckTokenUseCase =
        CheckTokenUseCaseImpl(userRepository)
    @Singleton
    @Provides
    fun provideDeleteAccountUseCase(
        userRepository: UserRepository,
    ): DeleteAccountUseCase =
        DeleteAccountUseCaseImpl(userRepository)

    @Singleton
    @Provides
    fun provideGetSearchHistoriesUseCase(
        searchRepository: SearchRepository,
    ): GetSearchHistoriesUseCase =
        GetSearchHistoriesUseCaseImpl(searchRepository)

    @Singleton
    @Provides
    fun provideGetProfileSearchHistoriesUseCase(
        searchRepository: SearchRepository,
    ): GetProfileSearchHistoriesUseCase =
        GetProfileSearchHistoriesUseCaseImpl(searchRepository)

    @Singleton
    @Provides
    fun provideGetBankAccountSearchHistoriesUseCase(
        searchRepository: SearchRepository,
    ): GetBankAccountSearchHistoriesUseCase =
        GetBankAccountSearchHistoriesUseCaseImpl(searchRepository)

    @Singleton
    @Provides
    fun provideGetPersonalTaxSearchHistoriesUseCase(
        searchRepository: SearchRepository,
    ): GetPersonalTaxSearchHistoriesUseCase =
        GetPersonalTaxSearchHistoriesUseCaseImpl(searchRepository)

    @Singleton
    @Provides
    fun provideGetBusinessTaxSearchHistoriesUseCase(
        searchRepository: SearchRepository,
    ): GetBusinessTaxSearchHistoriesUseCase =
        GetBusinessTaxSearchHistoriesUseCaseImpl(searchRepository)

    @Singleton
    @Provides
    fun provideGetHotlineSearchHistoriesUseCase(
        searchRepository: SearchRepository,
    ): GetHotlineSearchHistoriesUseCase =
        GetHotlineSearchHistoriesUseCaseImpl(searchRepository)

    @Singleton
    @Provides
    fun provideSearchBusinessTaxUseCase(
        searchRepository: SearchRepository,
    ): SearchBusinessTaxUseCase =
        SearchBusinessTaxUseCaseImpl(searchRepository)

    @Singleton
    @Provides
    fun provideSearchPersonalTaxUseCase(
        searchRepository: SearchRepository,
    ): SearchPersonalTaxUseCase =
        SearchPersonalTaxUseCaseImpl(searchRepository)

    @Singleton
    @Provides
    fun provideGetPersonalTaxByIdUseCase(
        searchRepository: SearchRepository,
    ): GetPersonalTaxByIdUseCase =
        GetPersonalTaxByIdUseCaseImpl(searchRepository)

    @Singleton
    @Provides
    fun provideGetBusinessTaxByIdUseCase(
        searchRepository: SearchRepository,
    ): GetBusinessTaxByIdUseCase =
        GetBusinessTaxByIdUseCaseImpl(searchRepository)
    @Singleton
    @Provides
    fun provideGetContactHistoryRequestUseCase(
        searchRepository: SearchRepository,
    ): GetContactHistoryRequestUseCase =
        GetContactHistoryRequestUseCaseImpl(searchRepository)
    @Singleton
    @Provides
    fun provideNotificationUseCase(
        userRepository: UserRepository,
    ): NotificationUseCase =
        NotificationUseCaseImpl(userRepository)
    @Singleton
    @Provides
    fun provideGetAboutUseCase(
        userRepository: UserRepository,
    ): GetAboutUseCase =
        GetAboutUseCaseImpl(userRepository)

    @Singleton
    @Provides
    fun provideCreatePhoneReportUseCase(
        contactVloRepository: ContactVloRepository,
    ): CreatePhoneReportUseCase =
        CreatePhoneReportUseCaseImpl(contactVloRepository)

    @Singleton
    @Provides
    fun provideGetPhoneReportCountUseCase(
        contactVloRepository: ContactVloRepository,
    ): GetPhoneReportCountUseCase =
        GetPhoneReportCountUseCaseImpl(contactVloRepository)

    @Singleton
    @Provides
    fun provideGetPhoneReportsUseCase(
        contactVloRepository: ContactVloRepository,
    ): GetPhoneReportsUseCase =
        GetPhoneReportsUseCaseImpl(contactVloRepository)

    @Singleton
    @Provides
    fun provideGetMyPhoneReportUseCase(
        contactVloRepository: ContactVloRepository,
    ): GetMyPhoneReportUseCase =
        GetMyPhoneReportUseCaseImpl(contactVloRepository)

    @Singleton
    @Provides
    fun provideSetGivenNameUseCase(
        contactVloRepository: ContactVloRepository,
    ): SetGivenNameUseCase =
        SetGivenNameUseCaseImpl(contactVloRepository)

    @Provides
    @Singleton
    fun provideContactRepository(
        @ApplicationContext context: Context
    ): ContactRepository {
        return ContactRepository(context)
    }

    @Singleton
    @Provides
    fun provideCreateNotSpamFeedbackUseCase(
        contactVloRepository: ContactVloRepository,
    ): CreateNotSpamFeedbackUseCase =
        CreateNotSpamFeedbackUseCaseImpl(contactVloRepository)

    @Singleton
    @Provides
    fun provideSyncContactsUseCase(
        contactVloRepository: ContactVloRepository,
    ): SyncContactsUseCase =
        SyncContactsUseCaseImpl(contactVloRepository)

    @Singleton
    @Provides
    fun provideGetContactsStatusUseCase(
        contactVloRepository: ContactVloRepository,
    ): GetContactsStatusUseCase =
        GetContactsStatusUseCaseImpl(contactVloRepository)

    @Singleton
    @Provides
    fun provideSearchHotlineUseCase(
        searchRepository: SearchRepository,
    ): SearchHotlineUseCase =
        SearchHotlineUseCaseImpl(searchRepository)

    @Singleton
    @Provides
    fun provideCreateSearchHistoryUseCase(
        searchRepository: SearchRepository,
    ): CreateSearchHistoryUseCase =
        CreateSearchHistoryUseCaseImpl(searchRepository)

    @Singleton
    @Provides
    fun provideGetContactRequestUseCase(
        searchRepository: SearchRepository,
    ): GetContactRequestUseCase =
        GetContactRequestUseCaseImpl(searchRepository)

    @Singleton
    @Provides
    fun provideSendContactRequestUseCase(
        searchRepository: SearchRepository,
    ): SendContactRequestUseCase =
        SendContactRequestUseCaseImpl(searchRepository)

    @Singleton
    @Provides
    fun provideCancelContactRequestUseCase(
        searchRepository: SearchRepository,
    ): CancelContactRequestUseCase =
        CancelContactRequestUseCaseImpl(searchRepository)

    @Singleton
    @Provides
    fun provideRejectContactRequestUseCase(
        searchRepository: SearchRepository,
    ): RejectContactRequestUseCase =
        RejectContactRequestUseCaseImpl(searchRepository)

    @Singleton
    @Provides
    fun provideAcceptContactRequestUseCase(
        searchRepository: SearchRepository,
    ): AcceptContactRequestUseCase =
        AcceptContactRequestUseCaseImpl(searchRepository)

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
    fun provideNotificationViewMeUseCase(
        userRepository: UserRepository,
    ): NotificationViewMeUseCase =
        NotificationViewMeUseCaseImpl(userRepository)
    @Singleton
    @Provides
    fun provideGetProfilesBasicInfoUseCase(
        searchRepository: SearchRepository,
    ): GetProfilesBasicInfoUseCase =
        GetProfilesBasicInfoImpl(searchRepository)
}