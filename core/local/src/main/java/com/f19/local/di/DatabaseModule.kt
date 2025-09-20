package com.f19.local.di

import android.content.Context
import android.content.SharedPreferences
import com.f19.local.dao.ApiPhoneCacheDAO
import com.f19.local.dao.ApiPhoneCacheDatabase
import com.f19.local.dao.BlockContactOffDatabase
import com.f19.local.dao.BlockByCountryDatabase
import com.f19.local.dao.BlockBySerialDatabase
import com.f19.local.dao.BlockContactBasicDatabase
import com.f19.local.dao.BlockContactMaxDatabase
import com.f19.local.dao.CallLogDatabase
import com.f19.local.dao.ContactVloBlockDatabase
import com.f19.local.dao.FavoriteContactDatabase
import com.f19.local.dao.ProfileDatabase
import com.f19.local.dao.UserSettingDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideSharedPreferences(
        @ApplicationContext context: Context
    ): SharedPreferences {
        return context.getSharedPreferences("Prefs", Context.MODE_PRIVATE)
    }

    @Provides
    @Singleton
    fun provideUserSettingDatabase(
        @ApplicationContext context: Context,
        sharedPreferences: SharedPreferences
    ): UserSettingDatabase {
//        return Room.databaseBuilder(
//            context,
//            UserSettingDatabase::class.java,
//            "user_setting_database"
//        ).build()
        return UserSettingDatabase.getInstance(context,sharedPreferences)
    }

    @Provides
    @Singleton
    fun provideApiPhoneCacheDatabase(
        @ApplicationContext context: Context,
        sharedPreferences: SharedPreferences
    ): ApiPhoneCacheDatabase {
//        return Room.databaseBuilder(
//            context,
//            UserSettingDatabase::class.java,
//            "user_setting_database"
//        ).build()
        return ApiPhoneCacheDatabase.getInstance(context,sharedPreferences)
    }

    @Provides
    @Singleton
    fun provideBlockContactOffDatabase(
        @ApplicationContext context: Context,
        sharedPreferences: SharedPreferences
    ): BlockContactOffDatabase {
        // For DI, we'll use the OFF protection level as default
        // The actual protection level will be determined at runtime through the extension property
        return BlockContactOffDatabase.getInstance(context, sharedPreferences)
    }

    @Provides
    @Singleton
    fun provideBlockContactBasicDatabase(
        @ApplicationContext context: Context,
        sharedPreferences: SharedPreferences
    ): BlockContactBasicDatabase {
        // For DI, we'll use the OFF protection level as default
        // The actual protection level will be determined at runtime through the extension property
        return BlockContactBasicDatabase.getInstance(context, sharedPreferences)
    }

    @Provides
    @Singleton
    fun provideBlockContactMaxDatabase(
        @ApplicationContext context: Context,
        sharedPreferences: SharedPreferences
    ): BlockContactMaxDatabase {
        // For DI, we'll use the OFF protection level as default
        // The actual protection level will be determined at runtime through the extension property
        return BlockContactMaxDatabase.getInstance(context, sharedPreferences)
    }

    @Provides
    @Singleton
    fun provideContactVloBlockDatabase(
        @ApplicationContext context: Context,
        sharedPreferences: SharedPreferences
    ): ContactVloBlockDatabase {
//        return Room.databaseBuilder(
//            context,
//            ContactVloBlockDatabase::class.java,
//            "contact_vlo_block_database.db"
//        ).build()
        return ContactVloBlockDatabase.getInstance(context,sharedPreferences)
    }

    @Provides
    @Singleton
    fun provideFavoriteContactDatabase(
        @ApplicationContext context: Context,
        sharedPreferences: SharedPreferences
    ): FavoriteContactDatabase {
        return FavoriteContactDatabase.getInstance(context,sharedPreferences)
    }

    @Provides
    @Singleton
    fun provideBlockBySerialDatabase(
        @ApplicationContext context: Context,
        sharedPreferences: SharedPreferences
    ): BlockBySerialDatabase {
        return BlockBySerialDatabase.getInstance(context,sharedPreferences)
    }

    @Provides
    @Singleton
    fun provideBlockByCountryDatabase(
        @ApplicationContext context: Context,
        sharedPreferences: SharedPreferences
    ): BlockByCountryDatabase {
//        return Room.databaseBuilder(
//            context,
//            BlockByCountryDatabase::class.java,
//            "block_by_country_database.db"
//        ).build()
        return BlockByCountryDatabase.getInstance(context,sharedPreferences)
    }

    @Provides
    @Singleton
    fun provideCallLogDatabase(
        @ApplicationContext context: Context,
        sharedPreferences: SharedPreferences
    ): CallLogDatabase {
        return CallLogDatabase.getInstance(context,sharedPreferences)
    }

    @Provides
    @Singleton
    fun provideProfileDatabase(
        @ApplicationContext context: Context,
        sharedPreferences: SharedPreferences
    ): ProfileDatabase {
//        return Room.databaseBuilder(
//            context,
//            ProfileDatabase::class.java,
//            "profile_cache_database.db"
//        ).build()

        return ProfileDatabase.getInstance(context,sharedPreferences)
    }

    @Provides
    @Singleton
    fun provideApiPhoneCacheDAO(apiPhoneCacheDatabase: ApiPhoneCacheDatabase): ApiPhoneCacheDAO {
        return apiPhoneCacheDatabase.apiPhoneCacheDAO()
    }
}