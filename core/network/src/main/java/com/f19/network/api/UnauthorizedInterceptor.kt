package com.f19.network.api

import android.app.AlertDialog
import android.content.Context
import android.util.Log
import com.f19.common.constants.Destination
import com.f19.common.navigation.NavControllerProvider
import com.f19.local.repository.UserSettingLocalRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UnauthorizedInterceptor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userSettingRepository: UserSettingLocalRepository,
    private val navControllerProvider: NavControllerProvider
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
                userSettingRepository.clearUserSetting()
            }

            // Hiển thị dialog
            showLoginFailureDialog()

            return response
        }

        hasRedirectedToLogin = false
        return response
    }

    private fun showLoginFailureDialog() {
        (context as? androidx.activity.ComponentActivity)?.runOnUiThread {
            AlertDialog.Builder(context)
                .setTitle("Xác nhận")
                .setMessage("Phiên đăng nhập hết hạn. Vui lòng đăng nhập lại.")
                .setPositiveButton("OK") { dialog, _ ->
                    navControllerProvider.getNavController()?.let { navController ->
                        try {
                            navController.navigate(Destination.CheckPhone.path) {
                                popUpTo(navController.graph.startDestinationId) { inclusive = true }
                                launchSingleTop = true
                            }
                        } catch (e: Exception) {
                            Log.e("UnauthorizedInterceptor", "Navigation error: $e")
                        }
                    } ?: Log.e("UnauthorizedInterceptor", "NavController not available")
                    dialog.dismiss()
                }
                .setCancelable(false)
                .show()
        }
    }
}