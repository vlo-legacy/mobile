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
        private const val KEY_IMPORT_COMPLETED = "import_completed"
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
            .commit()
        
        updateProgressState()
        Log.d("HomeContainerViewModel", "Started import: $totalPages pages, $totalRecords records")
    }
    
    fun updateProgress(currentPage: Int, importedRecords: Long) {
        val validCurrentPage = if (currentPage >= 0) currentPage else 0
        val validImportedRecords = if (importedRecords >= 0) importedRecords else 0
        
        prefs.edit()
            .putInt(KEY_CURRENT_PAGE, validCurrentPage)
            .putLong(KEY_IMPORTED_RECORDS, validImportedRecords)
            .putLong(KEY_LAST_UPDATE_TIME, System.currentTimeMillis())
            .commit()
        
        updateProgressState()
        Log.d("HomeContainerViewModel", "Progress updated: page $validCurrentPage, records $validImportedRecords")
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
        val isImporting = prefs.getBoolean(KEY_IS_IMPORTING, false)
        val isCompleted = prefs.getBoolean(KEY_IMPORT_COMPLETED, false)
        
        // Nếu đã hoàn thành thì không còn importing
        if (isCompleted) return false
        
        // Nếu flag importing = true, kiểm tra thêm xem có progress gần đây không
        if (isImporting) {
            val lastUpdateTime = prefs.getLong(KEY_LAST_UPDATE_TIME, 0)
            val currentTime = System.currentTimeMillis()
            val timeDiff = currentTime - lastUpdateTime
            
            // Nếu không có update trong 30 phút, coi như đã dừng
            if (timeDiff > 30 * 60 * 1000) {
                Log.w("HomeContainerViewModel", "Import seems to be stuck (no update for ${timeDiff/1000/60} minutes), marking as not importing")
                return false
            }
        }
        
        return isImporting
    }
    
    fun isImportCompleted(): Boolean {
        return prefs.getBoolean(KEY_IMPORT_COMPLETED, false)
    }
    
    fun shouldResumeImport(): Boolean {
        val isCompleted = isImportCompleted()
        val currentPage = prefs.getInt(KEY_CURRENT_PAGE, 0)
        val totalPages = prefs.getInt(KEY_TOTAL_PAGES, 0)
        
        // Nếu đã hoàn thành hoặc chưa có thông tin pagination thì không cần resume
        if (isCompleted || totalPages == 0) {
            return false
        }
        
        // Nếu current page < total pages thì cần resume
        val needsResume = currentPage < totalPages
        
        if (needsResume) {
            Log.d("HomeContainerViewModel", "Should resume import: currentPage=$currentPage, totalPages=$totalPages")
        }
        
        return needsResume
    }
    
    fun getSavedPaginationInfo(): Triple<Long, Int, Int>? {
        val totalRecords = prefs.getLong(KEY_TOTAL_RECORDS, 0)
        val totalPages = prefs.getInt(KEY_TOTAL_PAGES, 0)
        
        if (totalPages == 0) return null
        
        return Triple(totalRecords, 10000, totalPages)
    }
    
    fun getSavedCurrentPage(): Int {
        return prefs.getInt(KEY_CURRENT_PAGE, 0)
    }
    
    fun getSavedImportedRecords(): Long {
        return prefs.getLong(KEY_IMPORTED_RECORDS, 0)
    }
    
    fun markImportCompleted() {
        prefs.edit()
            .putBoolean(KEY_IMPORT_COMPLETED, true)
            .putBoolean(KEY_IS_IMPORTING, false)
            .putLong(KEY_LAST_UPDATE_TIME, System.currentTimeMillis())
            .commit()
        
        updateProgressState()
        Log.d("HomeContainerViewModel", "Import marked as completed")
    }
    
    fun resetImportProgress() {
        prefs.edit()
            .remove(KEY_TOTAL_PAGES)
            .remove(KEY_CURRENT_PAGE)
            .remove(KEY_TOTAL_RECORDS)
            .remove(KEY_IMPORTED_RECORDS)
            .remove(KEY_IS_IMPORTING)
            .remove(KEY_IMPORT_COMPLETED)
            .remove(KEY_LAST_UPDATE_TIME)
            .commit()
        
        updateProgressState()
        Log.d("HomeContainerViewModel", "Import progress reset")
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