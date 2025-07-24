package com.f19.call.db_auto.manager

import android.content.Context
import android.util.Log
import androidx.work.WorkManager
import com.f19.call.db_auto.importer.SpamImportProgress
import com.f19.call.db_auto.importer.SpamImportProgressTracker
import com.f19.call.db_auto.scheduler.SpamSyncScheduler
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpamImportManager @Inject constructor(
    private val context: Context
) {
    
    private val workManager = WorkManager.getInstance(context)
    private val progressTracker = SpamImportProgressTracker(context)
    
    /**
     * Bắt đầu import 10 triệu số spam
     */
    fun startImport() {
        try {
            Log.d("SpamImportManager", "Starting spam import...")
            SpamSyncScheduler.initSpamListSync(context)
        } catch (e: Exception) {
            Log.e("SpamImportManager", "Error starting spam import", e)
        }
    }
    
    /**
     * Dừng tất cả các task import đang chạy
     */
    fun stopImport() {
        try {
            Log.d("SpamImportManager", "Stopping spam import...")
            SpamSyncScheduler.cancelAllSpamSync(context)
            progressTracker.resetProgress()
        } catch (e: Exception) {
            Log.e("SpamImportManager", "Error stopping spam import", e)
        }
    }
    
    /**
     * Reset import flag để có thể import lại
     */
    fun resetImportFlag() {
        try {
            Log.d("SpamImportManager", "Resetting import flag...")
            SpamSyncScheduler.resetSpamImportFlag(context)
            progressTracker.resetProgress()
        } catch (e: Exception) {
            Log.e("SpamImportManager", "Error resetting import flag", e)
        }
    }
    
    /**
     * Lấy trạng thái progress hiện tại
     */
    fun getCurrentProgress(): SpamImportProgress {
        return progressTracker.getCurrentProgress()
    }
    
    /**
     * Lấy StateFlow để observe progress
     */
    fun getProgressStateFlow(): StateFlow<SpamImportProgress> {
        return progressTracker.progressState
    }
    
    /**
     * Kiểm tra xem có đang import không
     */
    fun isCurrentlyImporting(): Boolean {
        return progressTracker.isCurrentlyImporting()
    }
    
    /**
     * Lấy thông tin chi tiết về tiến độ import
     */
    fun getImportStatus(): ImportStatus {
        val progress = getCurrentProgress()
        return ImportStatus(
            isImporting = progress.isImporting,
            progressPercentage = progress.progressPercentage,
            recordsProgressPercentage = progress.recordsProgressPercentage,
            totalPages = progress.totalPages,
            currentPage = progress.currentPage,
            totalRecords = progress.totalRecords,
            importedRecords = progress.importedRecords,
            estimatedTimeRemaining = progress.estimatedTimeRemaining
        )
    }
    
    /**
     * Force start import (bỏ qua cache)
     */
    fun forceStartImport() {
        try {
            Log.d("SpamImportManager", "Force starting spam import...")
            resetImportFlag()
            startImport()
        } catch (e: Exception) {
            Log.e("SpamImportManager", "Error force starting spam import", e)
        }
    }
    
    /**
     * Khởi động import ngay lập tức khi app đóng
     */
    fun startImmediateImport() {
        try {
            Log.d("SpamImportManager", "Starting immediate spam import...")
            SpamSyncScheduler.startImmediateImport(context)
        } catch (e: Exception) {
            Log.e("SpamImportManager", "Error starting immediate spam import", e)
        }
    }
}

data class ImportStatus(
    val isImporting: Boolean,
    val progressPercentage: Float,
    val recordsProgressPercentage: Float,
    val totalPages: Int,
    val currentPage: Int,
    val totalRecords: Long,
    val importedRecords: Long,
    val estimatedTimeRemaining: Long
) {
    val formattedProgress: String
        get() = "%.1f%%".format(progressPercentage)
    
    val formattedRecordsProgress: String
        get() = "%.1f%%".format(recordsProgressPercentage)
    
    val formattedTimeRemaining: String
        get() {
            if (estimatedTimeRemaining <= 0) return "Đang tính toán..."
            
            val hours = estimatedTimeRemaining / (1000 * 60 * 60)
            val minutes = (estimatedTimeRemaining % (1000 * 60 * 60)) / (1000 * 60)
            
            return when {
                hours > 0 -> "${hours}h ${minutes}m"
                minutes > 0 -> "${minutes}m"
                else -> "Ít hơn 1 phút"
            }
        }
    
    val formattedRecords: String
        get() = "${importedRecords.formatWithCommas()}/${totalRecords.formatWithCommas()}"
}

private fun Long.formatWithCommas(): String {
    return String.format("%,d", this)
} 