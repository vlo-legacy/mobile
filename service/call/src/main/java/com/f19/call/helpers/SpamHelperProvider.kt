package com.f19.call.helpers

import android.content.Context
import com.f19.domain.usecase.search.impl.SearchPhoneUseCase
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Provider để tạo SpamHelper với SearchPhoneUseCase cho các Service và BroadcastReceiver
 * không thể inject dependency trực tiếp
 */
object SpamHelperProvider {
    
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface SpamHelperEntryPoint {
        fun searchPhoneUseCase(): SearchPhoneUseCase
    }
    
    /**
     * Tạo SpamHelper với SearchPhoneUseCase từ Hilt DI
     * Sử dụng cho Service, BroadcastReceiver không thể inject dependency
     */
    fun createWithApi(context: Context): SpamHelper {
        return try {
            val entryPoint = EntryPointAccessors.fromApplication(
                context.applicationContext,
                SpamHelperEntryPoint::class.java
            )
            val searchPhoneUseCase = entryPoint.searchPhoneUseCase()
            SpamHelper(context, searchPhoneUseCase)
        } catch (e: Exception) {
            // Fallback về SpamHelper không có API nếu có lỗi DI
            android.util.Log.w("SpamHelperProvider", "Failed to get SearchPhoneUseCase, using fallback", e)
            SpamHelper(context, null)
        }
    }
    
    /**
     * Tạo SpamHelper không có API (cách cũ)
     */
    fun createWithoutApi(context: Context): SpamHelper {
        return SpamHelper(context, null)
    }
}
