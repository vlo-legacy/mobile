package com.f19.network.di

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.network.okHttpClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Singleton

/**
 * Dagger Hilt module for GraphQL Apollo Client configuration
 *
 * This module provides the Apollo Client instance configured with:
 * - Base GraphQL endpoint URL
 * - OkHttp client (reuses existing interceptors for auth, logging, etc.)
 * - Normalized cache for efficient data management
 */
@Module
@InstallIn(SingletonComponent::class)
object GraphQLModule {
    /**
     * Provides Apollo Client instance configured for the VLO GraphQL API
     *
     * @param okHttpClient Reuses the existing OkHttp client with all configured interceptors:
     *                     - AuthInterceptor: Adds Bearer token to requests
     *                     - UnauthorizedInterceptor: Handles 401 responses
     *                     - HttpLoggingInterceptor: Logs requests/responses in debug mode
     * @param graphQLUrl The GraphQL endpoint URL
     * @return Configured ApolloClient instance
     *
     * Note: Currently uses the REST client's OkHttpClient to ensure consistent
     *       authentication and error handling during the migration period.
     *       After full migration, we can create a dedicated GraphQL-specific OkHttpClient.
     */
    @Provides
    @Singleton
    fun provideApolloClient(
        okHttpClient: OkHttpClient,
    ): ApolloClient {
        return ApolloClient.Builder()
            .serverUrl("")
            .okHttpClient(okHttpClient)
            .build()
    }
}