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
        val userSetting = runBlocking {
            userSettingRepository.getUserSetting().firstOrNull()
        }
        val sessionToken = userSetting?.sessionToken
//        val sessionToken = "ory_st_sgNEbieOCIZnUdbHlWb6dIXliqYyaVRs"
        val identityId = userSetting?.userId // 🔁 Giả sử bạn lưu userId là identityId

        Log.d("AuthInterceptor", "SessionToken: $sessionToken")
        Log.d("AuthInterceptor", "X-Identity-Id: $identityId")

        val newRequestBuilder = request.newBuilder()

        // Thêm Authorization nếu có
        if (!sessionToken.isNullOrBlank()) {
            newRequestBuilder.addHeader("Authorization", "Bearer $sessionToken")
        }

        // Thêm X-Identity-Id nếu có
        if (!identityId.isNullOrBlank()) {
            newRequestBuilder.addHeader("X-Identity-Id", identityId)
        }

        return chain.proceed(newRequestBuilder.build())
    }
}
