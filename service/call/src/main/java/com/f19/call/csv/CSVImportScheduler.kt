package com.f19.call.csv

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.work.*
import kotlinx.coroutines.guava.await
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manager để schedule CSV Import Worker chỉ chạy 1 lần sau khi user login
 */
@Singleton
class CSVImportScheduler @Inject constructor() {
    
    companion object {
        private const val TAG = "CSVImportScheduler"
        private const val WORK_NAME = "csv_import_one_time"
        private const val PREFS_NAME = "csv_import_scheduler"
        private const val KEY_IMPORT_TRIGGERED = "import_triggered"
        private const val KEY_USER_LOGIN_TIME = "user_login_time"
        private const val DELAY_AFTER_LOGIN_SECONDS = 5L // Delay 5 giây sau khi vào PhoneScreen
    }
    
    /**
     * Schedule CSV import chỉ 1 lần sau khi user login và vào PhoneScreen
     */
    fun scheduleCSVImportAfterLogin(context: Context) {
        val prefs = getPrefs(context)
        val isImportTriggered = prefs.getBoolean(KEY_IMPORT_TRIGGERED, false)
        
        if (isImportTriggered) {
            Log.d(TAG, "CSV import already triggered, skipping...")
            return
        }
        
        Log.d(TAG, "Scheduling CSV import after user login...")
        
        // Tạo constraints cho worker
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED) // Không cần network vì đọc từ assets
            .setRequiresBatteryNotLow(false) // Cho phép chạy khi pin yếu
            .setRequiresDeviceIdle(false) // Cho phép chạy khi device đang sử dụng
            .build()
        
        // Tạo OneTimeWorkRequest với delay
        val csvImportRequest = OneTimeWorkRequestBuilder<CSVImportWorker>()
            .setConstraints(constraints)
            .setInitialDelay(DELAY_AFTER_LOGIN_SECONDS, TimeUnit.SECONDS)
            .addTag("csv_import")
            .build()
        
        // Schedule work với REPLACE policy để tránh duplicate
        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                csvImportRequest
            )
        
        // Đánh dấu đã trigger
        prefs.edit()
            .putBoolean(KEY_IMPORT_TRIGGERED, true)
            .putLong(KEY_USER_LOGIN_TIME, System.currentTimeMillis())
            .apply()
        
        Log.d(TAG, "✅ CSV import scheduled successfully with ${DELAY_AFTER_LOGIN_SECONDS}s delay")
        
        // Observe work progress
        observeWorkProgress(context, csvImportRequest.id)
    }
    
    /**
     * Observe CSV import progress
     */
    private fun observeWorkProgress(context: Context, workId: java.util.UUID) {
        WorkManager.getInstance(context)
            .getWorkInfoByIdLiveData(workId)
            .observeForever { workInfo ->
                workInfo?.let {
                    when (it.state) {
                        WorkInfo.State.ENQUEUED -> {
                            Log.d(TAG, "CSV import work enqueued")
                        }
                        WorkInfo.State.RUNNING -> {
                            Log.d(TAG, "CSV import work running...")
                        }
                        WorkInfo.State.SUCCEEDED -> {
                            Log.d(TAG, "✅ CSV import work completed successfully")
                        }
                        WorkInfo.State.FAILED -> {
                            Log.e(TAG, "❌ CSV import work failed")
                            // Reset flag để có thể thử lại
                            resetImportFlag(context)
                        }
                        WorkInfo.State.CANCELLED -> {
                            Log.w(TAG, "CSV import work cancelled")
                        }
                        else -> {
                            Log.d(TAG, "CSV import work state: ${it.state}")
                        }
                    }
                }
            }
    }
    
    /**
     * Kiểm tra CSV import đã được trigger chưa
     */
    fun isCSVImportTriggered(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_IMPORT_TRIGGERED, false)
    }
    
    /**
     * Reset import flag để có thể trigger lại (dùng cho debug/testing)
     */
    fun resetImportFlag(context: Context) {
        getPrefs(context).edit()
            .putBoolean(KEY_IMPORT_TRIGGERED, false)
            .remove(KEY_USER_LOGIN_TIME)
            .apply()
        
        // Cancel work nếu đang chạy
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        
        Log.d(TAG, "CSV import flag reset")
    }
    
    /**
     * Lấy thời gian user login
     */
    fun getUserLoginTime(context: Context): Long {
        return getPrefs(context).getLong(KEY_USER_LOGIN_TIME, 0L)
    }
    
    /**
     * Force trigger CSV import (bỏ qua flag check)
     */
    fun forceScheduleCSVImport(context: Context) {
        Log.d(TAG, "Force scheduling CSV import...")
        
        // Reset flag trước
        resetImportFlag(context)
        
        // Schedule lại
        scheduleCSVImportAfterLogin(context)
    }
    
    /**
     * Kiểm tra work status
     */
//    fun getCSVImportWorkStatus(context: Context): WorkInfo.State? {
//        return try {
//            val workInfos = WorkManager.getInstance(context)
//                .getWorkInfosForUniqueWork(WORK_NAME)
//                .get()
//
//            workInfos.firstOrNull()?.state
//        } catch (e: Exception) {
//            Log.e(TAG, "Failed to get work status", e)
//            null
//        }
//    }

    suspend fun getCSVImportWorkStatus(context: Context): WorkInfo.State? {
        return try {
            val workInfos = WorkManager.getInstance(context)
                .getWorkInfosForUniqueWork(WORK_NAME)
                .await()
            workInfos.firstOrNull()?.state
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get work status", e)
            null
        }
    }
    
    /**
     * Get SharedPreferences
     */
    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
    
    /**
     * Get import summary cho debug
     */
    suspend fun getImportSummary(context: Context): String {
        val prefs = getPrefs(context)
        val isTriggered = prefs.getBoolean(KEY_IMPORT_TRIGGERED, false)
        val loginTime = prefs.getLong(KEY_USER_LOGIN_TIME, 0L)
        val workStatus = getCSVImportWorkStatus(context)
        
        return buildString {
            appendLine("CSV Import Status:")
            appendLine("- Triggered: $isTriggered")
            appendLine("- Login time: ${if (loginTime > 0) java.util.Date(loginTime) else "Not set"}")
            appendLine("- Work status: $workStatus")
        }
    }
}
