package com.f19.local.di

import CallLogLocalRepositoryImpl
import android.content.Context
import com.f19.local.dao.ApiPhoneCacheDAO
import com.f19.local.dao.BlockByCountryDAO
import com.f19.local.dao.BlockBySerialDAO
import com.f19.local.dao.BlockContactBasicDAO
import com.f19.local.dao.BlockContactMaxDAO
import com.f19.local.dao.BlockContactOffDAO
import com.f19.local.dao.CallLogDao
import com.f19.local.dao.ContactVloBlockDAO
import com.f19.local.dao.FavoriteContactDAO
import com.f19.local.dao.ProfileDao
import com.f19.local.repository.ApiPhoneCacheLocalRepository
import com.f19.local.repository.BlockByCountryLocalRepository
import com.f19.local.repository.BlockBySerialLocalRepository
import com.f19.local.repository.BlockContactOffRepository
import com.f19.local.repository.CallLogLocalRepository
import com.f19.local.repository.CallLogRepository
import com.f19.local.repository.ContactVloBlockRepository
import com.f19.local.repository.FavoriteContactLocalRepository
import com.f19.local.repository.ProfileLocalRepository
import com.f19.local.repository.SettingLocalRepository
import com.f19.local.repository.impl.ApiPhoneCacheLocalRepositoryImpl
import com.f19.local.repository.impl.BlockByCountryLocalRepositoryImpl
import com.f19.local.repository.impl.BlockBySerialLocalRepositoryImpl
import com.f19.local.repository.impl.BlockContactOffRepositoryImpl
import com.f19.local.repository.impl.ContactVloBlockRepositoryImpl
import com.f19.local.repository.impl.FavoriteContactLocalRepositoryImpl
import com.f19.local.repository.impl.ProfileLocalRepositoryImpl
import com.f19.local.repository.impl.SettingLocalRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object LocalRepoModule {

    @Provides
    @Singleton
    fun provideSettingLocalRepository(@ApplicationContext context: Context): SettingLocalRepository {
        return SettingLocalRepositoryImpl(context)
    }

    @Provides
    @Singleton
    fun provideBlockContactOffRepository(blockContactOffDAO: BlockContactOffDAO): BlockContactOffRepository {
        return BlockContactOffRepositoryImpl(blockContactOffDAO)
    }

//    @Provides
//    @Singleton
//    fun provideBlockContactBasicRepository(blockContactBasicDAO: BlockContactBasicDAO): BlockContactBasicRepository {
//        return BlockContactBasicRepositoryImpl(blockContactBasicDAO)
//    }
//
//    @Provides
//    @Singleton
//    fun provideBlockContactMaxRepository(blockContactMaxDAO: BlockContactMaxDAO): BlockContactMaxRepository {
//        return BlockContactMaxRepositoryImpl(blockContactMaxDAO)
//    }
    
    @Provides
    @Singleton
    fun provideContactVloBlockRepository(contactVloBlockDAO: ContactVloBlockDAO): ContactVloBlockRepository {
        return ContactVloBlockRepositoryImpl(contactVloBlockDAO)
    }
    
    @Provides
    @Singleton
    fun provideFavoriteContactLocalRepository(
        favoriteContactDAO: FavoriteContactDAO,
        @ApplicationContext context: Context
    ): FavoriteContactLocalRepository {
        return FavoriteContactLocalRepositoryImpl(favoriteContactDAO, context)
    }


    @Provides
    @Singleton
    fun provideCallLogLocalRepository(callLogDao: CallLogDao): CallLogLocalRepository {
        return CallLogLocalRepositoryImpl(callLogDao)
    }

    @Provides
    @Singleton
    fun provideCallLogRepository(@ApplicationContext context: Context): CallLogRepository {
        return CallLogRepository(context.applicationContext as android.app.Application)
    }

    @Provides
    @Singleton
    fun provideProfileLocalRepository(profileDao: ProfileDao): ProfileLocalRepository {
        return ProfileLocalRepositoryImpl(profileDao)
    }

    @Provides
    @Singleton
    fun providBlockBySerialLocalRepository(blockBySerialDAO: BlockBySerialDAO): BlockBySerialLocalRepository {
        return BlockBySerialLocalRepositoryImpl(blockBySerialDAO)
    }

    @Provides
    @Singleton
    fun provideBlockByCountryLocalRepository(blockByCountryDAO: BlockByCountryDAO): BlockByCountryLocalRepository {
        return BlockByCountryLocalRepositoryImpl(blockByCountryDAO)
    }

    @Provides
    @Singleton
    fun provideApiPhoneCacheLocalRepository(apiPhoneCacheDAO: ApiPhoneCacheDAO): ApiPhoneCacheLocalRepository {
        return ApiPhoneCacheLocalRepositoryImpl(apiPhoneCacheDAO)
    }
}