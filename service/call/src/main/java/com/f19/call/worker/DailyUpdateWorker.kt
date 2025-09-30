package com.f19.call.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.f19.call.worker.DailyUpdateManager
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject

@HiltWorker
class DailyUpdateWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface DailyUpdateWorkerEntryPoint {
        fun dailyUpdateManager(): DailyUpdateManager
    }

    private val dailyUpdateManager: DailyUpdateManager by lazy {
        EntryPointAccessors.fromApplication(
            applicationContext,
            DailyUpdateWorkerEntryPoint::class.java
        ).dailyUpdateManager()
    }

    companion object {
        private const val TAG = "DailyUpdateWorker"
        const val WORK_NAME = "daily_update_work"
    }

    override suspend fun doWork(): Result {
        return try {
            Log.d(TAG, "Daily update worker started")

            // Sử dụng injected DailyUpdateManager
            dailyUpdateManager.updateAllDatabases(applicationContext)

            Log.d(TAG, "Daily update worker completed successfully")
            Result.success()

        } catch (e: Exception) {
            Log.e(TAG, "Daily update worker failed", e)

            // Retry logic - thử lại tối đa 3 lần
            if (runAttemptCount < 3) {
                Log.d(TAG, "Retrying daily update (attempt ${runAttemptCount + 1}/3)")
                Result.retry()
            } else {
                Log.e(TAG, "Daily update failed after 3 attempts")
                Result.failure()
            }
        }
    }
}
