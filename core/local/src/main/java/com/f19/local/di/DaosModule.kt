package com.f19.local.di

import com.f19.local.dao.BlockByCountryDAO
import com.f19.local.dao.BlockByCountryDatabase
import com.f19.local.dao.BlockBySerialDAO
import com.f19.local.dao.BlockBySerialDatabase
import com.f19.local.dao.BlockContactBasicDAO
import com.f19.local.dao.BlockContactBasicDatabase
import com.f19.local.dao.BlockContactMaxDAO
import com.f19.local.dao.BlockContactMaxDatabase
import com.f19.local.dao.BlockContactOffDAO
import com.f19.local.dao.BlockContactOffDatabase
import com.f19.local.dao.CallLogDao
import com.f19.local.dao.CallLogDatabase
import com.f19.local.dao.ContactVloBlockDAO
import com.f19.local.dao.ContactVloBlockDatabase
import com.f19.local.dao.FavoriteContactDAO
import com.f19.local.dao.FavoriteContactDatabase
import com.f19.local.dao.ProfileDao
import com.f19.local.dao.ProfileDatabase
import com.f19.local.dao.UserSettingDAO
import com.f19.local.dao.UserSettingDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DaosModule {
    @Provides
    @Singleton
    fun provideUserSettingDao(database: UserSettingDatabase): UserSettingDAO {
        return database.userSettingDao()
    }

    @Provides
    @Singleton
    fun provideBlockContactOffDAO(database: BlockContactOffDatabase): BlockContactOffDAO {
        return database.BlockContactOffDAO()
    }

    @Provides
    @Singleton
    fun provideBlockContactBasicDAO(database: BlockContactBasicDatabase): BlockContactBasicDAO {
        return database.BlockContactBasicDAO()
    }

    @Provides
    @Singleton
    fun provideBlockContactMaxDAO(database: BlockContactMaxDatabase): BlockContactMaxDAO {
        return database.BlockContactMaxDAO()
    }
    
    @Provides
    @Singleton
    fun provideContactVloBlockDAO(database: ContactVloBlockDatabase): ContactVloBlockDAO {
        return database.contactVloBlockDAO()
    }
    
    @Provides
    @Singleton
    fun provideBlockBySerialDAO(database: BlockBySerialDatabase): BlockBySerialDAO {
        return database.blockBySerialDAO()
    }
    
    @Provides
    @Singleton
    fun provideBlockByCountryDAO(database: BlockByCountryDatabase): BlockByCountryDAO {
        return database.blockByCountryDAO()
    }
    
    @Provides
    @Singleton
    fun provideFavoriteContactDAO(database: FavoriteContactDatabase): FavoriteContactDAO {
        return database.favoriteContactDAO()
    }

    @Provides
    @Singleton
    fun provideCallLogDao(database: CallLogDatabase): CallLogDao {
        return database.callLogDao()
    }

    @Provides
    @Singleton
    fun provideProfileDao(database: ProfileDatabase): ProfileDao {
        return database.profileDao()
    }
}