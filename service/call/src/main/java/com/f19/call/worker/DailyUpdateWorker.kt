package com.f19.call.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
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
            val prefs = applicationContext.getSharedPreferences("worker_prefs", Context.MODE_PRIVATE)
            val now = System.currentTimeMillis()
            val oneHourAgo = now - 60 * 60 * 1000

            // Đếm số tiến trình chạy trong 1h gần nhất
            val countLastHour = prefs.getStringSet("executions", mutableSetOf())!!
                .map { it.toLong() }
                .filter { it >= oneHourAgo }
                .size

            Log.d(TAG, "Số tiến trình đã: $countLastHour")
            // Sử dụng injected DailyUpdateManager
            dailyUpdateManager.updateAllDatabases(applicationContext)

            Log.d(TAG, "Daily update worker completed successfully")

            val updated = prefs.getStringSet("executions", mutableSetOf())!!.toMutableSet()
            updated.add(now.toString())
            prefs.edit().putStringSet("executions", updated).apply()

            Result.success()

        } catch (e: Exception) {
            Log.e(TAG, "Daily update worker failed", e)

            // Retry logic - thử lại tối đa  lần
            if (runAttemptCount < 3) {
                Log.d(TAG, "Retrying daily update (attempt ${runAttemptCount + 1}/3)")
                Result.retry()
            } else {
                Log.e(TAG, "Daily update failed after 3 attempts")
                Result.failure()
            }
        }
    }

    suspend fun waitForHttpProbe(
        url: String,
        maxRetries: Int = 6,
        initialDelayMs: Long = 1000L,
        maxDelayMs: Long = 30_000L,
        connectTimeoutMs: Long = 3000L,
        readTimeoutMs: Long = 3000L
    ): Boolean = withContext(Dispatchers.IO) {
        val client = OkHttpClient.Builder()
            .connectTimeout(connectTimeoutMs, TimeUnit.MILLISECONDS)
            .readTimeout(readTimeoutMs, TimeUnit.MILLISECONDS)
            .callTimeout(connectTimeoutMs + readTimeoutMs, TimeUnit.MILLISECONDS)
            .build()

        var delayMs = initialDelayMs
        repeat(maxRetries) { attempt ->
            try {
                val req = Request.Builder()
                    .url(url)
                    .head() // dùng HEAD nhẹ
                    .build()

                client.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) {
                        return@withContext true
                    } else {
                        // HTTP trả lỗi nhưng DNS/TLS OK — bạn có thể decide success= false
                    }
                }
            } catch (e: Exception) {
                // exception có thể là UnknownHostException, SSLException, SocketTimeoutException...
                // log nếu cần
            }

            // chờ exponential backoff
            delay(delayMs)
            delayMs = (delayMs * 2).coerceAtMost(maxDelayMs)
        }

        return@withContext false
    }
}
