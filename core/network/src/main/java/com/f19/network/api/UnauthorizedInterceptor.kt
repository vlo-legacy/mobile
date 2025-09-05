package com.f19.network.api

import android.util.Log
import com.f19.local.repository.UserSettingLocalRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UnauthorizedInterceptor @Inject constructor(
    private val userSettingRepository: UserSettingLocalRepository,
) : Interceptor {

    private var hasRedirectedToLogin = false

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        if (response.code == 401 && !hasRedirectedToLogin) {
            hasRedirectedToLogin = true
            Log.d("UnauthorizedInterceptor", "Received 401, handling login failure")

            // Xóa session token
            CoroutineScope(Dispatchers.IO).launch {
                userSettingRepository.clearSessionToken()
            }

            // Hiển thị dialog
            SessionManager.notifyTokenExpired()
            return response
        }

        hasRedirectedToLogin = false
        return response
    }
}