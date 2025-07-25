package com.f19.call.db_auto.scheduler

import android.content.Context
import android.content.SharedPreferences
import androidx.work.*
import com.f19.call.db_auto.worker.SpamImportWorker
import java.util.concurrent.TimeUnit
import android.util.Log

object SpamSyncScheduler {

    private const val PREF_NAME = "spam_list_cache"
    private const val PREF_INITIAL_IMPORT_DONE = "initial_import_done"
    private const val INITIAL_WORK_NAME = "SpamImportInitialJob"
    private const val PERIODIC_WORK_NAME = "SpamUpdateJob"

    fun initSpamListSync(context: Context) {
        scheduleInitialSpamImport(context)
        schedulePeriodicSpamUpdate(context)
    }

    private fun scheduleInitialSpamImport(context: Context) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val alreadyImported = prefs.getBoolean(PREF_INITIAL_IMPORT_DONE, false)

        if (alreadyImported) {
            Log.d("HomeContainerViewModel", "Initial import already done, skipping...")
            return
        }

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(false)
            .setRequiresDeviceIdle(false)
            .build()

        val initialImportRequest = OneTimeWorkRequestBuilder<SpamImportWorker>()
            .addTag("SpamImportInitial")
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            INITIAL_WORK_NAME,
            ExistingWorkPolicy.KEEP,
            initialImportRequest
        )

        prefs.edit().putBoolean(PREF_INITIAL_IMPORT_DONE, true).apply()
        Log.d("HomeContainerViewModel", "Scheduled initial spam import")
    }

    private fun schedulePeriodicSpamUpdate(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(false)
            .setRequiresDeviceIdle(false)
            .build()

        val periodicWorkRequest = PeriodicWorkRequestBuilder<SpamImportWorker>(
            24, TimeUnit.HOURS
        )
            .addTag("SpamUpdatePeriodic")
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, TimeUnit.HOURS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            periodicWorkRequest
        )
        
        Log.d("HomeContainerViewModel", "Scheduled periodic spam update")
    }

    fun cancelAllSpamSync(context: Context) {
        WorkManager.getInstance(context).cancelAllWorkByTag("SpamImportInitial")
        WorkManager.getInstance(context).cancelAllWorkByTag("SpamUpdatePeriodic")
        Log.d("HomeContainerViewModel", "Cancelled all spam sync work")
    }

    fun resetSpamImportFlag(context: Context) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(PREF_INITIAL_IMPORT_DONE, false).apply()
        Log.d("HomeContainerViewModel", "Reset spam import flag")
    }
}
