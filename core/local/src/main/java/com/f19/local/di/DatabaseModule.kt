package com.f19.local.di

import android.content.Context
import androidx.room.Room
import com.f19.local.dao.BlockContactDatabase
import com.f19.local.dao.ContactVloBlockDatabase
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
        return Room.databaseBuilder(
            context,
            BlockContactDatabase::class.java,
            "block_contact_database.db"
        ).build()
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
}