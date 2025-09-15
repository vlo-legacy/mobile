package com.f19.message.di

import android.content.Context
import com.f19.message.data.local.datasource.MessageLocalDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LocalModule {
    @Singleton
    @Provides
    fun provideMessageLocalDataSource(@ApplicationContext context: Context): MessageLocalDataSource =
        MessageLocalDataSource(context = context)
}