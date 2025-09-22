package com.f19.call.csv

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class CSVImportWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "CSVImportWorker"
    }

    override suspend fun doWork(): Result {
        return try {
            Log.d(TAG, "CSV import worker started")

            // Tạo CSVImportManager instance trực tiếp
            val csvImportManager = CSVImportManager()
            csvImportManager.importAllCSVFiles(applicationContext)

            Log.d(TAG, "CSV import worker completed successfully")
            Result.success()

        } catch (e: Exception) {
            Log.e(TAG, "CSV import worker failed", e)

            // Retry logic
            if (runAttemptCount < 2) {
                Log.d(TAG, "Retrying CSV import (attempt ${runAttemptCount + 1}/2)")
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }
}