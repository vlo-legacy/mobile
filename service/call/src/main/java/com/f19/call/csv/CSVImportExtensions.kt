package com.f19.call.csv

import android.content.Context
import android.util.Log
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

/**
 * Composable function để trigger CSV import khi vào PhoneScreen lần đầu
 */
@Composable
fun TriggerCSVImportOnFirstLogin(
    csvImportScheduler: CSVImportScheduler,
    enabled: Boolean = true
) {
    val context = LocalContext.current
    
    LaunchedEffect(enabled) {
        if (enabled) {
            Log.d("CSVImportTrigger", "Triggering CSV import from PhoneScreen")
            csvImportScheduler.scheduleCSVImportAfterLogin(context)
        }
    }
}

/**
 * Extension function cho ViewModel để trigger CSV import
 */
fun ViewModel.triggerCSVImportIfNeeded(
    context: Context,
    csvImportScheduler: CSVImportScheduler
) {
    viewModelScope.launch {
        try {
            if (!csvImportScheduler.isCSVImportTriggered(context)) {
                Log.d("CSVImportTrigger", "Triggering CSV import from ViewModel")
                csvImportScheduler.scheduleCSVImportAfterLogin(context)
            } else {
                Log.d("CSVImportTrigger", "CSV import already triggered, skipping")
            }
        } catch (e: Exception) {
            Log.e("CSVImportTrigger", "Failed to trigger CSV import", e)
        }
    }
}
fun ViewModel.isCSVImportTriggered(
    context: Context,
    csvImportScheduler: CSVImportScheduler
): Boolean {
    return try {
        csvImportScheduler.isCSVImportTriggered(context)
    } catch (e: Exception) {
        Log.e("CSVImportTrigger", "Failed to check CSV import status", e)
        false
    }
}
/**
 * Extension function cho Context để trigger CSV import
 */
fun Context.triggerCSVImportOnLogin(csvImportScheduler: CSVImportScheduler) {
    try {
        Log.d("CSVImportTrigger", "Triggering CSV import from Context")
        csvImportScheduler.scheduleCSVImportAfterLogin(this)
    } catch (e: Exception) {
        Log.e("CSVImportTrigger", "Failed to trigger CSV import from Context", e)
    }
}
