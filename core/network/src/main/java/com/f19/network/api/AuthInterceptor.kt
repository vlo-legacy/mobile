package com.f19.network.api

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
        // Lấy sessionToken từ UserSettingLocalRepository (chạy đồng bộ trong runBlocking)
        val sessionToken = runBlocking {
            userSettingRepository.getUserSetting().firstOrNull()?.sessionToken
        }

        // Nếu sessionToken tồn tại, thêm header Authorization
        val newRequest = if (sessionToken != null) {
            request.newBuilder()
                .addHeader("Authorization", "Bearer $sessionToken")
                .build()
        } else {
            request // Giữ nguyên request nếu không có token
        }

        return chain.proceed(newRequest)
    }
}
