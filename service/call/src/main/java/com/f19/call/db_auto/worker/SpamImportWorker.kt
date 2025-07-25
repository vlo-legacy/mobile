package com.f19.call.db_auto.worker

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.f19.call.db_auto.importer.SpamListImporter
import javax.inject.Inject

class SpamImportWorker(
    context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {

    companion object {
        private const val PREF_SPAM_LIST_LAST_FETCHED = "spam_list_last_fetched"
        private const val PREF_SPAM_LIST_CACHED = "spam_list_cached"
        private const val CACHE_DURATION_MS = 24 * 60 * 60 * 1000L // 24 giờ
    }

    private val spamPrefs: SharedPreferences by lazy {
        applicationContext.getSharedPreferences("spam_list_cache", Context.MODE_PRIVATE)
    }

    // Dependencies sẽ được inject qua SpamImportWorkerFactory
    private var spamListImporter: SpamListImporter? = null

    fun setDependencies(spamListImporter: SpamListImporter) {
        this.spamListImporter = spamListImporter
    }

    override suspend fun doWork(): Result {
        return try {
            Log.d("HomeContainerViewModel", "Starting spam list import for 10M records...")

            // Kiểm tra cache trước
            if (!shouldRefreshSpamList()) {
                Log.d("HomeContainerViewModel", "Spam list already cached. Skipping fetch.")
                return Result.success()
            }

            // Sử dụng SpamListImporter để import 10M records
            val importer = spamListImporter ?: throw Exception("SpamListImporter not initialized")
            importer.execute()

            // Chỉ mark cached khi import hoàn thành
            if (importer.getProgressTracker().isImportCompleted()) {
                markSpamListCached()
                Log.d("HomeContainerViewModel", "10M spam records import finished successfully.")
            } else {
                Log.d("HomeContainerViewModel", "Import not completed, will resume later.")
            }
            
            Result.success()

        } catch (e: Exception) {
            Log.e("HomeContainerViewModel", "Error during spam list import", e)
            // Không retry ngay lập tức, để tránh loop vô hạn
            Result.failure()
        }
    }

    private fun shouldRefreshSpamList(): Boolean {
        val isCached = spamPrefs.getBoolean(PREF_SPAM_LIST_CACHED, false)
        val lastFetched = spamPrefs.getLong(PREF_SPAM_LIST_LAST_FETCHED, 0)
        val currentTime = System.currentTimeMillis()

        // Kiểm tra xem có cần resume import không
        val importer = spamListImporter
        if (importer != null && importer.getProgressTracker().shouldResumeImport()) {
            Log.d("HomeContainerViewModel", "Import needs to be resumed")
            return true
        }

        return when {
            !isCached -> {
                Log.d("HomeContainerViewModel", "Spam list not cached yet")
                true
            }
            (currentTime - lastFetched) > CACHE_DURATION_MS -> {
                Log.d("HomeContainerViewModel", "Spam list cache expired")
                true
            }
            else -> {
                Log.d("HomeContainerViewModel", "Spam list cache still valid")
                false
            }
        }
    }

    private fun markSpamListCached() {
        spamPrefs.edit()
            .putBoolean(PREF_SPAM_LIST_CACHED, true)
            .putLong(PREF_SPAM_LIST_LAST_FETCHED, System.currentTimeMillis())
            .apply()
        Log.d("HomeContainerViewModel", "Marked spam list as cached")
    }

    private fun clearSpamListCache() {
        spamPrefs.edit()
            .remove(PREF_SPAM_LIST_CACHED)
            .remove(PREF_SPAM_LIST_LAST_FETCHED)
            .apply()
        Log.d("HomeContainerViewModel", "Cleared spam list cache")
    }
}
