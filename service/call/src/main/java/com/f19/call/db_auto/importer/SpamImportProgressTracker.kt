package com.f19.call.db_auto.importer

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SpamImportProgressTracker(private val context: Context) {
    
    companion object {
        private const val PREF_NAME = "spam_import_progress"
        private const val KEY_TOTAL_PAGES = "total_pages"
        private const val KEY_CURRENT_PAGE = "current_page"
        private const val KEY_TOTAL_RECORDS = "total_records"
        private const val KEY_IMPORTED_RECORDS = "imported_records"
        private const val KEY_IS_IMPORTING = "is_importing"
        private const val KEY_LAST_UPDATE_TIME = "last_update_time"
    }
    
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    
    private val _progressState = MutableStateFlow(SpamImportProgress())
    val progressState: StateFlow<SpamImportProgress> = _progressState.asStateFlow()
    
    fun startImport(totalPages: Int, totalRecords: Long) {
        prefs.edit()
            .putInt(KEY_TOTAL_PAGES, totalPages)
            .putInt(KEY_CURRENT_PAGE, 0)
            .putLong(KEY_TOTAL_RECORDS, totalRecords)
            .putLong(KEY_IMPORTED_RECORDS, 0)
            .putBoolean(KEY_IS_IMPORTING, true)
            .putLong(KEY_LAST_UPDATE_TIME, System.currentTimeMillis())
            .apply()
        
        updateProgressState()
        Log.d("SpamImportProgress", "Started import: $totalPages pages, $totalRecords records")
    }
    
    fun updateProgress(currentPage: Int, importedRecords: Long) {
        prefs.edit()
            .putInt(KEY_CURRENT_PAGE, currentPage)
            .putLong(KEY_IMPORTED_RECORDS, importedRecords)
            .putLong(KEY_LAST_UPDATE_TIME, System.currentTimeMillis())
            .apply()
        
        updateProgressState()
        Log.d("SpamImportProgress", "Progress: $currentPage pages, $importedRecords records")
    }
    
    fun completeImport() {
        prefs.edit()
            .putBoolean(KEY_IS_IMPORTING, false)
            .putLong(KEY_LAST_UPDATE_TIME, System.currentTimeMillis())
            .apply()
        
        updateProgressState()
        Log.d("SpamImportProgress", "Import completed")
    }
    
    fun resetProgress() {
        prefs.edit().clear().apply()
        updateProgressState()
        Log.d("SpamImportProgress", "Progress reset")
    }
    
    private fun updateProgressState() {
        val totalPages = prefs.getInt(KEY_TOTAL_PAGES, 0)
        val currentPage = prefs.getInt(KEY_CURRENT_PAGE, 0)
        val totalRecords = prefs.getLong(KEY_TOTAL_RECORDS, 0)
        val importedRecords = prefs.getLong(KEY_IMPORTED_RECORDS, 0)
        val isImporting = prefs.getBoolean(KEY_IS_IMPORTING, false)
        val lastUpdateTime = prefs.getLong(KEY_LAST_UPDATE_TIME, 0)
        
        val progress = SpamImportProgress(
            totalPages = totalPages,
            currentPage = currentPage,
            totalRecords = totalRecords,
            importedRecords = importedRecords,
            isImporting = isImporting,
            lastUpdateTime = lastUpdateTime
        )
        
        _progressState.value = progress
    }
    
    fun getCurrentProgress(): SpamImportProgress {
        updateProgressState()
        return _progressState.value
    }
    
    fun isCurrentlyImporting(): Boolean {
        return prefs.getBoolean(KEY_IS_IMPORTING, false)
    }
}

data class SpamImportProgress(
    val totalPages: Int = 0,
    val currentPage: Int = 0,
    val totalRecords: Long = 0,
    val importedRecords: Long = 0,
    val isImporting: Boolean = false,
    val lastUpdateTime: Long = 0
) {
    val progressPercentage: Float
        get() = if (totalPages > 0) (currentPage.toFloat() / totalPages) * 100 else 0f
    
    val recordsProgressPercentage: Float
        get() = if (totalRecords > 0) (importedRecords.toFloat() / totalRecords) * 100 else 0f
    
    val estimatedTimeRemaining: Long
        get() {
            if (currentPage == 0 || !isImporting) return 0
            
            val elapsedTime = System.currentTimeMillis() - lastUpdateTime
            val pagesRemaining = totalPages - currentPage
            val timePerPage = elapsedTime / currentPage
            
            return pagesRemaining * timePerPage
        }
} 