package com.f19.call.worker

import android.content.Context
import android.util.Log
import com.f19.call.worker.DailyUpdateScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Class để khởi tạo và quản lý việc lên lịch cập nhật dữ liệu hàng ngày
 */
@Singleton
class DailyUpdateInitializer @Inject constructor(
    @ApplicationContext private val context: Context,
    private val scheduler: DailyUpdateScheduler
) {

    companion object {
        private const val TAG = "DailyUpdateInitializer"
        private var isInitialized = false
    }

    /**
     * Khởi tạo lịch cập nhật hàng ngày
     * Nên gọi trong Application class hoặc MainActivity
     */
    fun initializeDailyUpdate() {
        if (isInitialized) {
            Log.d(TAG, "Daily update already initialized")
            return
        }

        try {
            scheduler.scheduleDailyUpdate(context)
            isInitialized = true

            Log.d(TAG, "Daily update initialized successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize daily update", e)
        }
    }

    /**
     * Trigger cập nhật ngay lập tức (cho testing hoặc manual update)
     */
    fun triggerImmediateUpdate() {
        try {
            scheduler.scheduleImmediateUpdate(context)
            Log.d(TAG, "Immediate update triggered")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to trigger immediate update", e)
        }
    }

    /**
     * Hủy lịch cập nhật hàng ngày
     */
    fun cancelDailyUpdate() {
        try {
            scheduler.cancelDailyUpdate(context)
            isInitialized = false
            Log.d(TAG, "Daily update cancelled")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to cancel daily update", e)
        }
    }

    /**
     * Kiểm tra trạng thái của work
     */
    fun getUpdateStatus(): String {
        return try {
            val status = scheduler.getWorkStatus(context)
            status?.toString() ?: "Unknown"
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get update status", e)
            "Error"
        }
    }
}
