package com.f19.network.di

import android.util.Log
import com.f19.common.BuildConfig
import com.f19.common.navigation.NavControllerHolder
import com.f19.common.navigation.NavControllerProvider
import com.f19.network.api.AuthInterceptor
import com.f19.network.api.UnauthorizedInterceptor
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import okhttp3.logging.HttpLoggingInterceptor

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideNavControllerProvider(): NavControllerProvider {
        return NavControllerHolder
    }
    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .setLenient() // Cho phép parse JSON linh hoạt
            .create()
    }

    @Provides
    @Singleton
    fun provideBaseUrl(): String {
//        return "https://api.vlo.mobi/"
        return "https://api6-vlo.osdev.cloud/"
    }

    @Singleton
    @Provides
    fun provideHttpClient(authInterceptor: AuthInterceptor,unauthorizedInterceptor: UnauthorizedInterceptor): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor { message ->
            Log.d("OkHttp", message)

        }.apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        }

        return OkHttpClient.Builder()
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .addInterceptor(unauthorizedInterceptor)
            .addInterceptor(loggingInterceptor) // Log request/response
            .connectTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideConverterFactory(): GsonConverterFactory {
        return GsonConverterFactory.create()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        baseUrl: String,
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(ScalarsConverterFactory.create()) // Thêm converter cho String responses
            .addConverterFactory(gsonConverterFactory)
            .build()
    }
}