package com.f19.local.di

import android.content.Context
import android.util.Log
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import com.f19.local.dao.BlockContactDatabase
import com.f19.local.dao.BlockByCountryDatabase
import com.f19.local.dao.BlockBySerialDatabase
import com.f19.local.dao.CallLogDatabase
import com.f19.local.dao.ContactVloBlockDatabase
import com.f19.local.dao.FavoriteContactDatabase
import com.f19.local.dao.ProfileDatabase
import com.f19.local.dao.QuoteDatabase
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
    fun provideDatabase(
        @ApplicationContext context: Context
    ): QuoteDatabase {
        return Room.databaseBuilder(
            context,
            QuoteDatabase::class.java,
            "quote_database"
        ).build()
    }
    @Provides
    @Singleton
    fun provideUserSettingDatabase(
        @ApplicationContext context: Context
    ): UserSettingDatabase {
        return Room.databaseBuilder(
            context,
            UserSettingDatabase::class.java,
            "user_setting_database"
        ).build()
    }
    @Provides
    @Singleton
    fun provideBlockContactDatabase(
        @ApplicationContext context: Context
    ): BlockContactDatabase {
        // For DI, we'll use the OFF protection level as default
        // The actual protection level will be determined at runtime through the extension property
        return BlockContactDatabase.getInstance(context, "OFF")
    }

    @Provides
    @Singleton
    fun provideContactVloBlockDatabase(
        @ApplicationContext context: Context
    ): ContactVloBlockDatabase {
        return Room.databaseBuilder(
            context,
            ContactVloBlockDatabase::class.java,
            "contact_vlo_block_database.db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideFavoriteContactDatabase(
        @ApplicationContext context: Context
    ): FavoriteContactDatabase {
        return FavoriteContactDatabase.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideBlockBySerialDatabase(
        @ApplicationContext context: Context
    ): BlockBySerialDatabase {
        return Room.databaseBuilder(
            context,
            BlockBySerialDatabase::class.java,
            "block_by_serial_database.db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideBlockByCountryDatabase(
        @ApplicationContext context: Context
    ): BlockByCountryDatabase {
        return Room.databaseBuilder(
            context,
            BlockByCountryDatabase::class.java,
            "block_by_country_database.db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideCallLogDatabase(
        @ApplicationContext context: Context
    ): CallLogDatabase {
        return Room.databaseBuilder(
            context,
            CallLogDatabase::class.java,
            "call_log_local_database.db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideProfileDatabase(
        @ApplicationContext context: Context
    ): ProfileDatabase {
//        return ProfileDatabase.getInstance(context)
        return Room.databaseBuilder(
            context,
            ProfileDatabase::class.java,
            "profile_cache_database.db"
        ).build()
    }
}