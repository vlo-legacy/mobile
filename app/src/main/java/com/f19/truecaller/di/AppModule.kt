package com.f19.truecaller.di

import android.content.Context
import com.f19.chat.conversation.manager.PinnedConversationManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideContext(@ApplicationContext context: Context): Context {
        return context
    }

    @Provides
    @Singleton
    fun providePinnedConversationManager(@ApplicationContext context: Context): PinnedConversationManager {
        return PinnedConversationManager(context)
    }
}