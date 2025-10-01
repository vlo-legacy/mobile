package com.f19.call.worker

import android.content.Context
import android.util.Log
import androidx.work.*
import com.f19.call.worker.DailyUpdateWorker
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DailyUpdateScheduler @Inject constructor() {

    companion object {
        private const val TAG = "DailyUpdateScheduler"
        private const val WORK_NAME = DailyUpdateWorker.WORK_NAME

        // Lên lịch chạy vào 2:00 AM hàng ngày
        private const val HOUR_OF_DAY = 2
        private const val MINUTE_OF_HOUR = 0
    }

    /**
     * Lên lịch cập nhật hàng ngày
     */
    fun scheduleDailyUpdate(context: Context) {
        try {
            val workManager = WorkManager.getInstance(context)

            // Hủy work cũ nếu có
//            workManager.cancelUniqueWork(WORK_NAME)

            // Tạo constraints cho work
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .setRequiresStorageNotLow(true)
                .build()

            // Tạo PeriodicWorkRequest để chạy hàng ngày
            val dailyUpdateWork = PeriodicWorkRequestBuilder<DailyUpdateWorker>(
//                24, TimeUnit.HOURS, // Chạy mỗi 24 giờ
//                1, TimeUnit.HOURS    // Flex interval: có thể chạy sớm muộn 1 giờ
                15,TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    WorkRequest.MIN_BACKOFF_MILLIS,
                    TimeUnit.MILLISECONDS
                )
                .addTag("daily_update")
                .addTag("database_sync")
                .build()

            // Enqueue work với tên unique
            workManager.enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.REPLACE, // Thay thế work cũ nếu có
                dailyUpdateWork
            )

            Log.d(TAG, "Daily update work scheduled successfully")

        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule daily update work", e)
        }
    }

    /**
     * Lên lịch cập nhật ngay lập tức (cho testing hoặc manual trigger)
     */
    fun scheduleImmediateUpdate(context: Context) {
        try {
            val workManager = WorkManager.getInstance(context)

            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.UNMETERED)
                .setRequiresBatteryNotLow(true)
                .setRequiresStorageNotLow(true)
                .build()

            val immediateUpdateWork = OneTimeWorkRequestBuilder<DailyUpdateWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    WorkRequest.MIN_BACKOFF_MILLIS,
                    TimeUnit.MILLISECONDS
                )
                .addTag("immediate_update")
                .addTag("database_sync")
                .build()

            workManager.enqueueUniqueWork(
                "immediate_update_work",
                ExistingWorkPolicy.REPLACE,
                immediateUpdateWork
            )

            getWorkStatus(context)

            Log.d(TAG, "Immediate update work scheduled successfully")

        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule immediate update work", e)
        }
    }

    /**
     * Hủy lịch cập nhật hàng ngày
     */
    fun cancelDailyUpdate(context: Context) {
        try {
            val workManager = WorkManager.getInstance(context)
            workManager.cancelUniqueWork(WORK_NAME)
            Log.d(TAG, "Daily update work cancelled")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to cancel daily update work", e)
        }
    }

    /**
     * Kiểm tra trạng thái của work
     */
    fun getWorkStatus(context: Context, workName: String = WORK_NAME): WorkInfo.State? {
        return try {
            val workManager = WorkManager.getInstance(context)
            val workInfos = workManager.getWorkInfosForUniqueWork(workName).get()

            if (workInfos.isNotEmpty()) {
                workInfos[0].state
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get work status", e)
            null
        }
    }

    /**
     * Lên lịch cập nhật với thời gian tùy chỉnh
     */
    fun scheduleCustomTimeUpdate(context: Context, hourOfDay: Int, minuteOfHour: Int) {
        try {
            val workManager = WorkManager.getInstance(context)

            // Hủy work cũ
            workManager.cancelUniqueWork(WORK_NAME)

            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .setRequiresStorageNotLow(true)
                .build()

            // Tính toán delay đến thời gian mong muốn
            val now = System.currentTimeMillis()
            val calendar = java.util.Calendar.getInstance()
            calendar.set(java.util.Calendar.HOUR_OF_DAY, hourOfDay)
            calendar.set(java.util.Calendar.MINUTE, minuteOfHour)
            calendar.set(java.util.Calendar.SECOND, 0)
            calendar.set(java.util.Calendar.MILLISECOND, 0)

            // Nếu thời gian đã qua trong ngày hôm nay, lên lịch cho ngày mai
            if (calendar.timeInMillis <= now) {
                calendar.add(java.util.Calendar.DAY_OF_MONTH, 1)
            }

            val delay = calendar.timeInMillis - now

            val customTimeWork = OneTimeWorkRequestBuilder<DailyUpdateWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    WorkRequest.MIN_BACKOFF_MILLIS,
                    TimeUnit.MILLISECONDS
                )
                .addTag("custom_time_update")
                .addTag("database_sync")
                .build()

            workManager.enqueueUniqueWork(
                "custom_time_update_work",
                ExistingWorkPolicy.REPLACE,
                customTimeWork
            )

            Log.d(TAG, "Custom time update work scheduled for ${hourOfDay}:${minuteOfHour.toString().padStart(2, '0')}")

        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule custom time update work", e)
        }
    }
}