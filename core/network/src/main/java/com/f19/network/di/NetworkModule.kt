package com.f19.network.di

import android.util.Log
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
import java.security.cert.X509Certificate
import javax.net.ssl.*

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
        return "https://api.vlo.mobi/"
    }

    @Singleton
    @Provides
    fun provideHttpClient(authInterceptor: AuthInterceptor,unauthorizedInterceptor: UnauthorizedInterceptor): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor { message ->
            Log.d("OkHttp", message)

        }.apply {
            level = HttpLoggingInterceptor.Level.BODY // Luôn log header và body
        }

        // Tạo TrustManager chấp nhận tất cả certificates (CHỈ CHO DEVELOPMENT)
        val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {}
            override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {}
            override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
        })

        // Tạo SSLContext với TrustManager
        val sslContext = SSLContext.getInstance("TLS")
        sslContext.init(null, trustAllCerts, java.security.SecureRandom())

        // Tạo HostnameVerifier chấp nhận tất cả hostnames
        val hostnameVerifier = HostnameVerifier { _, _ -> true }

        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor) // Log request/response
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .addInterceptor(unauthorizedInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
            .hostnameVerifier(hostnameVerifier)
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