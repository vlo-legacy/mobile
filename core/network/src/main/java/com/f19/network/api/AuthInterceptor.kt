package com.f19.network.api

import android.util.Log
import com.f19.local.repository.UserSettingLocalRepository
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val userSettingRepository: UserSettingLocalRepository
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val sessionToken = runBlocking {
            userSettingRepository.getUserSetting().firstOrNull()?.sessionToken
        }
        Log.d("AuthInterceptor", "SessionToken: $sessionToken")
        val newRequest = if (sessionToken != null) {
            Log.d("AuthInterceptor", "Adding Authorization: Bearer $sessionToken")
            request.newBuilder()
                .addHeader("Authorization", "Bearer $sessionToken")
                .build()
        } else {
            Log.d("AuthInterceptor", "No sessionToken, skipping Authorization header")
            request
        }
        return chain.proceed(newRequest)
    }
}
